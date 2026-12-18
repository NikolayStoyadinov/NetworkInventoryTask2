package com.networkinventory.equipmentservice.controller;

import com.networkinventory.equipmentservice.dto.request.SlotRequest;
import com.networkinventory.equipmentservice.dto.response.SlotResponse;
import com.networkinventory.equipmentservice.dto.response.SlotTreeResponse;
import com.networkinventory.equipmentservice.service.SlotService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/slots")
public class SlotController {

    private final SlotService slotService;

    public SlotController(SlotService slotService) {
        this.slotService = slotService;
    }

    @PatchMapping("/{id}")
    public SlotResponse patchSlot(
            @PathVariable Long id,
            @RequestBody Map<String, Object> patch
    ) {
        return slotService.patchSlot(id, patch);
    }

    @GetMapping
    public PagedModel<SlotResponse> getAllSlots(

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            Long shelfId,

            @PageableDefault(
                    size = 20,
                    sort = "id",
                    direction = Sort.Direction.ASC
            )
            Pageable pageable
    ) {

        return new PagedModel<>(
                slotService.getAllSlots(
                        status,
                        shelfId,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public SlotResponse getSlotById(
            @PathVariable Long id
    ) {
        return slotService.getSlotById(id);
    }

    @GetMapping("/shelf/{shelfId}")
    public List<SlotResponse> getSlotsByShelfId(
            @PathVariable Long shelfId
    ) {
        return slotService.getSlotsByShelfId(shelfId);
    }

    @GetMapping("/{id}/tree")
    public SlotTreeResponse getSlotTree(
            @PathVariable Long id
    ) {
        return slotService.getSlotTree(id);
    }

    @PostMapping
    public ResponseEntity<SlotResponse> createSlot(
            @Valid @RequestBody SlotRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(slotService.createSlot(request));
    }

    @PutMapping("/{id}")
    public SlotResponse updateSlot(
            @PathVariable Long id,
            @Valid @RequestBody SlotRequest request
    ) {
        return slotService.updateSlot(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSlot(
            @PathVariable Long id
    ) {
        slotService.deleteSlot(id);

        return ResponseEntity.noContent().build();
    }
}