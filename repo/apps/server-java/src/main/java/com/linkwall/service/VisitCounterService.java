package com.linkwall.service;

import com.linkwall.entity.GlobalStat;
import com.linkwall.entity.Site;
import com.linkwall.repository.GlobalStatRepository;
import com.linkwall.repository.SiteRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

@Service
public class VisitCounterService {

    private final SiteRepository siteRepository;
    private final GlobalStatRepository globalStatRepository;
    
    // 使用 ConcurrentHashMap 和 LongAdder 来聚合访问计数
    private final ConcurrentHashMap<String, LongAdder> siteVisitBuffer = new ConcurrentHashMap<>();
    private final LongAdder portalVisitBuffer = new LongAdder();
    
    @Value("${VISIT_FLUSH_INTERVAL_MS:5000}")
    private long flushIntervalMs;

    public VisitCounterService(SiteRepository siteRepository, GlobalStatRepository globalStatRepository) {
        this.siteRepository = siteRepository;
        this.globalStatRepository = globalStatRepository;
    }

    /**
     * 增加站点访问计数
     */
    public void incrementSiteVisit(String siteId) {
        siteVisitBuffer.computeIfAbsent(siteId, k -> new LongAdder()).increment();
    }

    /**
     * 增加整站访问计数
     */
    public void incrementPortalVisit() {
        portalVisitBuffer.increment();
    }

    /**
     * 定时将缓冲区的访问计数合并到数据库
     */
    @Scheduled(fixedRateString = "${VISIT_FLUSH_INTERVAL_MS:5000}")
    public void flushVisits() {
        // 更新站点访问计数
        siteVisitBuffer.forEach((siteId, adder) -> {
            long count = adder.sumThenReset();
            if (count > 0) {
                siteRepository.findById(siteId).ifPresent(site -> {
                    site.setTotalVisits(site.getTotalVisits() + count);
                    siteRepository.save(site);
                });
            }
        });

        // 更新整站访问计数
        long portalCount = portalVisitBuffer.sumThenReset();
        if (portalCount > 0) {
            globalStatRepository.findById(1).ifPresent(stat -> {
                stat.setPortalViews(stat.getPortalViews() + portalCount);
                globalStatRepository.save(stat);
            });
        }
    }

    /**
     * 应用关闭时确保缓冲区数据落库
     */
    @PreDestroy
    public void flushOnShutdown() {
        flushVisits();
    }
}