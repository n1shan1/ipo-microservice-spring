package com.ipo.app.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ipo.app.dto.MandateApprovedEvent;
import com.ipo.app.dto.WebhookPayload;
import com.ipo.app.entity.Mandate;
import com.ipo.app.repository.MandateRepository;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentWebhookController {

    @Autowired
    private MandateRepository mandateRepository;

    @Autowired
    private JmsTemplate jmsTemplate;

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody WebhookPayload payload) {
        System.out.println("Mock: Validating webhook signature...");

        Optional<Mandate> mandateOpt = mandateRepository.findByApplicationId(payload.getApplicationId());
        if (mandateOpt.isPresent()) {
            Mandate mandate = mandateOpt.get();
            if ("APPROVED".equals(payload.getStatus())) {

                mandate.setStatus(Mandate.Status.APPROVED);
                mandate.setBankReferenceId(payload.getBankReferenceId());
                mandateRepository.save(mandate);

                MandateApprovedEvent event = new MandateApprovedEvent();
                event.setApplicationId(payload.getApplicationId());
                jmsTemplate.convertAndSend("mandate.approved.topic", event);
            } else {
                // Payment failed
                mandate.setStatus(Mandate.Status.FAILED);
                mandateRepository.save(mandate);
            }
        }
        return ResponseEntity.ok().build();
    }
}