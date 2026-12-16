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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ShelfService {

    private final ShelfRepository shelfRepository;
    private final RouterRepository routerRepository;
    private final SlotRepository slotRepository;
    private final EquipmentMapper mapper;

    public ShelfService(
            ShelfRepository shelfRepository,
            RouterRepository routerRepository,
            SlotRepository slotRepository,
            EquipmentMapper mapper
    ) {
        this.shelfRepository = shelfRepository;
        this.routerRepository = routerRepository;
        this.slotRepository = slotRepository;
        this.mapper = mapper;
    }

    // GET ALL SHELVES

    public List<ShelfResponse> getAllShelves() {

        return shelfRepository.findAll()
                .stream()
                .map(mapper::toShelfResponse)
                .toList();
    }

    // GET SHELF BY ID

    public ShelfResponse getShelfById(Long id) {

        return mapper.toShelfResponse(findShelf(id));
    }

    // GET SHELVES BY ROUTER ID

    public List<ShelfResponse> getShelvesByRouterId(Long routerId) {

        findRouter(routerId);

        return shelfRepository.findByRouterId(routerId)
                .stream()
                .map(mapper::toShelfResponse)
                .toList();
    }

    // GET SHELF TREE

    public ShelfTreeResponse getShelfTree(Long id) {

        return mapper.toShelfTreeResponse(findShelf(id));
    }

    // CREATE SHELF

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

    // UPDATE SHELF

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

    // DELETE SHELF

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

    // HELPER: FIND SHELF

    private Shelf findShelf(Long id) {

        return shelfRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shelf not found: " + id
                        )
                );
    }

    // HELPER: FIND ROUTER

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