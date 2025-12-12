package com.ktg.mes.pay.service.impl;

import com.ktg.common.core.text.Convert;
import com.ktg.common.exception.ServiceException;
import com.ktg.common.utils.DateUtils;
import com.ktg.common.utils.StringUtils;
import com.ktg.mes.pay.domain.PieceRateRule;
import com.ktg.mes.pay.domain.PieceworkRecord;
import com.ktg.mes.pay.domain.PieceworkSettlement;
import com.ktg.mes.pay.domain.PieceworkSettlementLine;
import com.ktg.mes.pay.mapper.PieceRateRuleMapper;
import com.ktg.mes.pay.mapper.PieceworkRecordMapper;
import com.ktg.mes.pay.mapper.PieceworkSettlementLineMapper;
import com.ktg.mes.pay.mapper.PieceworkSettlementMapper;
import com.ktg.mes.pay.service.IPieceworkService;
import com.ktg.mes.pro.domain.ProFeedback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class PieceworkServiceImpl implements IPieceworkService {

    private static final String METHOD_QUALIFIED = "QUALIFIED";
    private static final String METHOD_TOTAL = "TOTAL";
    private static final String METHOD_QUALIFIED_MINUS_NG = "QUALIFIED_MINUS_NG";

    @Autowired
    private PieceRateRuleMapper pieceRateRuleMapper;

    @Autowired
    private PieceworkRecordMapper pieceworkRecordMapper;

    @Autowired
    private PieceworkSettlementMapper pieceworkSettlementMapper;

    @Autowired
    private PieceworkSettlementLineMapper pieceworkSettlementLineMapper;

    // 规则
    @Override
    public PieceRateRule selectRule(Long id) {
        return pieceRateRuleMapper.selectById(id);
    }

    @Override
    public List<PieceRateRule> selectRuleList(PieceRateRule filter) {
        return pieceRateRuleMapper.selectList(filter);
    }

    @Override
    public int insertRule(PieceRateRule rule) {
        // 参数验证
        if (StringUtils.isEmpty(rule.getItemCode())) {
            throw new ServiceException("产品物料编码不能为空");
        }
        if (StringUtils.isEmpty(rule.getProcessCode())) {
            throw new ServiceException("工序编码不能为空");
        }
        if (rule.getPrice() == null || rule.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("单价必须大于0");
        }
        if (StringUtils.isEmpty(rule.getPricingMethod())) {
            rule.setPricingMethod(METHOD_QUALIFIED); // 默认按合格数计价
        }
        
        // 设置默认值
        rule.setCreateTime(DateUtils.getNowDate());
        if (StringUtils.isEmpty(rule.getStatus())) {
            rule.setStatus("0"); // 默认启用
        }
        if (rule.getNgDeductionRatio() == null) {
            rule.setNgDeductionRatio(new BigDecimal("1.0000")); // 默认全扣
        }
        if (rule.getPriority() == null) {
            rule.setPriority(0); // 默认优先级
        }
        
        return pieceRateRuleMapper.insert(rule);
    }

    @Override
    public int updateRule(PieceRateRule rule) {
        // 参数验证
        if (rule.getId() == null) {
            throw new ServiceException("规则ID不能为空");
        }
        if (StringUtils.isEmpty(rule.getItemCode())) {
            throw new ServiceException("产品物料编码不能为空");
        }
        if (StringUtils.isEmpty(rule.getProcessCode())) {
            throw new ServiceException("工序编码不能为空");
        }
        if (rule.getPrice() == null || rule.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("单价必须大于0");
        }
        
        rule.setUpdateTime(DateUtils.getNowDate());
        return pieceRateRuleMapper.update(rule);
    }

    @Override
    public int deleteRules(Long[] ids) {
        return pieceRateRuleMapper.deleteByIds(ids);
    }

    // 明细
    @Override
    public List<PieceworkRecord> selectRecordList(PieceworkRecord filter) {
        return pieceworkRecordMapper.selectList(filter);
    }

    @Override
    @Transactional
    public void createRecords(ProFeedback feedback) {
        if (feedback == null || feedback.getQuantityFeedback() == null) {
            throw new ServiceException("报工数据不完整，无法计件");
        }
        PieceRateRule rule = matchRule(feedback.getItemCode(), feedback.getProcessCode());
        if (rule == null) {
            throw new ServiceException("缺少计件规则，产品:" + feedback.getItemCode() + " 工序:" + feedback.getProcessCode());
        }

        PieceworkRecord record = new PieceworkRecord();
        record.setFeedbackId(feedback.getRecordId());
        record.setWorkorderId(feedback.getWorkorderId());
        record.setTaskId(feedback.getTaskId());
        record.setItemId(feedback.getItemId());
        record.setItemCode(feedback.getItemCode());
        record.setProcessId(feedback.getProcessId());
        record.setProcessCode(feedback.getProcessCode());
        record.setWorkstationId(feedback.getWorkstationId());
        record.setUserName(feedback.getUserName());
        record.setNickName(feedback.getNickName());
        record.setQtyFeedback(nvl(feedback.getQuantityFeedback()));
        record.setQtyOk(nvl(feedback.getQuantityQualified()));
        record.setQtyNg(nvl(feedback.getQuantityUnquanlified()));
        record.setPricingMethod(rule.getPricingMethod());
        record.setUnitPrice(rule.getPrice());

        BigDecimal qtyPriced = calcQty(record.getQtyOk(), record.getQtyNg(), record.getQtyFeedback(), rule);
        record.setQtyPriced(qtyPriced);
        record.setAmount(qtyPriced.multiply(rule.getPrice()));
        record.setStatus("UNSETTLED");
        record.setCreateTime(DateUtils.getNowDate());

        pieceworkRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public void adjustByInspection(Long feedbackId, BigDecimal qtyOk, BigDecimal qtyNg) {
        PieceworkRecord filter = new PieceworkRecord();
        filter.setFeedbackId(feedbackId);
        List<PieceworkRecord> records = pieceworkRecordMapper.selectList(filter);
        if (records == null || records.isEmpty()) {
            return;
        }
        for (PieceworkRecord r : records) {
            if ("SETTLED".equalsIgnoreCase(r.getStatus())) {
                throw new ServiceException("已结算记录无法调整质检结果");
            }
            PieceRateRule rule = matchRule(r.getItemCode(), r.getProcessCode());
            if (rule == null) {
                continue;
            }
            r.setQtyOk(nvl(qtyOk));
            r.setQtyNg(nvl(qtyNg));
            BigDecimal priced = calcQty(r.getQtyOk(), r.getQtyNg(), r.getQtyFeedback(), rule);
            r.setQtyPriced(priced);
            r.setAmount(priced.multiply(rule.getPrice()));
            r.setUpdateTime(DateUtils.getNowDate());
            pieceworkRecordMapper.updateQuantities(r);
        }
    }

    @Override
    @Transactional
    public void voidByFeedback(Long feedbackId) {
        pieceworkRecordMapper.voidByFeedback(feedbackId);
    }

    // 结算
    @Override
    public PieceworkSettlement selectSettlement(Long id) {
        return pieceworkSettlementMapper.selectById(id);
    }

    @Override
    public List<PieceworkSettlement> selectSettlementList(PieceworkSettlement filter) {
        return pieceworkSettlementMapper.selectList(filter);
    }

    @Override
    @Transactional
    public PieceworkSettlement generateSettlement(Date from, Date to, List<String> userNames) {
        if (from == null || to == null || userNames == null || userNames.isEmpty()) {
            throw new ServiceException("结算参数不完整");
        }
        List<PieceworkRecord> records = pieceworkRecordMapper.selectUnsettledByPeriodAndUsers(from, to, userNames);
        if (records.isEmpty()) {
            throw new ServiceException("没有可结算的计件明细");
        }
        PieceworkSettlement settlement = new PieceworkSettlement();
        settlement.setSettlementCode(generateCode());
        settlement.setPeriodFrom(from);
        settlement.setPeriodTo(to);
        settlement.setTargetType("USER");
        settlement.setTargetId(StringUtils.join(userNames, ","));
        settlement.setTargetName(settlement.getTargetId());
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PieceworkRecord r : records) {
            totalQty = totalQty.add(nvl(r.getQtyPriced()));
            totalAmount = totalAmount.add(nvl(r.getAmount()));
        }
        settlement.setTotalQty(totalQty);
        settlement.setTotalAmount(totalAmount);
        settlement.setStatus("DRAFT");
        settlement.setCreateTime(DateUtils.getNowDate());
        pieceworkSettlementMapper.insert(settlement);

        List<PieceworkSettlementLine> lines = new ArrayList<>();
        for (PieceworkRecord r : records) {
            PieceworkSettlementLine line = new PieceworkSettlementLine();
            line.setSettlementId(settlement.getId());
            line.setRecordId(r.getId());
            line.setQtyPriced(r.getQtyPriced());
            line.setUnitPrice(r.getUnitPrice());
            line.setAmount(r.getAmount());
            line.setFeedbackId(r.getFeedbackId());
            line.setWorkorderId(r.getWorkorderId());
            line.setItemCode(r.getItemCode());
            line.setProcessCode(r.getProcessCode());
            line.setUserName(r.getUserName());
            line.setNickName(r.getNickName());
            line.setCreateTime(DateUtils.getNowDate());
            lines.add(line);
        }
        pieceworkSettlementLineMapper.batchInsert(lines);
        return settlement;
    }

    @Override
    @Transactional
    public void confirmSettlement(Long settlementId, String user) {
        PieceworkSettlement settlement = pieceworkSettlementMapper.selectById(settlementId);
        if (settlement == null) {
            throw new ServiceException("结算单不存在");
        }
        if ("CONFIRMED".equalsIgnoreCase(settlement.getStatus())) {
            return;
        }
        if ("VOID".equalsIgnoreCase(settlement.getStatus())) {
            throw new ServiceException("已作废结算单不可确认");
        }
        // 确认时更新计件记录状态为已结算
        List<PieceworkSettlementLine> lines = pieceworkSettlementLineMapper.selectBySettlementId(settlementId);
        for (PieceworkSettlementLine line : lines) {
            pieceworkRecordMapper.updateStatus(line.getRecordId(), "SETTLED", settlementId);
        }
        settlement.setStatus("CONFIRMED");
        settlement.setConfirmedBy(user);
        settlement.setConfirmedTime(DateUtils.getNowDate());
        pieceworkSettlementMapper.update(settlement);
    }

    @Override
    @Transactional
    public void voidSettlement(Long settlementId) {
        PieceworkSettlement settlement = pieceworkSettlementMapper.selectById(settlementId);
        if (settlement == null) {
            throw new ServiceException("结算单不存在");
        }
        if ("CONFIRMED".equalsIgnoreCase(settlement.getStatus())) {
            throw new ServiceException("已确认结算单不可作废");
        }
        List<PieceworkSettlementLine> lines = pieceworkSettlementLineMapper.selectBySettlementId(settlementId);
        for (PieceworkSettlementLine line : lines) {
            pieceworkRecordMapper.updateStatus(line.getRecordId(), "UNSETTLED", null);
        }
        pieceworkSettlementLineMapper.deleteBySettlementId(settlementId);
        pieceworkSettlementMapper.updateStatus(settlementId, "VOID");
    }

    private PieceRateRule matchRule(String itemCode, String processCode) {
        List<PieceRateRule> rules = pieceRateRuleMapper.matchRules(itemCode, processCode, new Date());
        if (rules == null || rules.isEmpty()) {
            return null;
        }
        return rules.get(0);
    }

    private BigDecimal calcQty(BigDecimal qtyOk, BigDecimal qtyNg, BigDecimal qtyFeedback, PieceRateRule rule) {
        String method = rule.getPricingMethod();
        if (METHOD_TOTAL.equalsIgnoreCase(method)) {
            return nvl(qtyFeedback);
        }
        if (METHOD_QUALIFIED_MINUS_NG.equalsIgnoreCase(method)) {
            BigDecimal ratio = rule.getNgDeductionRatio() == null ? BigDecimal.ONE : rule.getNgDeductionRatio();
            BigDecimal result = nvl(qtyOk).subtract(nvl(qtyNg).multiply(ratio));
            return result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
        }
        // default QUALIFIED
        return nvl(qtyOk);
    }

    private String generateCode() {
        return "PSET-" + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
    }

    private BigDecimal nvl(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }
}

