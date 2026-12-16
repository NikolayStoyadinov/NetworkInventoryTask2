package com.networkinventory.equipmentservice.repository;

import com.networkinventory.equipmentservice.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findBySlotId(Long slotId);

    List<Card> findBySlotIsNull();

    boolean existsBySlotId(Long slotId);

    boolean existsBySlotIdAndIdNot(Long slotId, Long id);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndIdNot(
            String serialNumber, Long id
    );
}