package com.networkinventory.equipmentservice.repository;

import com.networkinventory.equipmentservice.entity.Router;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface RouterRepository
        extends JpaRepository<Router, Long>,
        JpaSpecificationExecutor<Router> {

    List<Router> findBySiteId(Long siteId);

    boolean existsBySiteId(Long siteId);

    boolean existsByHostname(String hostname);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsByHostnameAndIdNot(String hostname, Long id);

    boolean existsBySerialNumberAndIdNot(String serialNumber, Long id);
}