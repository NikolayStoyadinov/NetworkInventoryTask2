package com.networkinventory.equipmentservice.controller;

import com.networkinventory.equipmentservice.dto.request.ShelfRequest;
import com.networkinventory.equipmentservice.dto.response.ShelfResponse;
import com.networkinventory.equipmentservice.dto.response.ShelfTreeResponse;
import com.networkinventory.equipmentservice.service.ShelfService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shelves")
public class ShelfController {

    private final ShelfService shelfService;

    public ShelfController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping
    public List<ShelfResponse> getAllShelves() {

        return shelfService.getAllShelves();
    }

    @GetMapping("/{id}")
    public ShelfResponse getShelfById(
            @PathVariable Long id
    ) {
        return shelfService.getShelfById(id);
    }

    @GetMapping("/router/{routerId}")
    public List<ShelfResponse> getShelvesByRouterId(
            @PathVariable Long routerId
    ) {
        return shelfService.getShelvesByRouterId(routerId);
    }

    @GetMapping("/{id}/tree")
    public ShelfTreeResponse getShelfTree(
            @PathVariable Long id
    ) {
        return shelfService.getShelfTree(id);
    }

    @PostMapping
    public ResponseEntity<ShelfResponse> createShelf(
            @Valid @RequestBody ShelfRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(shelfService.createShelf(request));
    }

    @PutMapping("/{id}")
    public ShelfResponse updateShelf(
            @PathVariable Long id,
            @Valid @RequestBody ShelfRequest request
    ) {
        return shelfService.updateShelf(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShelf(
            @PathVariable Long id
    ) {
        shelfService.deleteShelf(id);

        return ResponseEntity.noContent().build();
    }
}