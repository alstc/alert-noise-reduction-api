package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.response.ShadowAlertResponse;
import com.example.alertnoisereduction.entity.AlertEvent;
import com.example.alertnoisereduction.entity.AlertRule;
import com.example.alertnoisereduction.entity.Customer;
import com.example.alertnoisereduction.repository.AlertEventRepository;
import com.example.alertnoisereduction.repository.AlertRuleRepository;
import com.example.alertnoisereduction.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeyCustomerEscalationService {

    private final AlertEventRepository eventRepository;
    private final CustomerRepository customerRepository;
    private final AlertRuleRepository ruleRepository;

    @Transactional
    public ShadowAlertResponse createShadowAlert(Integer customerId, Integer ruleId, 
                                                Double triggeredValue, Double priorityScore) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            ShadowAlertResponse response = new ShadowAlertResponse();
            response.setSuccess(false);
            response.setReason("Customer not found");
            return response;
        }

        Customer customer = customerOpt.get();
        if (!Boolean.TRUE.equals(customer.getIsKeyCustomer())) {
            ShadowAlertResponse response = new ShadowAlertResponse();
            response.setSuccess(false);
            response.setReason("not_key_customer");
            return response;
        }

        AlertRule rule = ruleRepository.findById(ruleId).orElse(null);
        if (rule == null) {
            ShadowAlertResponse response = new ShadowAlertResponse();
            response.setSuccess(false);
            response.setReason("Rule not found");
            return response;
        }

        AlertEvent shadowEvent = new AlertEvent();
        shadowEvent.setCustomer(customer);
        shadowEvent.setAlertRule(rule);
        shadowEvent.setStatus("shadow");
        shadowEvent.setPriorityScore(priorityScore * 1.5);
        shadowEvent.setTriggeredValue(triggeredValue);
        shadowEvent.setIsSuppressed(false);
        shadowEvent.setIsShadow(true);
        shadowEvent.setOccurredAt(LocalDateTime.now());

        AlertEvent savedEvent = eventRepository.save(shadowEvent);

        ShadowAlertResponse response = new ShadowAlertResponse();
        response.setSuccess(true);
        response.setShadowEventId(savedEvent.getId());
        response.setCustomerId(customerId);
        response.setCustomerName(customer.getName());
        response.setOriginalPriority(priorityScore);
        response.setEscalatedPriority(priorityScore * 1.5);
        response.setEscalationType("shadow_alert");
        return response;
    }

    public List<Map<String, Object>> getShadowAlerts(Integer customerId) {
        List<AlertEvent> shadows = customerId != null 
                ? eventRepository.findByIsShadowTrueAndCustomerId(customerId)
                : eventRepository.findByIsShadowTrue();

        List<Map<String, Object>> results = new ArrayList<>();
        for (AlertEvent shadow : shadows) {
            Optional<Customer> customerOpt = customerRepository.findById(shadow.getCustomer().getId());
            
            Map<String, Object> result = new HashMap<>();
            result.put("id", shadow.getId());
            result.put("customerId", shadow.getCustomer().getId());
            result.put("customerName", customerOpt.map(Customer::getName).orElse("Unknown"));
            result.put("ruleId", shadow.getAlertRule().getId());
            result.put("status", shadow.getStatus());
            result.put("priorityScore", shadow.getPriorityScore());
            result.put("triggeredValue", shadow.getTriggeredValue());
            result.put("occurredAt", shadow.getOccurredAt().toString());
            results.add(result);
        }

        return results;
    }

    @Transactional
    public Map<String, Object> escalateToPriority(Integer eventId, String escalationReason) {
        Optional<AlertEvent> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Event not found");
            return result;
        }

        AlertEvent event = eventOpt.get();
        Optional<Customer> customerOpt = customerRepository.findById(event.getCustomer().getId());
        
        if (customerOpt.isEmpty() || !Boolean.TRUE.equals(customerOpt.get().getIsKeyCustomer())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("reason", "not_key_customer");
            return result;
        }

        double oldPriority = event.getPriorityScore() != null ? event.getPriorityScore() : 0;
        double newPriority = oldPriority * 2.0;

        event.setPriorityScore(newPriority);
        event.setStatus("escalated");
        eventRepository.save(event);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("eventId", eventId);
        result.put("oldPriority", oldPriority);
        result.put("newPriority", newPriority);
        result.put("escalationReason", escalationReason);
        return result;
    }

    public List<Map<String, Object>> getEscalationCandidates(Double minPriority) {
        List<AlertEvent> events = eventRepository.findByPriorityScoreGreaterThanEqualAndStatusIn(
                minPriority != null ? minPriority : 5.0, List.of("firing", "pending"));

        List<Map<String, Object>> candidates = new ArrayList<>();
        for (AlertEvent event : events) {
            Optional<Customer> customerOpt = customerRepository.findById(event.getCustomer().getId());
            
            if (customerOpt.isPresent() && Boolean.TRUE.equals(customerOpt.get().getIsKeyCustomer())) {
                Map<String, Object> candidate = new HashMap<>();
                candidate.put("eventId", event.getId());
                candidate.put("customerId", event.getCustomer().getId());
                candidate.put("customerName", customerOpt.get().getName());
                candidate.put("ruleId", event.getAlertRule().getId());
                candidate.put("priorityScore", event.getPriorityScore());
                candidate.put("triggeredValue", event.getTriggeredValue());
                candidate.put("status", event.getStatus());
                candidate.put("isKeyCustomer", true);
                candidates.add(candidate);
            }
        }

        return candidates;
    }

    @Transactional
    public Map<String, Object> suppressButShadow(Integer customerId, Integer ruleId, 
                                                Double triggeredValue, Double priorityScore) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        
        if (customerOpt.isEmpty() || !Boolean.TRUE.equals(customerOpt.get().getIsKeyCustomer())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("reason", "not_key_customer");
            return result;
        }

        Customer customer = customerOpt.get();
        AlertRule rule = ruleRepository.findById(ruleId).orElse(null);
        if (rule == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        AlertEvent suppressedEvent = new AlertEvent();
        suppressedEvent.setCustomer(customer);
        suppressedEvent.setAlertRule(rule);
        suppressedEvent.setStatus("suppressed");
        suppressedEvent.setPriorityScore(priorityScore);
        suppressedEvent.setTriggeredValue(triggeredValue);
        suppressedEvent.setIsSuppressed(true);
        suppressedEvent.setIsShadow(true);
        suppressedEvent.setOccurredAt(LocalDateTime.now());

        AlertEvent shadowEvent = new AlertEvent();
        shadowEvent.setCustomer(customer);
        shadowEvent.setAlertRule(rule);
        shadowEvent.setStatus("shadow");
        shadowEvent.setPriorityScore(priorityScore * 1.5);
        shadowEvent.setTriggeredValue(triggeredValue);
        shadowEvent.setIsSuppressed(false);
        shadowEvent.setIsShadow(true);
        shadowEvent.setOccurredAt(LocalDateTime.now());

        AlertEvent savedSuppressed = eventRepository.save(suppressedEvent);
        AlertEvent savedShadow = eventRepository.save(shadowEvent);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("suppressedEventId", savedSuppressed.getId());
        result.put("shadowEventId", savedShadow.getId());
        result.put("customerName", customer.getName());
        result.put("message", "Alert suppressed but shadow alert created for key customer");
        return result;
    }
}