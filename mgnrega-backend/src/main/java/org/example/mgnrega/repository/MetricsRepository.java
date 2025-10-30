package org.example.mgnrega.repository;

import org.example.mgnrega.model.DistrictMetrics;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface MetricsRepository extends MongoRepository<DistrictMetrics, String> {

    /**
     * Existing derived query - returns metrics for a district ordered by month (descending).
     * Note: ordering by textual month may not be chronological; consider storing a sortable date key.
     */
    List<DistrictMetrics> findByDistrictCodeOrderByMonthDesc(String districtCode);

    /**
     * Existing exact-match finder (kept for backwards compatibility).
     * This requires exact month string match.
     */
    DistrictMetrics findFirstByDistrictCodeAndMonth(String districtCode, String month);

    /**
     * Existing exact-match finder (kept for compatibility).
     */
    List<DistrictMetrics> findByMonth(String month);

    /**
     * Case-insensitive / regex lookup for month.
     * Example: findByMonthRegex("July") will match "July", " july ", "July\n", "JULY", etc.
     */
    @Query("{ 'month': { $regex: ?0, $options: 'i' } }")
    List<DistrictMetrics> findByMonthRegex(String monthRegex);

    /**
     * Case-insensitive / regex lookup for specific district + month.
     * Returns the first matching document (as a single entity) — controller uses as a direct value.
     *
     * Note: This query uses the Java field names used in your domain object (districtCode, month).
     * If your stored Mongo field names are snake_case (e.g. district_code), change 'districtCode' to 'district_code'.
     */
    @Query("{ 'districtCode': ?0, 'month': { $regex: ?1, $options: 'i' } }")
    DistrictMetrics findFirstByDistrictCodeAndMonthRegex(String districtCode, String monthRegex);
}
