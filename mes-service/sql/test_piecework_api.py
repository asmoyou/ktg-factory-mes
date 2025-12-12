#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
计件工资模块接口测试脚本
使用说明：
1. 安装依赖：pip install requests pillow
2. 修改配置：base_url, username, password
3. 运行脚本：python test_piecework_api.py
"""

import requests
import json
import base64
import io
from datetime import datetime
from typing import Dict, Any, Optional
try:
    from PIL import Image
    HAS_PIL = True
except ImportError:
    HAS_PIL = False
    print("警告: 未安装PIL/Pillow，无法显示验证码图片，将使用手动输入方式")

# ============================================
# 配置 / 符号
# ============================================
BASE_URL = "http://localhost:8080"
USERNAME = "admin"
PASSWORD = "admin123"
# 控制台符号（避免 Windows 控制台编码问题，不使用 ✓✗）
OK = "[OK]"
FAIL = "[FAIL]"

# ============================================
# 工具函数
# ============================================

class PieceworkAPITester:
    def __init__(self, base_url: str, username: str, password: str):
        self.base_url = base_url
        self.username = username
        self.password = password
        self.token = None
        self.session = requests.Session()
    
    def get_captcha(self) -> Optional[Dict[str, str]]:
        """获取验证码"""
        url = f"{self.base_url}/captchaImage"
        try:
            response = self.session.get(url)
            if response.status_code == 200:
                result = response.json()
                if result.get("code") == 200:
                    captcha_on_off = result.get("captchaOnOff", True)
                    if not captcha_on_off:
                        print(f"{OK} 验证码已关闭，无需验证码")
                        return None
                    
                    uuid = result.get("uuid")
                    img_base64 = result.get("img")
                    
                    if uuid and img_base64:
                        # 显示验证码图片（如果安装了PIL）
                        if HAS_PIL and img_base64:
                            try:
                                img_data = base64.b64decode(img_base64)
                                img = Image.open(io.BytesIO(img_data))
                                img.show()
                                print("验证码图片已显示，请查看弹出的窗口")
                            except Exception as e:
                                print(f"无法显示验证码图片: {str(e)}")
                        
                        return {"uuid": uuid, "img": img_base64}
            print(f"{FAIL} 获取验证码失败: {response.text}")
            return None
        except Exception as e:
            print(f"{FAIL} 获取验证码异常: {str(e)}")
            return None
    
    def login(self, captcha_code: str = None, captcha_uuid: str = None) -> bool:
        """登录获取token"""
        url = f"{self.base_url}/login"
        
        # 如果没有提供验证码，先获取
        if captcha_code is None or captcha_uuid is None:
            captcha_info = self.get_captcha()
            if captcha_info is None:
                # 验证码已关闭，直接登录
                captcha_code = ""
                captcha_uuid = ""
            else:
                # 需要验证码，让用户输入
                if not captcha_code:
                    captcha_code = input("请输入验证码: ").strip()
                    captcha_uuid = captcha_info.get("uuid")
        
        data = {
            "username": self.username,
            "password": self.password,
            "code": captcha_code,
            "uuid": captcha_uuid
        }
        
        try:
            response = self.session.post(url, json=data)
            if response.status_code == 200:
                result = response.json()
                if result.get("code") == 200:
                    # 从响应中获取token
                    self.token = result.get("token") or result.get("data", {}).get("token")
                    if self.token:
                        self.session.headers.update({"Authorization": f"Bearer {self.token}"})
                        print(f"{OK} 登录成功")
                        return True
                else:
                    msg = result.get("msg", "未知错误")
                    print(f"{FAIL} 登录失败: {msg}")
                    # 如果是验证码错误，可以重试
                    if "验证码" in msg or "captcha" in msg.lower():
                        print("验证码错误，请重试...")
                        return self.login()  # 递归重试
            else:
                print(f"{FAIL} 登录失败: {response.text}")
            return False
        except Exception as e:
            print(f"{FAIL} 登录异常: {str(e)}")
            return False
    
    def get_headers(self) -> Dict[str, str]:
        """获取请求头"""
        headers = {"Content-Type": "application/json"}
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
        return headers
    
    def test_add_rule(self, rule_data: Dict[str, Any]) -> Optional[Dict]:
        """测试新增计价规则"""
        url = f"{self.base_url}/mes/pay/rule"
        response = self.session.post(url, json=rule_data, headers=self.get_headers())
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                print(f"  {OK} 新增成功: {result.get('msg', '')}")
                return result.get("data")
            else:
                print(f"  {FAIL} 新增失败: {result.get('msg', '')}")
        else:
            print(f"  {FAIL} 请求失败: {response.text}")
        return None
    
    def test_list_rules(self, params: Dict[str, Any] = None) -> Optional[Dict]:
        """测试查询计价规则列表"""
        url = f"{self.base_url}/mes/pay/rule/list"
        response = self.session.get(url, params=params, headers=self.get_headers())
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                # 后端返回格式为 TableDataInfo：total/rows 在顶层；兼容 data 包裹的情况
                data = result.get("data") or result
                total = data.get("total", 0)
                rows = data.get("rows", [])
                print(f"  {OK} 查询成功，共 {total} 条记录")
                return {"total": total, "rows": rows}
            else:
                print(f"  {FAIL} 查询失败: {result.get('msg', '')}")
        else:
            print(f"  {FAIL} 请求失败: {response.text}")
        return None
    
    def test_get_rule(self, rule_id: int) -> Optional[Dict]:
        """测试查询计价规则详情"""
        url = f"{self.base_url}/mes/pay/rule/{rule_id}"
        response = self.session.get(url, headers=self.get_headers())
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                print(f"  {OK} 查询成功")
                return result.get("data")
            else:
                print(f"  {FAIL} 查询失败: {result.get('msg', '')}")
        else:
            print(f"  {FAIL} 请求失败: {response.text}")
        return None
    
    def test_update_rule(self, rule_data: Dict[str, Any]) -> bool:
        """测试更新计价规则"""
        url = f"{self.base_url}/mes/pay/rule"
        response = self.session.put(url, json=rule_data, headers=self.get_headers())
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                print(f"  {OK} 更新成功: {result.get('msg', '')}")
                return True
            else:
                print(f"  {FAIL} 更新失败: {result.get('msg', '')}")
        else:
            print(f"  {FAIL} 请求失败: {response.text}")
        return False
    
    def test_delete_rule(self, rule_id: int) -> bool:
        """测试删除计价规则"""
        url = f"{self.base_url}/mes/pay/rule/{rule_id}"
        response = self.session.delete(url, headers=self.get_headers())
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 200:
                print(f"  {OK} 删除成功: {result.get('msg', '')}")
                return True
            else:
                print(f"  {FAIL} 删除失败: {result.get('msg', '')}")
        else:
            print(f"  {FAIL} 请求失败: {response.text}")
        return False


# ============================================
# 测试用例
# ============================================

def run_tests():
    """运行所有测试"""
    tester = PieceworkAPITester(BASE_URL, USERNAME, PASSWORD)
    
    # 登录
    print("=" * 60)
    print("1. 登录测试")
    print("=" * 60)
    if not tester.login():
        print("登录失败，无法继续测试")
        return
    
    # 测试新增规则
    print("\n" + "=" * 60)
    print("2. 新增计价规则测试")
    print("=" * 60)
    
    test_rules = [
        {
            "itemId": 1001,
            "itemCode": "ITEM001",
            "processId": 2001,
            "processCode": "PROC001",
            "pricingMethod": "QUALIFIED",
            "price": 10.00,
            "ngDeductionRatio": 1.0000,
            "effectiveFrom": "2025-01-01T00:00:00",
            "priority": 10,
            "status": "0",
            "remark": "测试规则1：按合格数计价"
        },
        {
            "itemId": 1001,
            "itemCode": "ITEM001",
            "processId": 2002,
            "processCode": "PROC002",
            "pricingMethod": "TOTAL",
            "price": 8.00,
            "ngDeductionRatio": 1.0000,
            "effectiveFrom": "2025-01-01T00:00:00",
            "priority": 10,
            "status": "0",
            "remark": "测试规则2：按总报工数计价"
        },
        {
            "itemId": 1002,
            "itemCode": "ITEM002",
            "processId": 2001,
            "processCode": "PROC001",
            "pricingMethod": "QUALIFIED_MINUS_NG",
            "price": 12.00,
            "ngDeductionRatio": 0.8000,
            "effectiveFrom": "2025-01-01T00:00:00",
            "priority": 10,
            "status": "0",
            "remark": "测试规则3：按合格扣不良计价，不良扣80%"
        }
    ]
    
    created_rule_ids = []
    for i, rule in enumerate(test_rules, 1):
        print(f"\n测试用例 {i}:")
        result = tester.test_add_rule(rule)
        if result and result.get("id"):
            created_rule_ids.append(result.get("id"))
    
    # 测试查询列表
    print("\n" + "=" * 60)
    print("3. 查询计价规则列表测试")
    print("=" * 60)
    
    print("\n查询所有规则:")
    tester.test_list_rules()
    
    print("\n按产品编码查询:")
    tester.test_list_rules({"itemCode": "ITEM001"})
    
    print("\n按工序编码查询:")
    tester.test_list_rules({"processCode": "PROC001"})
    
    # 测试查询详情
    if created_rule_ids:
        print("\n" + "=" * 60)
        print("4. 查询计价规则详情测试")
        print("=" * 60)
        print(f"\n查询规则ID {created_rule_ids[0]}:")
        tester.test_get_rule(created_rule_ids[0])
    
    # 测试更新规则
    if created_rule_ids:
        print("\n" + "=" * 60)
        print("5. 更新计价规则测试")
        print("=" * 60)
        update_rule = {
            "id": created_rule_ids[0],
            "itemId": 1001,
            "itemCode": "ITEM001",
            "processId": 2001,
            "processCode": "PROC001",
            "pricingMethod": "QUALIFIED",
            "price": 11.00,  # 更新单价
            "ngDeductionRatio": 1.0000,
            "effectiveFrom": "2025-01-01T00:00:00",
            "priority": 10,
            "status": "0",
            "remark": "更新后的测试规则"
        }
        print("\n更新规则:")
        tester.test_update_rule(update_rule)
    
    # 测试错误用例
    print("\n" + "=" * 60)
    print("6. 错误用例测试")
    print("=" * 60)
    
    error_cases = [
        {
            "name": "缺少产品编码",
            "data": {
                "processCode": "PROC001",
                "pricingMethod": "QUALIFIED",
                "price": 10.00
            }
        },
        {
            "name": "单价为0",
            "data": {
                "itemCode": "ITEM001",
                "processCode": "PROC001",
                "pricingMethod": "QUALIFIED",
                "price": 0
            }
        },
        {
            "name": "单价为负数",
            "data": {
                "itemCode": "ITEM001",
                "processCode": "PROC001",
                "pricingMethod": "QUALIFIED",
                "price": -10.00
            }
        }
    ]
    
    for case in error_cases:
        print(f"\n测试错误用例: {case['name']}")
        result = tester.test_add_rule(case['data'])
        if result is None:
            print(f"  {OK} 正确拒绝了无效数据")
    
    # 清理测试数据（可选）
    # print("\n" + "=" * 60)
    # print("7. 清理测试数据")
    # print("=" * 60)
    # for rule_id in created_rule_ids:
    #     print(f"\n删除规则ID {rule_id}:")
    #     tester.test_delete_rule(rule_id) 
    
    print("\n" + "=" * 60)
    print("测试完成！")
    print("=" * 60)


if __name__ == "__main__":
    run_tests()

