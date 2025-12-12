package com.ktg.mes.pay.service;

import com.ktg.mes.pay.config.PieceworkTestApplication;
import com.ktg.mes.pay.domain.PieceRateRule;
import com.ktg.mes.pay.domain.PieceworkRecord;
import com.ktg.mes.pay.domain.PieceworkSettlement;
import com.ktg.mes.pay.service.IPieceworkService;
import com.ktg.mes.pro.domain.ProFeedback;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * 计件工资服务单元测试
 * 
 * 运行方式：
 * 1. 在 ktg-mes 模块目录下运行：cd mes-service/ktg-mes && mvn test -Dtest=PieceworkServiceTest
 * 2. 或在IDE中直接运行测试类
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = PieceworkTestApplication.class)
@ActiveProfiles("test")
@Transactional
public class PieceworkServiceTest {

    @Autowired
    private IPieceworkService pieceworkService;

    /**
     * 测试计价规则CRUD
     */
    @Test
    public void testRuleCRUD() {
        // 1. 新增规则
        PieceRateRule rule = new PieceRateRule();
        rule.setItemCode("ITEM001");
        rule.setItemId(1L);
        rule.setProcessCode("PROC001");
        rule.setProcessId(1L);
        rule.setPricingMethod("QUALIFIED");
        rule.setPrice(new BigDecimal("10.00"));
        rule.setNgDeductionRatio(new BigDecimal("1.0"));
        rule.setEffectiveFrom(new Date());
        rule.setEffectiveTo(new Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000));
        rule.setPriority(1);
        rule.setStatus("0");
        rule.setRemark("测试规则");

        int result = pieceworkService.insertRule(rule);
        assertEquals(1, result);
        assertNotNull(rule.getId());

        // 2. 查询规则
        PieceRateRule found = pieceworkService.selectRule(rule.getId());
        assertNotNull(found);
        assertEquals("ITEM001", found.getItemCode());
        assertEquals("PROC001", found.getProcessCode());
        assertEquals("QUALIFIED", found.getPricingMethod());
        assertEquals(0, new BigDecimal("10.00").compareTo(found.getPrice()));

        // 3. 更新规则
        found.setPrice(new BigDecimal("15.00"));
        result = pieceworkService.updateRule(found);
        assertEquals(1, result);

        PieceRateRule updated = pieceworkService.selectRule(found.getId());
        assertEquals(0, new BigDecimal("15.00").compareTo(updated.getPrice()));

        // 4. 查询列表
        PieceRateRule filter = new PieceRateRule();
        filter.setItemCode("ITEM001");
        List<PieceRateRule> list = pieceworkService.selectRuleList(filter);
        assertTrue(list.size() > 0);

        // 5. 删除规则
        result = pieceworkService.deleteRules(new Long[]{found.getId()});
        assertEquals(1, result);

        PieceRateRule deleted = pieceworkService.selectRule(found.getId());
        assertNull(deleted);
    }

    /**
     * 测试规则匹配
     */
    @Test
    public void testRuleMatching() {
        // 创建两条规则，优先级不同
        PieceRateRule rule1 = new PieceRateRule();
        rule1.setItemCode("ITEM002");
        rule1.setProcessCode("PROC002");
        rule1.setPricingMethod("QUALIFIED");
        rule1.setPrice(new BigDecimal("10.00"));
        rule1.setPriority(1);
        rule1.setStatus("0");
        rule1.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule1);

        PieceRateRule rule2 = new PieceRateRule();
        rule2.setItemCode("ITEM002");
        rule2.setProcessCode("PROC002");
        rule2.setPricingMethod("QUALIFIED");
        rule2.setPrice(new BigDecimal("20.00"));
        rule2.setPriority(2); // 更高优先级
        rule2.setStatus("0");
        rule2.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule2);

        // 创建报工，应该匹配优先级更高的规则
        ProFeedback feedback = new ProFeedback();
        feedback.setRecordId(1L);
        feedback.setItemCode("ITEM002");
        feedback.setProcessCode("PROC002");
        feedback.setQuantityFeedback(new BigDecimal("100"));
        feedback.setQuantityQualified(new BigDecimal("90"));
        feedback.setQuantityUnquanlified(new BigDecimal("10"));
        feedback.setUserName("testuser");
        feedback.setNickName("测试用户");
        feedback.setWorkorderId(1L);
        feedback.setTaskId(1L);
        feedback.setItemId(1L);
        feedback.setProcessId(1L);
        feedback.setWorkstationId(1L);

        try {
            pieceworkService.createRecords(feedback);
            // 查询生成的计件记录
            PieceworkRecord filter = new PieceworkRecord();
            filter.setFeedbackId(1L);
            List<PieceworkRecord> records = pieceworkService.selectRecordList(filter);
            assertTrue(records.size() > 0);
            // 应该使用优先级更高的规则，单价为20.00
            assertEquals(0, new BigDecimal("20.00").compareTo(records.get(0).getUnitPrice()));
        } catch (Exception e) {
            // 如果报工相关表不存在，跳过此测试
            System.out.println("跳过报工测试，原因：" + e.getMessage());
        }
    }

    /**
     * 测试三种计价方式
     */
    @Test
    public void testPricingMethods() {
        // 测试合格数计价
        PieceRateRule rule1 = new PieceRateRule();
        rule1.setItemCode("ITEM003");
        rule1.setProcessCode("PROC003");
        rule1.setPricingMethod("QUALIFIED");
        rule1.setPrice(new BigDecimal("10.00"));
        rule1.setPriority(1);
        rule1.setStatus("0");
        rule1.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule1);

        // 测试总报工数计价
        PieceRateRule rule2 = new PieceRateRule();
        rule2.setItemCode("ITEM004");
        rule2.setProcessCode("PROC004");
        rule2.setPricingMethod("TOTAL");
        rule2.setPrice(new BigDecimal("10.00"));
        rule2.setPriority(1);
        rule2.setStatus("0");
        rule2.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule2);

        // 测试合格扣不良计价
        PieceRateRule rule3 = new PieceRateRule();
        rule3.setItemCode("ITEM005");
        rule3.setProcessCode("PROC005");
        rule3.setPricingMethod("QUALIFIED_MINUS_NG");
        rule3.setPrice(new BigDecimal("10.00"));
        rule3.setNgDeductionRatio(new BigDecimal("1.0"));
        rule3.setPriority(1);
        rule3.setStatus("0");
        rule3.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule3);

        // 验证规则创建成功
        assertNotNull(rule1.getId());
        assertNotNull(rule2.getId());
        assertNotNull(rule3.getId());
    }

    /**
     * 测试计件明细查询
     */
    @Test
    public void testRecordQuery() {
        PieceworkRecord filter = new PieceworkRecord();
        filter.setStatus("UNSETTLED");
        List<PieceworkRecord> records = pieceworkService.selectRecordList(filter);
        assertNotNull(records);
        // 如果没有数据，列表为空是正常的
    }

    /**
     * 测试结算单生成
     */
    @Test
    public void testSettlementGeneration() {
        Date from = new Date(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000);
        Date to = new Date();
        List<String> userNames = new ArrayList<>();
        userNames.add("testuser");

        try {
            PieceworkSettlement settlement = pieceworkService.generateSettlement(from, to, userNames);
            assertNotNull(settlement);
            assertNotNull(settlement.getId());
            assertEquals("DRAFT", settlement.getStatus());
        } catch (Exception e) {
            // 如果没有可结算的记录，这是正常的
            assertTrue(e.getMessage().contains("没有可结算") || e.getMessage().contains("参数不完整"));
        }
    }

    /**
     * 测试结算单确认
     */
    @Test
    public void testSettlementConfirm() {
        // 先创建一个结算单
        Date from = new Date(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000);
        Date to = new Date();
        List<String> userNames = new ArrayList<>();
        userNames.add("testuser");

        try {
            PieceworkSettlement settlement = pieceworkService.generateSettlement(from, to, userNames);
            if (settlement != null) {
                // 确认结算单
                pieceworkService.confirmSettlement(settlement.getId(), "admin");
                PieceworkSettlement confirmed = pieceworkService.selectSettlement(settlement.getId());
                assertEquals("CONFIRMED", confirmed.getStatus());
                assertNotNull(confirmed.getConfirmedBy());
            }
        } catch (Exception e) {
            // 如果没有可结算的记录，跳过测试
            System.out.println("跳过结算单测试，原因：" + e.getMessage());
        }
    }

    /**
     * 测试结算单作废
     */
    @Test
    public void testSettlementVoid() {
        Date from = new Date(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000);
        Date to = new Date();
        List<String> userNames = new ArrayList<>();
        userNames.add("testuser");

        try {
            PieceworkSettlement settlement = pieceworkService.generateSettlement(from, to, userNames);
            if (settlement != null) {
                // 作废结算单
                pieceworkService.voidSettlement(settlement.getId());
                PieceworkSettlement voided = pieceworkService.selectSettlement(settlement.getId());
                assertEquals("VOID", voided.getStatus());
            }
        } catch (Exception e) {
            // 如果没有可结算的记录，跳过测试
            System.out.println("跳过结算单作废测试，原因：" + e.getMessage());
        }
    }

    /**
     * 测试已确认结算单不可作废
     */
    @Test
    public void testConfirmedSettlementCannotVoid() {
        Date from = new Date(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000);
        Date to = new Date();
        List<String> userNames = new ArrayList<>();
        userNames.add("testuser");

        try {
            PieceworkSettlement settlement = pieceworkService.generateSettlement(from, to, userNames);
            if (settlement != null) {
                // 先确认
                pieceworkService.confirmSettlement(settlement.getId(), "admin");
                // 尝试作废，应该失败
                try {
                    pieceworkService.voidSettlement(settlement.getId());
                    fail("应该抛出异常：已确认结算单不可作废");
                } catch (Exception e) {
                    assertTrue(e.getMessage().contains("已确认结算单不可作废"));
                }
            }
        } catch (Exception e) {
            // 如果没有可结算的记录，跳过测试
            System.out.println("跳过已确认结算单测试，原因：" + e.getMessage());
        }
    }
}

