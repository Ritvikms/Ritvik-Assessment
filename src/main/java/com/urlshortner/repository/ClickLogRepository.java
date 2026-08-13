package com.urlshortner.repository;

import com.urlshortner.model.ClickLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClickLogRepository extends JpaRepository<ClickLog, Long> {
    List<ClickLog> findByShortCode(String shortCode);
}
