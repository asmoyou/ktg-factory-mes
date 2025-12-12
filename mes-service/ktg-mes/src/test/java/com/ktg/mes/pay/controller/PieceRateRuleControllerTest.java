package com.ktg.mes.pay.controller;

import com.ktg.mes.pay.config.PieceworkTestApplication;
import com.ktg.mes.pay.domain.PieceRateRule;
import com.ktg.mes.pay.service.IPieceworkService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Date;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 计价规则Controller单元测试
 * 
 * 运行方式：
 * 1. 在 ktg-mes 模块目录下运行：cd mes-service/ktg-mes && mvn test -Dtest=PieceRateRuleControllerTest
 * 2. 或在IDE中直接运行测试类
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = PieceworkTestApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public class PieceRateRuleControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private IPieceworkService pieceworkService;

    private MockMvc mockMvc;

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    /**
     * 测试新增计价规则接口
     */
    @Test
    @WithMockUser(username = "admin", authorities = {"mes:pay:piece:rule:add"})
    public void testAddRule() throws Exception {
        String ruleJson = "{\n" +
                "  \"itemCode\": \"ITEM_TEST\",\n" +
                "  \"itemId\": 1,\n" +
                "  \"processCode\": \"PROC_TEST\",\n" +
                "  \"processId\": 1,\n" +
                "  \"pricingMethod\": \"QUALIFIED\",\n" +
                "  \"price\": 10.00,\n" +
                "  \"ngDeductionRatio\": 1.0,\n" +
                "  \"effectiveFrom\": \"2025-01-01T00:00:00\",\n" +
                "  \"effectiveTo\": \"2025-12-31T23:59:59\",\n" +
                "  \"priority\": 1,\n" +
                "  \"status\": \"0\",\n" +
                "  \"remark\": \"测试规则\"\n" +
                "}";

        mockMvc.perform(post("/mes/pay/rule")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ruleJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    /**
     * 测试查询计价规则列表
     */
    @Test
    @WithMockUser(username = "admin", authorities = {"mes:pay:piece:rule:list"})
    public void testListRules() throws Exception {
        // 先创建一个规则
        PieceRateRule rule = new PieceRateRule();
        rule.setItemCode("ITEM_LIST");
        rule.setProcessCode("PROC_LIST");
        rule.setPricingMethod("QUALIFIED");
        rule.setPrice(new BigDecimal("10.00"));
        rule.setPriority(1);
        rule.setStatus("0");
        rule.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule);

        mockMvc.perform(get("/mes/pay/rule/list")
                .param("itemCode", "ITEM_LIST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    /**
     * 测试查询单个规则
     */
    @Test
    @WithMockUser(username = "admin", authorities = {"mes:pay:piece:rule:query"})
    public void testGetRule() throws Exception {
        // 先创建一个规则
        PieceRateRule rule = new PieceRateRule();
        rule.setItemCode("ITEM_GET");
        rule.setProcessCode("PROC_GET");
        rule.setPricingMethod("QUALIFIED");
        rule.setPrice(new BigDecimal("10.00"));
        rule.setPriority(1);
        rule.setStatus("0");
        rule.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule);

        mockMvc.perform(get("/mes/pay/rule/" + rule.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.itemCode").value("ITEM_GET"));
    }

    /**
     * 测试更新规则
     */
    @Test
    @WithMockUser(username = "admin", authorities = {"mes:pay:piece:rule:edit"})
    public void testUpdateRule() throws Exception {
        // 先创建一个规则
        PieceRateRule rule = new PieceRateRule();
        rule.setItemCode("ITEM_UPDATE");
        rule.setProcessCode("PROC_UPDATE");
        rule.setPricingMethod("QUALIFIED");
        rule.setPrice(new BigDecimal("10.00"));
        rule.setPriority(1);
        rule.setStatus("0");
        rule.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule);

        String updateJson = "{\n" +
                "  \"id\": " + rule.getId() + ",\n" +
                "  \"itemCode\": \"ITEM_UPDATE\",\n" +
                "  \"processCode\": \"PROC_UPDATE\",\n" +
                "  \"pricingMethod\": \"QUALIFIED\",\n" +
                "  \"price\": 15.00,\n" +
                "  \"priority\": 1,\n" +
                "  \"status\": \"0\"\n" +
                "}";

        mockMvc.perform(put("/mes/pay/rule")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    /**
     * 测试删除规则
     */
    @Test
    @WithMockUser(username = "admin", authorities = {"mes:pay:piece:rule:remove"})
    public void testDeleteRule() throws Exception {
        // 先创建一个规则
        PieceRateRule rule = new PieceRateRule();
        rule.setItemCode("ITEM_DELETE");
        rule.setProcessCode("PROC_DELETE");
        rule.setPricingMethod("QUALIFIED");
        rule.setPrice(new BigDecimal("10.00"));
        rule.setPriority(1);
        rule.setStatus("0");
        rule.setEffectiveFrom(new Date());
        pieceworkService.insertRule(rule);

        mockMvc.perform(delete("/mes/pay/rule/" + rule.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}

