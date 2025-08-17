package com.linkwall.repository;

import com.linkwall.entity.GlobalStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GlobalStatRepository extends JpaRepository<GlobalStat, Integer> {
}