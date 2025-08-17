package com.linkwall.repository;

import com.linkwall.entity.Site;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<Site, String> {
    Optional<Site> findByUrl(String url);
    
    @Query("SELECT s FROM Site s WHERE " +
           "LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Site> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    Page<Site> findAllByOrderByOrderIndexAscCreatedAtDesc(Pageable pageable);
}