package com.ipo.app.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.ipo.app.dto.ApplicationCreatedEvent;
import com.ipo.app.entity.Mandate;
import com.ipo.app.repository.MandateRepository;

@Component
public class ApplicationCreatedListener {

    @Autowired
    private MandateRepository mandateRepository;

    @JmsListener(destination = "app.created.queue", containerFactory = "queueListenerFactory")
    public void handleApplicationCreated(ApplicationCreatedEvent event) {
        System.out.println("Mock: Calling bank API to create mandate for application " + event.getApplicationId()
                + " for amount " + event.getAmount() + ".");

        Mandate mandate = new Mandate();
        mandate.setApplicationId(event.getApplicationId());
        mandate.setAmount(event.getAmount());
        mandate.setStatus(Mandate.Status.PENDING);
        mandateRepository.save(mandate);
    }
}