package com.linkwall.service;

import com.linkwall.entity.Site;
import com.linkwall.repository.SiteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class SiteServiceTest {

    @Autowired
    private SiteService siteService;

    @MockBean
    private SiteRepository siteRepository;

    @Test
    void getSites() {
        // 准备测试数据
        Site site1 = new Site("Test Site 1", "https://test1.com");
        Site site2 = new Site("Test Site 2", "https://test2.com");
        List<Site> sites = List.of(site1, site2);
        Page<Site> sitePage = new PageImpl<>(sites, PageRequest.of(0, 30), sites.size());

        // 配置 mock 行为
        when(siteRepository.findAllByOrderByOrderIndexAscCreatedAtDesc(any(PageRequest.class)))
                .thenReturn(sitePage);

        // 执行测试
        Page<Site> result = siteService.getSites(0, 30, null);

        // 验证结果
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Site 1");
        assertThat(result.getContent().get(1).getTitle()).isEqualTo("Test Site 2");

        // 验证方法调用
        verify(siteRepository, times(1))
                .findAllByOrderByOrderIndexAscCreatedAtDesc(any(PageRequest.class));
    }

    @Test
    void saveSite() {
        // 准备测试数据
        Site site = new Site("Test Site", "https://test.com");
        when(siteRepository.save(any(Site.class))).thenReturn(site);

        // 执行测试
        Site result = siteService.saveSite(site);

        // 验证结果
        assertThat(result.getTitle()).isEqualTo("Test Site");
        assertThat(result.getUrl()).isEqualTo("https://test.com");

        // 验证方法调用
        verify(siteRepository, times(1)).save(site);
    }

    @Test
    void getSiteById() {
        // 准备测试数据
        Site site = new Site("Test Site", "https://test.com");
        when(siteRepository.findById("test-id")).thenReturn(Optional.of(site));

        // 执行测试
        Site result = siteService.getSiteById("test-id");

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Site");

        // 验证方法调用
        verify(siteRepository, times(1)).findById("test-id");
    }
}