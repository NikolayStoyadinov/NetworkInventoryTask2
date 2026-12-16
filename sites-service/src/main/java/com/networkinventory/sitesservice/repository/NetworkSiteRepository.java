package com.networkinventory.sitesservice.repository;

import com.networkinventory.sitesservice.entity.NetworkSite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NetworkSiteRepository
        extends JpaRepository<NetworkSite, Long> {

    boolean existsBySiteCode(String siteCode);

    boolean existsBySiteCodeAndIdNot(String siteCode, Long id);
}

