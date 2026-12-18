package com.networkinventory.equipmentservice.service;

import com.networkinventory.equipmentservice.dto.request.ShelfRequest;
import com.networkinventory.equipmentservice.dto.response.ShelfResponse;
import com.networkinventory.equipmentservice.dto.response.ShelfTreeResponse;
import com.networkinventory.equipmentservice.entity.Router;
import com.networkinventory.equipmentservice.entity.Shelf;
import com.networkinventory.equipmentservice.exception.ConflictException;
import com.networkinventory.equipmentservice.exception.ResourceNotFoundException;
import com.networkinventory.equipmentservice.mapper.EquipmentMapper;
import com.networkinventory.equipmentservice.repository.RouterRepository;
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
public class ShelfService {

    private final ShelfRepository shelfRepository;
    private final RouterRepository routerRepository;
    private final SlotRepository slotRepository;
    private final EquipmentMapper mapper;
    private final RequestValidator requestValidator;

    public ShelfService(
            ShelfRepository shelfRepository,
            RouterRepository routerRepository,
            SlotRepository slotRepository,
            EquipmentMapper mapper,
            RequestValidator requestValidator
    ) {
        this.shelfRepository = shelfRepository;
        this.routerRepository = routerRepository;
        this.slotRepository = slotRepository;
        this.mapper = mapper;
        this.requestValidator = requestValidator;
    }

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "routerId",
            "shelfNumber",
            "shelfType",
            "serialNumber",
            "totalSlots",
            "status"
    );

    @Transactional
    public ShelfResponse patchShelf(
            Long id,
            Map<String, Object> patch
    ) {

        Shelf shelf = findShelf(id);

        PatchUtils.validateFields(patch, PATCHABLE_FIELDS);

        ShelfRequest request = new ShelfRequest();

        request.setRouterId(
                PatchUtils.getLong(
                        patch, "routerId", shelf.getRouter().getId()
                )
        );

        request.setShelfNumber(
                PatchUtils.getInteger(
                        patch, "shelfNumber", shelf.getShelfNumber()
                )
        );

        request.setShelfType(
                PatchUtils.getString(
                        patch, "shelfType", shelf.getShelfType()
                )
        );

        request.setSerialNumber(
                PatchUtils.getString(
                        patch, "serialNumber", shelf.getSerialNumber()
                )
        );

        request.setTotalSlots(
                PatchUtils.getInteger(
                        patch, "totalSlots", shelf.getTotalSlots()
                )
        );

        request.setStatus(
                PatchUtils.getString(
                        patch, "status", shelf.getStatus()
                )
        );

        requestValidator.validate(request);

        return updateShelf(id, request);
    }

    @Transactional(readOnly = true)
    public Page<ShelfResponse> getAllShelves(
            String status,
            Long routerId,
            Pageable pageable
    ) {

        Specification<Shelf> specification =
                EquipmentSpecifications
                        .<Shelf>textEquals("status", status)
                        .and(
                                EquipmentSpecifications
                                        .<Shelf>parentIdEquals(
                                                "router", routerId
                                        )
                        );

        return shelfRepository
                .findAll(specification, pageable)
                .map(mapper::toShelfResponse);
    }
    public ShelfResponse getShelfById(Long id) {

        return mapper.toShelfResponse(findShelf(id));
    }

    public List<ShelfResponse> getShelvesByRouterId(Long routerId) {

        findRouter(routerId);

        return shelfRepository.findByRouterId(routerId)
                .stream()
                .map(mapper::toShelfResponse)
                .toList();
    }

    public ShelfTreeResponse getShelfTree(Long id) {

        return mapper.toShelfTreeResponse(findShelf(id));
    }

    @Transactional
    public ShelfResponse createShelf(ShelfRequest request) {

        Router router = findRouter(request.getRouterId());

        if (shelfRepository.existsByShelfNumber(
                request.getShelfNumber()
        )) {
            throw new ConflictException(
                    "Shelf number already exists"
            );
        }

        Shelf shelf = new Shelf();

        applyRequest(shelf, request, router);

        Shelf savedShelf = shelfRepository.saveAndFlush(shelf);

        return mapper.toShelfResponse(savedShelf);
    }

    @Transactional
    public ShelfResponse updateShelf(
            Long id,
            ShelfRequest request
    ) {
        Shelf shelf = findShelf(id);

        Router router = findRouter(request.getRouterId());

        if (shelfRepository.existsByShelfNumberAndIdNot(
                request.getShelfNumber(), id
        )) {
            throw new ConflictException(
                    "Shelf number already exists"
            );
        }

        long existingSlots = slotRepository.countByShelfId(id);

        if (request.getTotalSlots() < existingSlots) {
            throw new ConflictException(
                    "Total slots cannot be less than the number "
                            + "of existing slots"
            );
        }

        applyRequest(shelf, request, router);

        Shelf updatedShelf = shelfRepository.saveAndFlush(shelf);

        return mapper.toShelfResponse(updatedShelf);
    }

    @Transactional
    public void deleteShelf(Long id) {

        Shelf shelf = findShelf(id);

        if (slotRepository.existsByShelfId(id)) {
            throw new ConflictException(
                    "Cannot delete shelf because it contains slots"
            );
        }

        shelfRepository.delete(shelf);
    }

    private Shelf findShelf(Long id) {

        return shelfRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shelf not found: " + id
                        )
                );
    }

    private Router findRouter(Long id) {

        return routerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Router not found: " + id
                        )
                );
    }

    // HELPER: MAP REQUEST TO ENTITY

    private void applyRequest(
            Shelf shelf,
            ShelfRequest request,
            Router router
    ) {
        shelf.setRouter(router);
        shelf.setShelfNumber(request.getShelfNumber());
        shelf.setShelfType(request.getShelfType());
        shelf.setSerialNumber(request.getSerialNumber());
        shelf.setTotalSlots(request.getTotalSlots());
        shelf.setStatus(request.getStatus());
    }
}