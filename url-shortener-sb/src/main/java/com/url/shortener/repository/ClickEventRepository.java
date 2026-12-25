package com.url.shortener.repository;

import com.url.shortener.models.ClickEvent;
import com.url.shortener.models.UrlMapping;
import com.url.shortener.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    interface DailyCount {
        LocalDate getClickDate();
        Long getTotal();
    }

    @Query("""
        select cast(e.clickedAt as LocalDate) as clickDate, count(e) as total
        from ClickEvent e where e.urlMapping.user = :user
        and (:link is null or e.urlMapping = :link)
        and e.clickedAt between :start and :end
        group by cast(e.clickedAt as LocalDate)
        order by clickDate
        """)
    List<DailyCount> dailyClicks(User user, UrlMapping link, LocalDateTime start, LocalDateTime end);
}
