package com.linkwall.service;

import com.linkwall.entity.GlobalStat;
import com.linkwall.entity.Site;
import com.linkwall.repository.GlobalStatRepository;
import com.linkwall.repository.SiteRepository;
import com.linkwall.controller.SiteController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SiteService {

    private final SiteRepository siteRepository;
    private final GlobalStatRepository globalStatRepository;

    public SiteService(SiteRepository siteRepository, GlobalStatRepository globalStatRepository) {
        this.siteRepository = siteRepository;
        this.globalStatRepository = globalStatRepository;
    }

    public Page<Site> getSites(int offset, int limit, String keyword) {
        Pageable pageable = PageRequest.of(offset / limit, limit, 
                Sort.by(Sort.Direction.ASC, "orderIndex").and(
                Sort.by(Sort.Direction.DESC, "createdAt")));
        
        if (keyword != null && !keyword.isEmpty()) {
            return siteRepository.findByKeyword(keyword, pageable);
        } else {
            return siteRepository.findAllByOrderByOrderIndexAscCreatedAtDesc(pageable);
        }
    }

    public Site getSiteById(String id) {
        Optional<Site> site = siteRepository.findById(id);
        return site.orElse(null);
    }

    public Site saveSite(Site site) {
        return siteRepository.save(site);
    }

    public void deleteSite(String id) {
        siteRepository.deleteById(id);
    }

    public void updateSiteOrders(List<SiteController.SiteOrderRequest> requests) {
        requests.forEach(request -> {
            siteRepository.findById(request.getId()).ifPresent(site -> {
                site.setOrderIndex(request.getOrderIndex());
                siteRepository.save(site);
            });
        });
    }

    public List<Site> getAllSites() {
        return siteRepository.findAll();
    }

    public Long getPortalViews() {
        return globalStatRepository.findById(1)
                .map(GlobalStat::getPortalViews)
                .orElse(0L);
    }
}