package com.ktg.mes.pay.domain;

import com.ktg.common.annotation.Excel;
import com.ktg.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 计件明细，源自报工
 */
public class PieceworkRecord extends BaseEntity {

    private Long id;
    private Long feedbackId;
    private Long workorderId;
    private Long taskId;
    private Long itemId;
    private String itemCode;
    private Long processId;
    private String processCode;
    private Long workstationId;
    private String userName;
    private String nickName;
    private BigDecimal qtyFeedback;
    private BigDecimal qtyOk;
    private BigDecimal qtyNg;
    private String pricingMethod;
    private BigDecimal unitPrice;
    private BigDecimal qtyPriced;
    private BigDecimal amount;
    private String status; // UNSETTLED/SETTLED/VOID
    private Long settleId;
    private Date createTime;
    private Date updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(Long feedbackId) {
        this.feedbackId = feedbackId;
    }

    public Long getWorkorderId() {
        return workorderId;
    }

    public void setWorkorderId(Long workorderId) {
        this.workorderId = workorderId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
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

    public Long getWorkstationId() {
        return workstationId;
    }

    public void setWorkstationId(Long workstationId) {
        this.workstationId = workstationId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public BigDecimal getQtyFeedback() {
        return qtyFeedback;
    }

    public void setQtyFeedback(BigDecimal qtyFeedback) {
        this.qtyFeedback = qtyFeedback;
    }

    public BigDecimal getQtyOk() {
        return qtyOk;
    }

    public void setQtyOk(BigDecimal qtyOk) {
        this.qtyOk = qtyOk;
    }

    public BigDecimal getQtyNg() {
        return qtyNg;
    }

    public void setQtyNg(BigDecimal qtyNg) {
        this.qtyNg = qtyNg;
    }

    public String getPricingMethod() {
        return pricingMethod;
    }

    public void setPricingMethod(String pricingMethod) {
        this.pricingMethod = pricingMethod;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getQtyPriced() {
        return qtyPriced;
    }

    public void setQtyPriced(BigDecimal qtyPriced) {
        this.qtyPriced = qtyPriced;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getSettleId() {
        return settleId;
    }

    public void setSettleId(Long settleId) {
        this.settleId = settleId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}

