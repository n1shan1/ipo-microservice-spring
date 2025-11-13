package com.ipo.app.scheduler;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.ipo.app.dto.AllotmentDoneEvent;
import com.ipo.app.service.SettlementService;

@Component
public class SettlementScheduler {

    @Autowired
    private SettlementService settlementService;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Listen for allotment completion events
     * When allotment is done, automatically trigger settlement process
     */
    @JmsListener(destination = "allotment.completed", containerFactory = "topicListenerFactory")
    public void onAllotmentCompleted(AllotmentDoneEvent event) {
        try {
            System.out.println("Received allotment completion event for IPO: " + event.getIpoId());

            String ipoId = event.getIpoId();
            List<String> winnerApplicationIds = new ArrayList<>(event.getWinnerApplicationIds());

            if (!winnerApplicationIds.isEmpty()) {
                System.out.println("Processing settlement for IPO: " + ipoId +
                                 " with " + winnerApplicationIds.size() + " winners");
                settlementService.processSettlement(ipoId, winnerApplicationIds);
            }

        } catch (Exception e) {
            System.err.println("Error processing allotment completion event: " + e.getMessage());
        }
    }

    /**
     * Extract IPO ID from allotment completion message
     */
    private String extractIpoIdFromMessage(String message) {
        // Mock implementation - in real scenario, parse JSON message
        // For now, assume message contains IPO ID
        return "testipo"; // Default for testing
    }

    /**
     * Get allotment results from allotment service
     */
    private List<String> getAllotmentResults(String ipoId) {
        try {
            // Call allotment service to get results
            String allotmentUrl = "http://ipo-allotment-service:8083/api/v1/allotment/" + ipoId + "/results";

            // In real implementation, this would deserialize the response
            // For mock purposes, we'll simulate getting winner IDs
            return List.of("c6f49448-ec9b-410a-a710-81c6e7bd9dbf"); // Mock winner

        } catch (Exception e) {
            System.err.println("Error fetching allotment results: " + e.getMessage());
            return List.of();
        }
    }
}