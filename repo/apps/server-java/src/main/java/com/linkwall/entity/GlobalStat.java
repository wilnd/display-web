package com.linkwall.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "global_stat")
public class GlobalStat {
    @Id
    @Column(name = "id")
    private Integer id = 1;

    @Column(name = "portal_views", nullable = false)
    private Long portalViews = 0L;

    // Constructors
    public GlobalStat() {}

    public GlobalStat(Integer id, Long portalViews) {
        this.id = id;
        this.portalViews = portalViews;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getPortalViews() {
        return portalViews;
    }

    public void setPortalViews(Long portalViews) {
        this.portalViews = portalViews;
    }
}