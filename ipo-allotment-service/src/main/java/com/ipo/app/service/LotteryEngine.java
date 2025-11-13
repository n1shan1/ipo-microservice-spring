package com.ipo.app.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class LotteryEngine {

    public Set<String> runLottery(List<String> allApprovedIds, int totalLotsAvailable, String seed) {
        // If we have fewer applicants than available lots, everyone wins
        if (allApprovedIds.size() <= totalLotsAvailable) {
            return new HashSet<>(allApprovedIds);
        }

        // Calculate hash scores for each applicant
        List<ApplicantScore> scores = new ArrayList<>();
        for (String appId : allApprovedIds) {
            String hash = sha256(seed + ":" + appId); // Unique hash per applicant
            scores.add(new ApplicantScore(appId, hash));
        }

        // Sort by hash (lexicographical order - appears random)
        scores.sort(Comparator.comparing(ApplicantScore::getHash));

        // Select top winners
        Set<String> winners = new HashSet<>();
        for (int i = 0; i < totalLotsAvailable && i < scores.size(); i++) {
            winners.add(scores.get(i).getAppId());
        }

        return winners;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static class ApplicantScore {
        private String appId;
        private String hash;

        public ApplicantScore(String appId, String hash) {
            this.appId = appId;
            this.hash = hash;
        }

        public String getAppId() {
            return appId;
        }

        public String getHash() {
            return hash;
        }
    }
}