package com.ipo.app.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.ipo.app.entity.Settlement;
import com.ipo.app.repository.SettlementRepository;

@Service
public class SettlementService {

    @Autowired
    private SettlementRepository settlementRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final BigDecimal SHARE_PRICE = new BigDecimal("100.00"); // Mock share price

    /**
     * Process settlement for allotment winners
     */
    @Transactional
    public void processSettlement(String ipoId, List<String> winnerApplicationIds) {
        for (String applicationId : winnerApplicationIds) {
            try {
                // Get application details from application service
                var applicationDetails = getApplicationDetails(applicationId);
                if (applicationDetails == null) {
                    continue;
                }

                Integer allottedLots = applicationDetails.getLots();
                BigDecimal totalAmount = SHARE_PRICE.multiply(BigDecimal.valueOf(allottedLots));

                // Create settlement record
                Settlement settlement = new Settlement(
                    ipoId,
                    applicationId,
                    applicationDetails.getInvestorId(),
                    allottedLots,
                    SHARE_PRICE,
                    totalAmount
                );

                settlement.setSettlementStatus("PROCESSING");
                settlementRepository.save(settlement);

                // Process bank deduction (mock implementation)
                boolean deductionSuccess = processBankDeduction(
                    applicationDetails.getInvestorId(),
                    applicationDetails.getUserUpiId(),
                    totalAmount
                );

                if (deductionSuccess) {
                    settlement.setSettlementStatus("COMPLETED");
                    settlement.setBankReferenceId("BANK_REF_" + System.currentTimeMillis());
                } else {
                    settlement.setSettlementStatus("FAILED");
                    settlement.setFailureReason("Bank deduction failed - insufficient funds");
                }

                settlementRepository.save(settlement);

            } catch (Exception e) {
                // Create failed settlement record
                Settlement failedSettlement = new Settlement();
                failedSettlement.setIpoId(ipoId);
                failedSettlement.setApplicationId(applicationId);
                failedSettlement.setSettlementStatus("FAILED");
                failedSettlement.setFailureReason("Exception during settlement: " + e.getMessage());
                settlementRepository.save(failedSettlement);
            }
        }
    }

    /**
     * Mock method to get application details from application service
     */
    private ApplicationDetails getApplicationDetails(String applicationId) {
        try {
            // In real implementation, this would call the application service
            // For mock purposes, we'll return dummy data
            return new ApplicationDetails("investor123", 5, "user@upi");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Mock method to process bank deduction
     * In real implementation, this would integrate with bank APIs
     */
    private boolean processBankDeduction(String investorId, String upiId, BigDecimal amount) {
        try {
            // Mock bank API call - simulate 90% success rate
            Thread.sleep(100); // Simulate network delay

            // Mock logic: fail if amount > 50000 (simulate insufficient funds)
            if (amount.compareTo(new BigDecimal("50000")) > 0) {
                return false;
            }

            // Random failure simulation (10% failure rate)
            return Math.random() > 0.1;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get settlements by IPO ID
     */
    public List<Settlement> getSettlementsByIpoId(String ipoId) {
        return settlementRepository.findByIpoId(ipoId);
    }

    /**
     * Get settlement by application ID
     */
    public Optional<Settlement> getSettlementByApplicationId(String applicationId) {
        return settlementRepository.findByApplicationId(applicationId);
    }

    /**
     * Get settlements by status
     */
    public List<Settlement> getSettlementsByStatus(String status) {
        return settlementRepository.findBySettlementStatus(status);
    }

    /**
     * Inner class for application details (mock)
     */
    private static class ApplicationDetails {
        private String investorId;
        private Integer lots;
        private String userUpiId;

        public ApplicationDetails(String investorId, Integer lots, String userUpiId) {
            this.investorId = investorId;
            this.lots = lots;
            this.userUpiId = userUpiId;
        }

        public String getInvestorId() { return investorId; }
        public Integer getLots() { return lots; }
        public String getUserUpiId() { return userUpiId; }
    }
}