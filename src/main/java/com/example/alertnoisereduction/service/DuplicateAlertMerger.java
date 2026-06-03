package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.response.MergeCheckResponse;
import com.example.alertnoisereduction.dto.response.MergeResultResponse;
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
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DuplicateAlertMerger {

    private final AlertEventRepository eventRepository;
    private final AlertRuleRepository ruleRepository;
    private final CustomerRepository customerRepository;

    public MergeCheckResponse mergeCandidateCheck(Integer customerId, Integer ruleId, LocalDateTime currentTime) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty()) {
            MergeCheckResponse response = new MergeCheckResponse();
            response.setIsMergeCandidate(false);
            response.setExistingEventIds(new ArrayList<>());
            return response;
        }

        AlertRule rule = ruleOpt.get();
        int windowHours = rule.getWindowHours();
        LocalDateTime cutoffTime = currentTime.minus(windowHours, ChronoUnit.HOURS);

        List<AlertEvent> recentEvents = eventRepository.findByCustomerIdAndRuleIdAndOccurredAtBetween(
                customerId, ruleId, cutoffTime, currentTime);

        List<AlertEvent> unsuppressedEvents = recentEvents.stream()
                .filter(e -> !Boolean.TRUE.equals(e.getIsSuppressed()))
                .toList();

        MergeCheckResponse response = new MergeCheckResponse();
        response.setIsMergeCandidate(!unsuppressedEvents.isEmpty());
        response.setExistingEventIds(unsuppressedEvents.stream().map(AlertEvent::getId).toList());
        return response;
    }

    @Transactional
    public MergeResultResponse performMerge(Integer customerId, Integer ruleId, Integer newEventId) {
        LocalDateTime currentTime = LocalDateTime.now();
        MergeCheckResponse checkResult = mergeCandidateCheck(customerId, ruleId, currentTime);

        if (!checkResult.getIsMergeCandidate()) {
            MergeResultResponse response = new MergeResultResponse();
            response.setMerged(false);
            response.setReason("no_duplicate");
            response.setNewEventId(newEventId);
            return response;
        }

        Optional<AlertEvent> newEventOpt = eventRepository.findById(newEventId);
        List<AlertEvent> existingEvents = checkResult.getExistingEventIds().stream()
                .map(id -> eventRepository.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .toList();

        List<Double> mergedValues = new ArrayList<>();
        for (AlertEvent e : existingEvents) {
            if (e.getTriggeredValue() != null) {
                mergedValues.add(e.getTriggeredValue());
            }
        }
        if (newEventOpt.isPresent() && newEventOpt.get().getTriggeredValue() != null) {
            mergedValues.add(newEventOpt.get().getTriggeredValue());
        }

        double avgValue = mergedValues.isEmpty() ? 0 : mergedValues.stream().mapToDouble(Double::doubleValue).average().orElse(0);

        for (AlertEvent event : existingEvents) {
            event.setIsSuppressed(true);
            event.setStatus("merged");
        }

        if (newEventOpt.isPresent()) {
            AlertEvent newEvent = newEventOpt.get();
            newEvent.setIsSuppressed(true);
            newEvent.setStatus("merged");
        }

        eventRepository.saveAll(existingEvents);
        if (newEventOpt.isPresent()) {
            eventRepository.save(newEventOpt.get());
        }

        MergeResultResponse response = new MergeResultResponse();
        response.setMerged(true);
        response.setReason("duplicate_suppressed");
        response.setMergedCount(existingEvents.size());
        response.setSuppressedEventIds(checkResult.getExistingEventIds());
        response.setNewEventId(newEventId);
        response.setMergedValueAverage(avgValue);
        return response;
    }

    public List<Map<String, Object>> getMergeGroups(LocalDateTime startDate, LocalDateTime endDate) {
        List<AlertEvent> events = eventRepository.findByOccurredAtBetween(startDate, endDate);
        
        Map<String, List<AlertEvent>> groups = new HashMap<>();
        for (AlertEvent event : events) {
            String key = event.getCustomer().getId() + "_" + event.getAlertRule().getId();
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(event);
        }

        List<Map<String, Object>> mergeGroups = new ArrayList<>();
        for (Map.Entry<String, List<AlertEvent>> entry : groups.entrySet()) {
            List<AlertEvent> groupEvents = entry.getValue();
            List<AlertEvent> suppressed = groupEvents.stream()
                    .filter(e -> Boolean.TRUE.equals(e.getIsSuppressed()))
                    .toList();

            if (!suppressed.isEmpty()) {
                Integer customerId = groupEvents.get(0).getCustomer().getId();
                Integer ruleId = groupEvents.get(0).getAlertRule().getId();
                
                Optional<Customer> customerOpt = customerRepository.findById(customerId);
                Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);

                Map<String, Object> group = new HashMap<>();
                group.put("customerId", customerId);
                group.put("customerName", customerOpt.map(Customer::getName).orElse("Unknown"));
                group.put("ruleId", ruleId);
                group.put("ruleName", ruleOpt.map(AlertRule::getName).orElse("Unknown"));
                group.put("totalEvents", groupEvents.size());
                group.put("suppressedCount", suppressed.size());
                group.put("suppressionRate", groupEvents.isEmpty() ? 0 : (double) suppressed.size() / groupEvents.size());
                
                List<Map<String, Object>> eventList = new ArrayList<>();
                for (AlertEvent e : groupEvents) {
                    Map<String, Object> eventMap = new HashMap<>();
                    eventMap.put("id", e.getId());
                    eventMap.put("occurredAt", e.getOccurredAt().toString());
                    eventMap.put("triggeredValue", e.getTriggeredValue());
                    eventMap.put("isSuppressed", e.getIsSuppressed());
                    eventList.add(eventMap);
                }
                group.put("events", eventList);
                mergeGroups.add(group);
            }
        }

        return mergeGroups;
    }
}