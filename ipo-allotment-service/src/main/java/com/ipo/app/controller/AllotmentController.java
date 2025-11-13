package com.ipo.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ipo.app.entity.Allotment;
import com.ipo.app.repository.AllotmentRepository;
import com.ipo.app.scheduler.LotteryScheduler;

@RestController
@RequestMapping("/api/v1/allotment")
public class AllotmentController {

    @Autowired
    private LotteryScheduler lotteryScheduler;

    @Autowired
    private AllotmentRepository allotmentRepository;

    @PostMapping("/trigger")
    public ResponseEntity<String> triggerAllotment() {
        System.out.println("Allotment trigger endpoint called");
        try {
            lotteryScheduler.runAllotmentProcess("testipo");
            return ResponseEntity.ok("Allotment process triggered successfully");
        } catch (Exception e) {
            System.out.println("Error in allotment trigger: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{ipoId}/results")
    public ResponseEntity<Allotment> getLatestAllotment(@PathVariable String ipoId) {
        return allotmentRepository.findTopByIpoIdOrderByIdDesc(ipoId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}