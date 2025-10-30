package org.example.mgnrega.controller;

import org.example.mgnrega.model.DistrictMetrics;
import org.example.mgnrega.repository.MetricsRepository;
import org.example.mgnrega.repository.DistrictRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class PublicController {

    private final DistrictRepository districtRepo;
    private final MetricsRepository metricsRepo;

    public PublicController(DistrictRepository districtRepo, MetricsRepository metricsRepo) {
        this.districtRepo = districtRepo;
        this.metricsRepo = metricsRepo;
    }

    // ---------------------- DISTRICT LIST ----------------------
    @GetMapping("/districts")
    public List<Map<String, Object>> listDistricts() {
        return districtRepo.findAll().stream()
                .map(d -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("code", d.getCode());
                    m.put("name", d.getName());
                    return m;
                })
                .collect(Collectors.toList());
    }

    // ---------------------- DISTRICT DETAILS ----------------------
    @GetMapping("/district/{code}")
    public Map<String, Object> getDistrict(@PathVariable String code,
                                           @RequestParam(required = false) String month) {
        List<DistrictMetrics> list = metricsRepo.findByDistrictCodeOrderByMonthDesc(code);
        if (list == null || list.isEmpty()) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "no-data");
            return err;
        }

        // Normalize month
        String normalizedMonth = (month != null) ? month.trim().replaceAll("\\s+", "") : null;

        DistrictMetrics current = null;
        if (normalizedMonth != null && !normalizedMonth.isEmpty()) {
            current = metricsRepo.findFirstByDistrictCodeAndMonthRegex(code, normalizedMonth);
        }
        if (current == null) {
            current = list.get(0);
        }

        // Trend (up to 6 months)
        List<Map<String, Object>> trend = list.stream()
                .limit(6)
                .map(m -> {
                    Map<String, Object> point = new HashMap<>();
                    point.put("month", m.getMonth());
                    point.put("value", m.getPersondays());
                    return point;
                })
                .collect(Collectors.toList());

        // Comparison logic
        List<DistrictMetrics> sameMonth = metricsRepo.findByMonthRegex(current.getMonth().trim());
        double avgPersondays = sameMonth.stream()
                .mapToLong(DistrictMetrics::getPersondays)
                .average()
                .orElse(0);

        String peopleDeltaText = "";
        String peopleStatus = "neutral";
        if (avgPersondays > 0) {
            double pct = ((double) current.getPersondays() - avgPersondays) / avgPersondays * 100.0;
            peopleDeltaText = String.format("%.1f%% vs state avg", pct);
            peopleStatus = pct >= 5 ? "good" : (pct <= -5 ? "bad" : "mixed");
        }

        Map<String, Object> comparisons = new HashMap<>();
        comparisons.put("persondays_delta_text", peopleDeltaText);
        comparisons.put("persondays_status", peopleStatus);

        String summary = String.format("In %s, %s provided work to %d families.",
                current.getMonth(), current.getDistrictName(), current.getPeopleWorked());

        Map<String, Object> metricsMap = new HashMap<>();
        metricsMap.put("people_worked", current.getPeopleWorked());
        metricsMap.put("persondays", current.getPersondays());
        metricsMap.put("avg_wage", current.getAvgWage());
        metricsMap.put("payments_pending_percent", current.getPaymentsPendingPercent());

        Map<String, Object> resp = new HashMap<>();
        resp.put("metrics", metricsMap);
        resp.put("comparisons", comparisons);
        resp.put("summary", summary);
        resp.put("trend", trend);
        resp.put("lastUpdated", current.getFetchedAt());

        return resp;
    }

    // ---------------------- STATE AGGREGATE ----------------------
    @GetMapping("/state/aggregate/{month}")
    public Map<String, Object> stateAggregate(@PathVariable String month) {
        String normalizedMonth = month.trim().replaceAll("\\s+", "");
        List<DistrictMetrics> list = metricsRepo.findByMonthRegex(normalizedMonth);

        if (list == null || list.isEmpty()) {
            Map<String, Object> res = new HashMap<>();
            res.put("month", normalizedMonth);
            res.put("avg_people_worked", 0.0);
            res.put("avg_wage", 0.0);
            res.put("message", "No data found for month " + normalizedMonth);
            return res;
        }

        double avgPeople = list.stream()
                .mapToLong(dm -> Optional.ofNullable(dm.getPeopleWorked()).orElse(0L))
                .average()
                .orElse(0.0);

        double avgWage = list.stream()
                .mapToDouble(dm -> Optional.ofNullable(dm.getAvgWage()).orElse(0.0))
                .average()
                .orElse(0.0);

        Map<String, Object> out = new HashMap<>();
        out.put("month", normalizedMonth);
        out.put("avg_people_worked", avgPeople);
        out.put("avg_wage", avgWage);
        return out;
    }
}
