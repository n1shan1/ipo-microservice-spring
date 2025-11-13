package com.ipo.app.scheduler;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.ipo.app.dto.AllotmentDoneEvent;
import com.ipo.app.entity.Allotment;
import com.ipo.app.repository.AllotmentRepository;
import com.ipo.app.service.LotteryEngine;

@Component
public class LotteryScheduler {

    @Autowired
    private LotteryEngine lotteryEngine;

    @Autowired
    private AllotmentRepository allotmentRepository;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private RestTemplate restTemplate;

    @Scheduled(cron = "0 0 0 * * ?")
    public void runAllotmentProcess() {
        runAllotmentProcess("testipo"); // Default IPO ID for scheduled execution
    }

    public void runAllotmentProcess(String ipoId) {
        System.out.println("Starting allotment process for IPO: " + ipoId);
        System.out.println("Calling application service at: http://ipo-application-service:8081/api/v1/ipo/" + ipoId + "/applications");

        List<String> approvedApplicationIds = restTemplate.exchange(
                "http://ipo-application-service:8081/api/v1/ipo/" + ipoId + "/applications",
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<String>>() {
                }).getBody();

        Set<String> winners = lotteryEngine.runLottery(approvedApplicationIds, 100, "seed");

        Set<String> nonWinners = new HashSet<>(approvedApplicationIds);
        nonWinners.removeAll(winners);

        Allotment allotment = new Allotment();
        allotment.setIpoId(ipoId);
        allotment.setWinnerApplicationIds(winners);
        allotment.setNonWinnerApplicationIds(nonWinners);
        allotmentRepository.save(allotment);

        AllotmentDoneEvent event = new AllotmentDoneEvent();
        event.setIpoId(ipoId);
        event.setWinnerApplicationIds(winners);
        event.setNonWinnerApplicationIds(nonWinners);
        jmsTemplate.convertAndSend("allotment.completed", event);
    }
}