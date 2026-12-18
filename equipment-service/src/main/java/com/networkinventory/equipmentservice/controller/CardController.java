package com.networkinventory.equipmentservice.controller;

import com.networkinventory.equipmentservice.dto.request.CardRequest;
import com.networkinventory.equipmentservice.dto.response.CardResponse;
import com.networkinventory.equipmentservice.service.CardService;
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
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PatchMapping("/{id}")
    public CardResponse patchCard(
            @PathVariable Long id,
            @RequestBody Map<String, Object> patch
    ) {
        return cardService.patchCard(id, patch);
    }

    @GetMapping
    public PagedModel<CardResponse> getAllCards(

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            String cardType,

            @PageableDefault(
                    size = 20,
                    sort = "id",
                    direction = Sort.Direction.ASC
            )
            Pageable pageable
    ) {

        return new PagedModel<>(
                cardService.getAllCards(
                        status,
                        cardType,
                        pageable
                )
        );
    }
    @GetMapping("/{id}")
    public CardResponse getCardById(
            @PathVariable Long id
    ) {
        return cardService.getCardById(id);
    }

    @GetMapping("/slot/{slotId}")
    public CardResponse getCardBySlotId(
            @PathVariable Long slotId
    ) {
        return cardService.getCardBySlotId(slotId);
    }

    @GetMapping("/unassigned")
    public List<CardResponse> getUnassignedCards() {

        return cardService.getUnassignedCards();
    }

    @PostMapping
    public ResponseEntity<CardResponse> createCard(
            @Valid @RequestBody CardRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cardService.createCard(request));
    }

    @PutMapping("/{id}")
    public CardResponse updateCard(
            @PathVariable Long id,
            @Valid @RequestBody CardRequest request
    ) {
        return cardService.updateCard(id, request);
    }

    @PutMapping("/{cardId}/assign/{slotId}")
    public CardResponse assignCardToSlot(
            @PathVariable Long cardId,
            @PathVariable Long slotId
    ) {
        return cardService.assignCardToSlot(cardId, slotId);
    }

    @PutMapping("/{id}/unassign")
    public CardResponse unassignCard(
            @PathVariable Long id
    ) {
        return cardService.unassignCard(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long id
    ) {
        cardService.deleteCard(id);

        return ResponseEntity.noContent().build();
    }
}