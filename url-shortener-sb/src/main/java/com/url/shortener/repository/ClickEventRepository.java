package com.url.shortener.repository;

import com.url.shortener.models.ClickEvent;
import com.url.shortener.models.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent , Long> {

    List<ClickEvent> findByUrlMappingAndClickedAtBetween(UrlMapping mapping,
                                                              LocalDateTime startDate ,
                                                              LocalDateTime endDate);

    List<ClickEvent> findByUrlMappingInAndClickedAtBetween(List<UrlMapping> mappings,
                                                           LocalDateTime startDate ,
                                                           LocalDateTime endDate);

}
