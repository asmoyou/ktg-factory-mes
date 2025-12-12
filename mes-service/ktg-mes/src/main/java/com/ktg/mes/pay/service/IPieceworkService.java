package com.ktg.mes.pay.service;

import com.ktg.mes.pay.domain.PieceRateRule;
import com.ktg.mes.pay.domain.PieceworkRecord;
import com.ktg.mes.pay.domain.PieceworkSettlement;
import com.ktg.mes.pro.domain.ProFeedback;

import java.util.Date;
import java.util.List;

public interface IPieceworkService {

    // 规则
    PieceRateRule selectRule(Long id);

    List<PieceRateRule> selectRuleList(PieceRateRule filter);

    int insertRule(PieceRateRule rule);

    int updateRule(PieceRateRule rule);

    int deleteRules(Long[] ids);

    // 明细
    List<PieceworkRecord> selectRecordList(PieceworkRecord filter);

    /**
     * 报工后生成计件明细（同事务）
     */
    void createRecords(ProFeedback feedback);

    /**
     * 质检调整
     */
    void adjustByInspection(Long feedbackId, java.math.BigDecimal qtyOk, java.math.BigDecimal qtyNg);

    /**
     * 报工作废
     */
    void voidByFeedback(Long feedbackId);

    // 结算
    PieceworkSettlement selectSettlement(Long id);

    List<PieceworkSettlement> selectSettlementList(PieceworkSettlement filter);

    PieceworkSettlement generateSettlement(Date from, Date to, List<String> userNames);

    void confirmSettlement(Long settlementId, String user);

    void voidSettlement(Long settlementId);
}

