package com.networkinventory.equipmentservice.repository;

import com.networkinventory.equipmentservice.entity.Shelf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ShelfRepository
        extends JpaRepository<Shelf, Long>,
        JpaSpecificationExecutor<Shelf> {

    List<Shelf> findByRouterId(Long routerId);

    boolean existsByRouterId(Long routerId);

    boolean existsByShelfNumber(Integer shelfNumber);

    boolean existsByShelfNumberAndIdNot(
            Integer shelfNumber, Long id
    );
}