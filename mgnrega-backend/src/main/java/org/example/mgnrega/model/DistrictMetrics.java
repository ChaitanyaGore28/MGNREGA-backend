package org.example.mgnrega.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "district_metrics")
public class DistrictMetrics {
    @Id
    private String id; // e.g., districtCode:2024-Dec
    private String districtCode;
    private String districtName;
    private String month; // e.g., "2024-Dec" or "2024-12"
    private long peopleWorked;
    private long persondays;
    private double avgWage;
    private double paymentsPendingPercent;
    private long womenPersondays;
    private long totalIndividualsWorked;
    private double wagesTotal;
    private int worksCompleted;
    private LocalDateTime fetchedAt;

    public DistrictMetrics() {}

    // getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDistrictCode() { return districtCode; }
    public void setDistrictCode(String districtCode) { this.districtCode = districtCode; }
    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public long getPeopleWorked() { return peopleWorked; }
    public void setPeopleWorked(long peopleWorked) { this.peopleWorked = peopleWorked; }
    public long getPersondays() { return persondays; }
    public void setPersondays(long persondays) { this.persondays = persondays; }
    public double getAvgWage() { return avgWage; }
    public void setAvgWage(double avgWage) { this.avgWage = avgWage; }
    public double getPaymentsPendingPercent() { return paymentsPendingPercent; }
    public void setPaymentsPendingPercent(double paymentsPendingPercent) { this.paymentsPendingPercent = paymentsPendingPercent; }
    public long getWomenPersondays() { return womenPersondays; }
    public void setWomenPersondays(long womenPersondays) { this.womenPersondays = womenPersondays; }
    public long getTotalIndividualsWorked() { return totalIndividualsWorked; }
    public void setTotalIndividualsWorked(long totalIndividualsWorked) { this.totalIndividualsWorked = totalIndividualsWorked; }
    public double getWagesTotal() { return wagesTotal; }
    public void setWagesTotal(double wagesTotal) { this.wagesTotal = wagesTotal; }
    public int getWorksCompleted() { return worksCompleted; }
    public void setWorksCompleted(int worksCompleted) { this.worksCompleted = worksCompleted; }
    public LocalDateTime getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(LocalDateTime fetchedAt) { this.fetchedAt = fetchedAt; }
}
