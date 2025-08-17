package com.linkwall.service;

import com.linkwall.entity.GlobalStat;
import com.linkwall.entity.Site;
import com.linkwall.repository.GlobalStatRepository;
import com.linkwall.repository.SiteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
class VisitCounterServiceTest {

    @Autowired
    private VisitCounterService visitCounterService;

    @MockBean
    private SiteRepository siteRepository;

    @MockBean
    private GlobalStatRepository globalStatRepository;

    @Test
    void incrementSiteVisit() {
        // 执行测试
        visitCounterService.incrementSiteVisit("test-site-id");

        // 验证没有立即调用数据库
        verify(siteRepository, never()).findById(anyString());
        verify(siteRepository, never()).save(any(Site.class));
    }

    @Test
    void incrementPortalVisit() {
        // 执行测试
        visitCounterService.incrementPortalVisit();

        // 验证没有立即调用数据库
        verify(globalStatRepository, never()).findById(any(Integer.class));
        verify(globalStatRepository, never()).save(any(GlobalStat.class));
    }

    @Test
    void flushVisits() {
        // 准备测试数据
        Site site = new Site("Test Site", "https://test.com");
        site.setTotalVisits(10L);
        
        GlobalStat globalStat = new GlobalStat(1, 100L);

        when(siteRepository.findById("test-site-id"))
                .thenReturn(Optional.of(site));
        when(globalStatRepository.findById(1))
                .thenReturn(Optional.of(globalStat));

        // 先增加一些访问计数
        visitCounterService.incrementSiteVisit("test-site-id");
        visitCounterService.incrementPortalVisit();

        // 执行刷新
        visitCounterService.flushVisits();

        // 验证调用了数据库更新
        verify(siteRepository, times(1)).findById("test-site-id");
        verify(siteRepository, times(1)).save(any(Site.class));
        verify(globalStatRepository, times(1)).findById(1);
        verify(globalStatRepository, times(1)).save(any(GlobalStat.class));
    }
}