package com.ipo.app.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ipo.app.entity.Settlement;
import com.ipo.app.service.SettlementService;

@RestController
@RequestMapping("/api/v1/settlement")
public class SettlementController {

    @Autowired
    private SettlementService settlementService;

    /**
     * Get settlements by IPO ID
     */
    @GetMapping("/ipo/{ipoId}")
    public ResponseEntity<List<Settlement>> getSettlementsByIpoId(@PathVariable String ipoId) {
        List<Settlement> settlements = settlementService.getSettlementsByIpoId(ipoId);
        return ResponseEntity.ok(settlements);
    }

    /**
     * Get settlement by application ID
     */
    @GetMapping("/application/{applicationId}")
    public ResponseEntity<Settlement> getSettlementByApplicationId(@PathVariable String applicationId) {
        Optional<Settlement> settlement = settlementService.getSettlementByApplicationId(applicationId);
        return settlement.map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get settlements by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Settlement>> getSettlementsByStatus(@PathVariable String status) {
        List<Settlement> settlements = settlementService.getSettlementsByStatus(status);
        return ResponseEntity.ok(settlements);
    }

    /**
     * Manually trigger settlement process for an IPO
     * This endpoint accepts allotment results and processes settlements
     */
    @PostMapping("/process/{ipoId}")
    public ResponseEntity<String> processSettlement(@PathVariable String ipoId,
                                                   @RequestBody List<String> winnerApplicationIds) {
        try {
            settlementService.processSettlement(ipoId, winnerApplicationIds);
            return ResponseEntity.ok("Settlement process initiated for IPO: " + ipoId);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error processing settlement: " + e.getMessage());
        }
    }

    /**
     * Get settlement statistics
     */
    @GetMapping("/stats/{ipoId}")
    public ResponseEntity<SettlementStats> getSettlementStats(@PathVariable String ipoId) {
        List<Settlement> settlements = settlementService.getSettlementsByIpoId(ipoId);

        long total = settlements.size();
        long completed = settlements.stream()
                .filter(s -> "COMPLETED".equals(s.getSettlementStatus()))
                .count();
        long failed = settlements.stream()
                .filter(s -> "FAILED".equals(s.getSettlementStatus()))
                .count();
        long pending = settlements.stream()
                .filter(s -> "PENDING".equals(s.getSettlementStatus()) ||
                           "PROCESSING".equals(s.getSettlementStatus()))
                .count();

        SettlementStats stats = new SettlementStats(total, completed, failed, pending);
        return ResponseEntity.ok(stats);
    }

    /**
     * Inner class for settlement statistics
     */
    public static class SettlementStats {
        private long total;
        private long completed;
        private long failed;
        private long pending;

        public SettlementStats(long total, long completed, long failed, long pending) {
            this.total = total;
            this.completed = completed;
            this.failed = failed;
            this.pending = pending;
        }

        // Getters
        public long getTotal() { return total; }
        public long getCompleted() { return completed; }
        public long getFailed() { return failed; }
        public long getPending() { return pending; }
    }
}