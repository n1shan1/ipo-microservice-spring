package com.ipo.app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "settlements")
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ipoId;
    private String applicationId;
    private String investorId;
    private Integer allottedLots;
    private BigDecimal sharePrice;
    private BigDecimal totalAmount;
    private String settlementStatus; // PENDING, PROCESSING, COMPLETED, FAILED
    private String bankReferenceId;
    private LocalDateTime settlementDate;
    private String failureReason;

    public Settlement() {}

    public Settlement(String ipoId, String applicationId, String investorId,
                     Integer allottedLots, BigDecimal sharePrice, BigDecimal totalAmount) {
        this.ipoId = ipoId;
        this.applicationId = applicationId;
        this.investorId = investorId;
        this.allottedLots = allottedLots;
        this.sharePrice = sharePrice;
        this.totalAmount = totalAmount;
        this.settlementStatus = "PENDING";
        this.settlementDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIpoId() {
        return ipoId;
    }

    public void setIpoId(String ipoId) {
        this.ipoId = ipoId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getInvestorId() {
        return investorId;
    }

    public void setInvestorId(String investorId) {
        this.investorId = investorId;
    }

    public Integer getAllottedLots() {
        return allottedLots;
    }

    public void setAllottedLots(Integer allottedLots) {
        this.allottedLots = allottedLots;
    }

    public BigDecimal getSharePrice() {
        return sharePrice;
    }

    public void setSharePrice(BigDecimal sharePrice) {
        this.sharePrice = sharePrice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getSettlementStatus() {
        return settlementStatus;
    }

    public void setSettlementStatus(String settlementStatus) {
        this.settlementStatus = settlementStatus;
    }

    public String getBankReferenceId() {
        return bankReferenceId;
    }

    public void setBankReferenceId(String bankReferenceId) {
        this.bankReferenceId = bankReferenceId;
    }

    public LocalDateTime getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(LocalDateTime settlementDate) {
        this.settlementDate = settlementDate;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Settlement that = (Settlement) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Settlement{" +
                "id=" + id +
                ", ipoId='" + ipoId + '\'' +
                ", applicationId='" + applicationId + '\'' +
                ", investorId='" + investorId + '\'' +
                ", allottedLots=" + allottedLots +
                ", totalAmount=" + totalAmount +
                ", settlementStatus='" + settlementStatus + '\'' +
                ", bankReferenceId='" + bankReferenceId + '\'' +
                '}';
    }
}