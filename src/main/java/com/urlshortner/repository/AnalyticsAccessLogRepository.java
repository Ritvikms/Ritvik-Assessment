package com.urlshortner.repository;

import com.urlshortner.model.AnalyticsAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnalyticsAccessLogRepository extends JpaRepository<AnalyticsAccessLog, Integer> {
}
