package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.request.UsageMetricBatchCreateRequest;
import com.example.alertnoisereduction.dto.request.UsageMetricCreateRequest;
import com.example.alertnoisereduction.dto.response.TrendResponse;
import com.example.alertnoisereduction.dto.response.UsageMetricResponse;
import com.example.alertnoisereduction.entity.Customer;
import com.example.alertnoisereduction.entity.UsageMetric;
import com.example.alertnoisereduction.repository.CustomerRepository;
import com.example.alertnoisereduction.repository.UsageMetricRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetricIngestionService {

    private final UsageMetricRepository metricRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public Map<String, Object> ingestSingleMetric(UsageMetricCreateRequest metricData) {
        Optional<Customer> customerOpt = customerRepository.findById(metricData.getCustomerId());
        if (customerOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Customer not found");
            return result;
        }

        Customer customer = customerOpt.get();
        UsageMetric metric = new UsageMetric();
        metric.setCustomer(customer);
        metric.setMetricName(metricData.getMetricName());
        metric.setMetricDate(metricData.getMetricDate());
        metric.setMetricValue(metricData.getMetricValue());

        UsageMetric savedMetric = metricRepository.save(metric);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("metricId", savedMetric.getId());
        result.put("customerId", savedMetric.getCustomer().getId());
        result.put("metricName", savedMetric.getMetricName());
        result.put("metricValue", savedMetric.getMetricValue());
        result.put("metricDate", savedMetric.getMetricDate());
        return result;
    }

    @Transactional
    public Map<String, Object> ingestBatchMetrics(UsageMetricBatchCreateRequest batchData) {
        Set<Integer> customerIds = new HashSet<>();
        for (UsageMetricCreateRequest metric : batchData.getMetrics()) {
            customerIds.add(metric.getCustomerId());
        }

        for (Integer cid : customerIds) {
            if (customerRepository.findById(cid).isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("error", "Customer " + cid + " not found");
                return result;
            }
        }

        List<UsageMetric> metrics = new ArrayList<>();
        for (UsageMetricCreateRequest metricData : batchData.getMetrics()) {
            Customer customer = customerRepository.findById(metricData.getCustomerId()).get();
            UsageMetric metric = new UsageMetric();
            metric.setCustomer(customer);
            metric.setMetricName(metricData.getMetricName());
            metric.setMetricDate(metricData.getMetricDate());
            metric.setMetricValue(metricData.getMetricValue());
            metrics.add(metric);
        }

        List<UsageMetric> savedMetrics = metricRepository.saveAll(metrics);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("ingestedCount", savedMetrics.size());
        result.put("metricIds", savedMetrics.stream().map(UsageMetric::getId).toList());
        return result;
    }

    public List<UsageMetricResponse> getCustomerMetrics(Integer customerId, String metricName, 
                                                        LocalDate startDate, LocalDate endDate) {
        List<UsageMetric> metrics;
        if (metricName != null && startDate != null && endDate != null) {
            metrics = metricRepository.findByCustomerIdAndMetricNameAndMetricDateBetweenOrderByMetricDateAsc(
                    customerId, metricName, startDate, endDate);
        } else {
            metrics = metricRepository.findByCustomerIdOrderByMetricDateAsc(customerId);
        }
        return metrics.stream().map(UsageMetricResponse::fromEntity).toList();
    }

    public TrendResponse calculateTrend(Integer customerId, String metricName, Integer days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minus(days, ChronoUnit.DAYS);

        List<UsageMetric> metrics = metricRepository.findByCustomerIdAndMetricNameAndMetricDateBetweenOrderByMetricDateAsc(
                customerId, metricName, startDate, endDate);

        if (metrics.size() < 2) {
            TrendResponse response = new TrendResponse();
            response.setTrend("insufficient_data");
            response.setSlope(null);
            response.setValues(new ArrayList<>());
            return response;
        }

        List<Double> values = metrics.stream().map(UsageMetric::getMetricValue).toList();
        int n = values.size();
        double xMean = (n - 1) / 2.0;
        double yMean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);

        double numerator = 0;
        double denominator = 0;
        for (int i = 0; i < n; i++) {
            numerator += (i - xMean) * (values.get(i) - yMean);
            denominator += Math.pow(i - xMean, 2);
        }

        double slope = denominator == 0 ? 0 : numerator / denominator;
        String trend = slope > 0.1 ? "increasing" : (slope < -0.1 ? "decreasing" : "stable");

        TrendResponse response = new TrendResponse();
        response.setTrend(trend);
        response.setSlope(slope);
        response.setValues(values);
        response.setAverage(yMean);
        response.setLatest(values.isEmpty() ? null : values.get(values.size() - 1));
        return response;
    }
}