package com.networkinventory.equipmentservice.service;

import com.networkinventory.equipmentservice.dto.request.SlotRequest;
import com.networkinventory.equipmentservice.dto.response.SlotResponse;
import com.networkinventory.equipmentservice.dto.response.SlotTreeResponse;
import com.networkinventory.equipmentservice.entity.Shelf;
import com.networkinventory.equipmentservice.entity.Slot;
import com.networkinventory.equipmentservice.exception.ConflictException;
import com.networkinventory.equipmentservice.exception.ResourceNotFoundException;
import com.networkinventory.equipmentservice.mapper.EquipmentMapper;
import com.networkinventory.equipmentservice.repository.CardRepository;
import com.networkinventory.equipmentservice.repository.ShelfRepository;
import com.networkinventory.equipmentservice.repository.SlotRepository;
import com.networkinventory.equipmentservice.util.PatchUtils;
import com.networkinventory.equipmentservice.util.RequestValidator;

import java.util.Map;
import java.util.Set;
import com.networkinventory.equipmentservice.specification.EquipmentSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SlotService {

    private final SlotRepository slotRepository;
    private final ShelfRepository shelfRepository;
    private final CardRepository cardRepository;
    private final EquipmentMapper mapper;
    private final RequestValidator requestValidator;

    public SlotService(
            SlotRepository slotRepository,
            ShelfRepository shelfRepository,
            CardRepository cardRepository,
            EquipmentMapper mapper,
            RequestValidator requestValidator
    ) {
        this.slotRepository = slotRepository;
        this.shelfRepository = shelfRepository;
        this.cardRepository = cardRepository;
        this.mapper = mapper;
        this.requestValidator = requestValidator;
    }

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "shelfId",
            "slotNumber",
            "slotType",
            "status"
    );

    @Transactional
    public SlotResponse patchSlot(
            Long id,
            Map<String, Object> patch
    ) {

        Slot slot = findSlot(id);

        PatchUtils.validateFields(patch, PATCHABLE_FIELDS);

        SlotRequest request = new SlotRequest();

        request.setShelfId(
                PatchUtils.getLong(
                        patch, "shelfId", slot.getShelf().getId()
                )
        );

        request.setSlotNumber(
                PatchUtils.getInteger(
                        patch, "slotNumber", slot.getSlotNumber()
                )
        );

        request.setSlotType(
                PatchUtils.getString(
                        patch, "slotType", slot.getSlotType()
                )
        );

        request.setStatus(
                PatchUtils.getString(
                        patch, "status", slot.getStatus()
                )
        );

        requestValidator.validate(request);

        return updateSlot(id, request);
    }

    @Transactional(readOnly = true)
    public Page<SlotResponse> getAllSlots(
            String status,
            Long shelfId,
            Pageable pageable
    ) {

        Specification<Slot> specification =
                EquipmentSpecifications
                        .<Slot>textEquals("status", status)
                        .and(
                                EquipmentSpecifications
                                        .<Slot>parentIdEquals(
                                                "shelf", shelfId
                                        )
                        );

        return slotRepository
                .findAll(specification, pageable)
                .map(mapper::toSlotResponse);
    }

    public SlotResponse getSlotById(Long id) {

        return mapper.toSlotResponse(findSlot(id));
    }

    public List<SlotResponse> getSlotsByShelfId(Long shelfId) {

        findShelf(shelfId);

        return slotRepository.findByShelfId(shelfId)
                .stream()
                .map(mapper::toSlotResponse)
                .toList();
    }

    public SlotTreeResponse getSlotTree(Long id) {

        return mapper.toSlotTreeResponse(findSlot(id));
    }

    @Transactional
    public SlotResponse createSlot(SlotRequest request) {

        Shelf shelf = findShelf(request.getShelfId());

        if (slotRepository.existsByShelfIdAndSlotNumber(
                shelf.getId(), request.getSlotNumber()
        )) {
            throw new ConflictException(
                    "Slot number already exists in this shelf"
            );
        }

        validateShelfCapacity(shelf);

        Slot slot = new Slot();

        applyRequest(slot, request, shelf);

        Slot savedSlot = slotRepository.saveAndFlush(slot);

        return mapper.toSlotResponse(savedSlot);
    }

    @Transactional
    public SlotResponse updateSlot(
            Long id,
            SlotRequest request
    ) {
        Slot slot = findSlot(id);

        Shelf shelf = findShelf(request.getShelfId());

        if (slotRepository.existsByShelfIdAndSlotNumberAndIdNot(
                shelf.getId(),
                request.getSlotNumber(),
                id
        )) {
            throw new ConflictException(
                    "Slot number already exists in this shelf"
            );
        }

        // Check capacity only when moving to another shelf

        if (!slot.getShelf().getId().equals(shelf.getId())) {

            validateShelfCapacity(shelf);
        }

        applyRequest(slot, request, shelf);

        Slot updatedSlot = slotRepository.saveAndFlush(slot);

        return mapper.toSlotResponse(updatedSlot);
    }

    @Transactional
    public void deleteSlot(Long id) {

        Slot slot = findSlot(id);

        if (cardRepository.existsBySlotId(id)) {
            throw new ConflictException(
                    "Cannot delete slot because it contains a card"
            );
        }

        slotRepository.delete(slot);
    }

    private void validateShelfCapacity(Shelf shelf) {

        long existingSlots =
                slotRepository.countByShelfId(shelf.getId());

        if (existingSlots >= shelf.getTotalSlots()) {
            throw new ConflictException(
                    "Shelf has reached its maximum slot capacity"
            );
        }
    }

    private Slot findSlot(Long id) {

        return slotRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Slot not found: " + id
                        )
                );
    }

    private Shelf findShelf(Long id) {

        return shelfRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shelf not found: " + id
                        )
                );
    }

    // HELPER: MAP REQUEST TO ENTITY

    private void applyRequest(
            Slot slot,
            SlotRequest request,
            Shelf shelf
    ) {
        slot.setShelf(shelf);
        slot.setSlotNumber(request.getSlotNumber());
        slot.setSlotType(request.getSlotType());
        slot.setStatus(request.getStatus());
    }
}