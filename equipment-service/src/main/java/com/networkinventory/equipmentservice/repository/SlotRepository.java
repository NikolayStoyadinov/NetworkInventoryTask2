package com.networkinventory.equipmentservice.repository;

import com.networkinventory.equipmentservice.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface SlotRepository
        extends JpaRepository<Slot, Long>,
        JpaSpecificationExecutor<Slot> {

    List<Slot> findByShelfId(Long shelfId);

    boolean existsByShelfId(Long shelfId);

    boolean existsByShelfIdAndSlotNumber(
            Long shelfId, Integer slotNumber
    );

    boolean existsByShelfIdAndSlotNumberAndIdNot(
            Long shelfId, Integer slotNumber, Long id
    );

    long countByShelfId(Long shelfId);
}