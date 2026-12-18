package com.networkinventory.sitesservice.repository;

import com.networkinventory.sitesservice.entity.NetworkSite;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NetworkSiteRepository
        extends JpaRepository<NetworkSite, Long> {

    boolean existsBySiteCode(String siteCode);

    boolean existsBySiteCodeAndIdNot(
            String siteCode, Long id
    );

    Page<NetworkSite> findByStatusIgnoreCase(
            String status, Pageable pageable
    );

    Page<NetworkSite> findByCityIgnoreCase(
            String city, Pageable pageable
    );

    Page<NetworkSite> findByStatusIgnoreCaseAndCityIgnoreCase(
            String status,
            String city,
            Pageable pageable
    );
}