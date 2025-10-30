package org.example.mgnrega.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.mgnrega.model.DistrictMetrics;
import org.example.mgnrega.repository.MetricsRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataFetchService {

    private final WebClient webClient;
    private final MetricsRepository metricsRepo;
    private final CacheService cacheService;
    private final ObjectMapper mapper = new ObjectMapper();

    private static final int PAGE_LIMIT = 100;

    @Value("${app.api.key}")
    private String apiKey;

    @Value("${app.api.resource-id:ee03643a-ee4c-48c2-ac30-9f2ff26ab722}")
    private String resourceId;

    public DataFetchService(MetricsRepository metricsRepo, CacheService cacheService) {
        this.metricsRepo = metricsRepo;
        this.cacheService = cacheService;
        this.webClient = WebClient.builder()
                .baseUrl("https://api.data.gov.in")
                .build();
    }

    public void fetchAndStoreStateMonth(String stateName, String finYear, String month) {
        int offset = 0;
        List<DistrictMetrics> savedAll = new ArrayList<>();

        try {
            while (true) {
                String uri = String.format("/resource/%s?api-key=%s&format=json&limit=%d&offset=%d&filters[state_name]=%s&filters[fin_year]=%s&filters[month]=%s",
                        resourceId,
                        apiKey,
                        PAGE_LIMIT,
                        offset,
                        encodeParam(stateName),
                        encodeParam(finYear),
                        encodeParam(month)
                );

                String response = webClient.get()
                        .uri(uri)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                if (response == null || response.isEmpty()) break;
                JsonNode root = mapper.readTree(response);
                JsonNode records = root.path("records");
                if (records == null || !records.isArray() || records.isEmpty()) break;

                int added = 0;
                for (JsonNode rec : records) {
                    DistrictMetrics m = parseRecord(rec, finYear, month);
                    if (m != null) {
                        metricsRepo.save(m);
                        savedAll.add(m);
                        added++;
                    }
                }
                if (added < PAGE_LIMIT) break;
                offset += PAGE_LIMIT;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        if (!savedAll.isEmpty()) {
            String monthKey = finYear + "-" + month;
            cacheService.cacheStateMonth(monthKey, savedAll);
        }
    }

    public DistrictMetrics fetchAndStoreDistrict(String districtCode, String finYear, String month) {
        try {
            String uri = String.format("/resource/%s?api-key=%s&format=json&limit=1&filters[district_code]=%s&filters[fin_year]=%s&filters[month]=%s",
                    resourceId,
                    apiKey,
                    encodeParam(districtCode),
                    encodeParam(finYear),
                    encodeParam(month)
            );

            String response = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null || response.isEmpty()) return null;
            JsonNode root = mapper.readTree(response);
            JsonNode records = root.path("records");
            if (records == null || !records.isArray() || records.isEmpty()) return null;

            JsonNode rec = records.get(0);
            DistrictMetrics m = parseRecord(rec, finYear, month);
            if (m != null) {
                metricsRepo.save(m);
                cacheService.cacheDistrictLatest(m.getDistrictCode(), m);
                return m;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    private DistrictMetrics parseRecord(JsonNode rec, String finYear, String month) {
        try {
            String districtCode = safeText(rec, "district_code");
            if (districtCode == null || districtCode.isEmpty()) return null;

            String districtName = safeText(rec, "district_name");
            String id = districtCode + ":" + finYear + "-" + month;
            DistrictMetrics m = new DistrictMetrics();
            m.setId(id);
            m.setDistrictCode(districtCode);
            m.setDistrictName(districtName);
            m.setMonth(finYear + "-" + month);
            m.setFetchedAt(LocalDateTime.now());

            m.setPeopleWorked(safeLong(rec, "Total_Households_Worked"));
            m.setPersondays(safeLong(rec, "Persondays_of_Central_Liability_so_far"));
            m.setAvgWage(safeDouble(rec, "Average_Wage_rate_per_day_per_person"));

            double pctWithin15 = safeDouble(rec, "percentage_payments_gererated_within_15_days");
            if (!Double.isNaN(pctWithin15)) {
                double pending = 100.0 - pctWithin15;
                if (pending < 0) pending = 0;
                if (pending > 100) pending = 100;
                m.setPaymentsPendingPercent(pending);
            } else {
                m.setPaymentsPendingPercent(Double.NaN);
            }

            m.setWomenPersondays(safeLong(rec, "Women_Persondays"));
            m.setTotalIndividualsWorked(safeLong(rec, "Total_Individuals_Worked"));
            m.setWagesTotal(safeDouble(rec, "Wages"));
            m.setWorksCompleted((int) safeLong(rec, "Number_of_Completed_Works"));

            return m;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private String safeText(JsonNode node, String key) {
        JsonNode v = node.get(key);
        if (v == null || v.isNull()) return null;
        return v.asText();
    }

    private long safeLong(JsonNode node, String key) {
        try {
            JsonNode v = node.get(key);
            if (v == null || v.isNull()) return 0L;
            String s = v.asText().trim();
            if (s.isEmpty()) return 0L;
            double d = Double.parseDouble(s);
            return (long) Math.round(d);
        } catch (Exception ex) {
            return 0L;
        }
    }

    private double safeDouble(JsonNode node, String key) {
        try {
            JsonNode v = node.get(key);
            if (v == null || v.isNull()) return Double.NaN;
            String s = v.asText().trim();
            if (s.isEmpty()) return Double.NaN;
            return Double.parseDouble(s);
        } catch (Exception ex) {
            return Double.NaN;
        }
    }

    private String encodeParam(String s) {
        try {
            return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8.toString());
        } catch (Exception ex) {
            return s;
        }
    }
}
