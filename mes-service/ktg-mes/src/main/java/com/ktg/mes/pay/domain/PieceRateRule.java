package com.ktg.mes.pay.domain;

import com.ktg.common.annotation.Excel;
import com.ktg.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 计件计价规则（产品+工序）
 */
public class PieceRateRule extends BaseEntity {

    private Long id;

    @Excel(name = "产品物料ID")
    private Long itemId;

    @Excel(name = "产品物料编码")
    private String itemCode;

    @Excel(name = "工序ID")
    private Long processId;

    @Excel(name = "工序编码")
    private String processCode;

    /**
     * QUALIFIED / TOTAL / QUALIFIED_MINUS_NG
     */
    @Excel(name = "计价方式")
    private String pricingMethod;

    @Excel(name = "单价")
    private BigDecimal price;

    /**
     * 不良扣减比例，0-1
     */
    private BigDecimal ngDeductionRatio;

    private Date effectiveFrom;

    private Date effectiveTo;

    private Integer priority;

    /**
     * 0 启用 1 停用
     */
    private String status;

    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getProcessCode() {
        return processCode;
    }

    public void setProcessCode(String processCode) {
        this.processCode = processCode;
    }

    public String getPricingMethod() {
        return pricingMethod;
    }

    public void setPricingMethod(String pricingMethod) {
        this.pricingMethod = pricingMethod;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getNgDeductionRatio() {
        return ngDeductionRatio;
    }

    public void setNgDeductionRatio(BigDecimal ngDeductionRatio) {
        this.ngDeductionRatio = ngDeductionRatio;
    }

    public Date getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(Date effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public Date getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(Date effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}

