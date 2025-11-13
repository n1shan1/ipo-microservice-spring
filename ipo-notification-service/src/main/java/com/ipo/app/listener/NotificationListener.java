package com.ipo.app.listener;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.ipo.app.dto.AllotmentDoneEvent;

@Component
public class NotificationListener {
    @JmsListener(destination = "allotment.completed", containerFactory = "topicListenerFactory")
    public void handleAllotmentDone(AllotmentDoneEvent event) {
        // Send congratulations to winners
        event.getWinnerApplicationIds()
                .forEach(appId -> System.out.println("Mock: Sending 'CONGRATS' email to user " + appId + "."));

        // Send sorry messages to non-winners
        event.getNonWinnerApplicationIds()
                .forEach(appId -> System.out.println("Mock: Sending 'SORRY' email to user " + appId + "."));
    }
}