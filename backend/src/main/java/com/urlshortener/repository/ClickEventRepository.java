package com.urlshortener.repository;

import com.urlshortener.entity.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    boolean existsByEventUuid(UUID eventUuid);

    long countByShortCode(String shortCode);

    @Query("""
        SELECT ce.country, COUNT(ce) as total
        FROM ClickEvent ce
        WHERE ce.shortCode = :code
        GROUP BY ce.country
        ORDER BY total DESC
        LIMIT 10
        """)
    java.util.List<Object[]> countByCountry(@Param("code") String shortCode);

    @Query("""
        SELECT DATE_TRUNC('day', ce.clickedAt), COUNT(ce)
        FROM ClickEvent ce
        WHERE ce.shortCode = :code
        GROUP BY 1
        ORDER BY 1
        """)
    java.util.List<Object[]> clicksPerDay(@Param("code") String shortCode);
}
