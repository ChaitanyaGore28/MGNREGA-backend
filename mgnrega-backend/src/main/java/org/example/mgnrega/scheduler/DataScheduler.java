package org.example.mgnrega.scheduler;

import org.example.mgnrega.service.DataFetchService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DataScheduler {
    private final DataFetchService fetchService;

    public DataScheduler(DataFetchService fetchService) {
        this.fetchService = fetchService;
    }

    // Run daily at 03:30 AM server time
    @Scheduled(cron = "0 30 3 * * *")
    public void dailyUpdate() {
        // Decide finYear and month intelligently; here we pick current financial year & month mapping
        String finYear = getCurrentFinancialYear();
        String month = getCurrentMonthShort(); // e.g., "Dec"
        fetchService.fetchAndStoreStateMonth("MAHARASHTRA", finYear, month);
    }

    private String getCurrentFinancialYear() {
        java.time.LocalDate now = java.time.LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();
        if (month >= 4) {
            return String.format("%d-%d", year, year+1);
        } else {
            return String.format("%d-%d", year-1, year);
        }
    }

    private String getCurrentMonthShort() {
        return java.time.LocalDate.now().getMonth().name().substring(0,3); // "JAN","FEB"... uppercase
        // Optional: format to Title case if API expects "Dec" — adjust as needed
    }
}
