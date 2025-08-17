package com.linkwall.controller;

import com.linkwall.entity.Site;
import com.linkwall.service.VisitCounterService;
import com.linkwall.service.SiteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class SiteController {

    private final SiteService siteService;
    private final VisitCounterService visitCounterService;

    public SiteController(SiteService siteService, VisitCounterService visitCounterService) {
        this.siteService = siteService;
        this.visitCounterService = visitCounterService;
    }

    @GetMapping("/sites")
    public ResponseEntity<Page<Site>> getSites(
            @RequestParam(defaultValue = "0") @Min(0) int offset,
            @RequestParam(defaultValue = "30") @Min(1) @Max(100) int limit,
            @RequestParam(required = false) String q) {
        
        Page<Site> sites = siteService.getSites(offset, limit, q);
        return ResponseEntity.ok(sites);
    }

    @PostMapping("/sites/{id}/visit")
    public ResponseEntity<Map<String, Object>> visitSite(@PathVariable String id) {
        visitCounterService.incrementSiteVisit(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/portal/visit")
    public ResponseEntity<Map<String, Object>> visitPortal() {
        visitCounterService.incrementPortalVisit();
        return ResponseEntity.ok(Map.of("success", true));
    }

    // Admin 端接口
    @PostMapping("/admin/sites")
    public ResponseEntity<Site> createSite(@Valid @RequestBody CreateSiteRequest request) {
        Site site = new Site();
        site.setTitle(request.getTitle());
        site.setUrl(request.getUrl());
        site.setDescription(request.getDescription());
        site.setImageUrl(request.getImageUrl());
        site.setOrderIndex(request.getOrderIndex());
        
        Site savedSite = siteService.saveSite(site);
        return ResponseEntity.ok(savedSite);
    }

    @PutMapping("/admin/sites/{id}")
    public ResponseEntity<Site> updateSite(@PathVariable String id, @Valid @RequestBody UpdateSiteRequest request) {
        Site site = siteService.getSiteById(id);
        if (site == null) {
            return ResponseEntity.notFound().build();
        }
        
        site.setTitle(request.getTitle());
        site.setUrl(request.getUrl());
        site.setDescription(request.getDescription());
        site.setImageUrl(request.getImageUrl());
        site.setOrderIndex(request.getOrderIndex());
        
        Site savedSite = siteService.saveSite(site);
        return ResponseEntity.ok(savedSite);
    }

    @DeleteMapping("/admin/sites/{id}")
    public ResponseEntity<Map<String, Object>> deleteSite(@PathVariable String id) {
        siteService.deleteSite(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PatchMapping("/admin/sites/reorder")
    public ResponseEntity<Map<String, Object>> reorderSites(@RequestBody List<SiteOrderRequest> request) {
        siteService.updateSiteOrders(request);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Long> siteVisits = siteService.getAllSites().stream()
                .collect(Collectors.toMap(Site::getId, Site::getTotalVisits));
        
        return ResponseEntity.ok(Map.of(
                "portalViews", siteService.getPortalViews(),
                "siteCounts", siteVisits
        ));
    }

    // 创建站点请求 DTO
    public static class CreateSiteRequest {
        @NotBlank(message = "标题不能为空")
        private String title;
        
        @NotBlank(message = "URL不能为空")
        private String url;
        
        private String description;
        private String imageUrl;
        private Integer orderIndex = 0;

        // Getters and Setters
        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public Integer getOrderIndex() {
            return orderIndex;
        }

        public void setOrderIndex(Integer orderIndex) {
            this.orderIndex = orderIndex;
        }
    }

    // 更新站点请求 DTO
    public static class UpdateSiteRequest {
        @NotBlank(message = "标题不能为空")
        private String title;
        
        @NotBlank(message = "URL不能为空")
        private String url;
        
        private String description;
        private String imageUrl;
        private Integer orderIndex = 0;

        // Getters and Setters
        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public Integer getOrderIndex() {
            return orderIndex;
        }

        public void setOrderIndex(Integer orderIndex) {
            this.orderIndex = orderIndex;
        }
    }

    // 站点排序请求 DTO
    public static class SiteOrderRequest {
        @NotNull(message = "站点ID不能为空")
        private String id;
        
        @NotNull(message = "排序索引不能为空")
        private Integer orderIndex;

        // Getters and Setters
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Integer getOrderIndex() {
            return orderIndex;
        }

        public void setOrderIndex(Integer orderIndex) {
            this.orderIndex = orderIndex;
        }
    }
}