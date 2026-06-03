package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.request.AlertEventCreateRequest;
import com.example.alertnoisereduction.dto.response.AlertEventResponse;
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
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertEventService {

    private final AlertEventRepository eventRepository;
    private final CustomerRepository customerRepository;
    private final AlertRuleRepository ruleRepository;

    @Transactional
    public AlertEventResponse createAlertEvent(AlertEventCreateRequest request) {
        Optional<Customer> customerOpt = customerRepository.findById(request.getCustomerId());
        Optional<AlertRule> ruleOpt = ruleRepository.findById(request.getRuleId());

        if (customerOpt.isEmpty()) {
            return null;
        }
        if (ruleOpt.isEmpty()) {
            return null;
        }

        AlertEvent event = new AlertEvent();
        event.setCustomer(customerOpt.get());
        event.setAlertRule(ruleOpt.get());
        event.setStatus(request.getStatus());
        event.setPriorityScore(request.getPriorityScore());
        event.setTriggeredValue(request.getTriggeredValue());
        event.setIsSuppressed(request.getIsSuppressed() != null ? request.getIsSuppressed() : false);
        event.setIsShadow(request.getIsShadow() != null ? request.getIsShadow() : false);
        event.setOccurredAt(LocalDateTime.now());

        AlertEvent savedEvent = eventRepository.save(event);
        return AlertEventResponse.fromEntity(savedEvent);
    }

    public List<AlertEventResponse> getAllAlertEvents() {
        return eventRepository.findAll().stream()
                .map(AlertEventResponse::fromEntity)
                .toList();
    }

    public AlertEventResponse getAlertEventById(Integer id) {
        return eventRepository.findById(id)
                .map(AlertEventResponse::fromEntity)
                .orElse(null);
    }

    public List<AlertEventResponse> getAlertEventsByCustomerId(Integer customerId) {
        return eventRepository.findByCustomerId(customerId).stream()
                .map(AlertEventResponse::fromEntity)
                .toList();
    }

    public List<AlertEventResponse> getAlertEventsByStatus(String status) {
        return eventRepository.findByStatus(status).stream()
                .map(AlertEventResponse::fromEntity)
                .toList();
    }

    @Transactional
    public AlertEventResponse updateAlertEventStatus(Integer id, String status) {
        Optional<AlertEvent> eventOpt = eventRepository.findById(id);
        if (eventOpt.isEmpty()) {
            return null;
        }

        AlertEvent event = eventOpt.get();
        event.setStatus(status);
        if ("resolved".equals(status)) {
            event.setResolvedAt(LocalDateTime.now());
        }

        AlertEvent updatedEvent = eventRepository.save(event);
        return AlertEventResponse.fromEntity(updatedEvent);
    }

    @Transactional
    public boolean deleteAlertEvent(Integer id) {
        if (!eventRepository.existsById(id)) {
            return false;
        }
        eventRepository.deleteById(id);
        return true;
    }
}