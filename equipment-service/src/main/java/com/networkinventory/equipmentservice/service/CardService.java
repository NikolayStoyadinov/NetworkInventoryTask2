package com.networkinventory.equipmentservice.service;

import com.networkinventory.equipmentservice.dto.request.CardRequest;
import com.networkinventory.equipmentservice.dto.response.CardResponse;
import com.networkinventory.equipmentservice.entity.Card;
import com.networkinventory.equipmentservice.entity.Slot;
import com.networkinventory.equipmentservice.exception.ConflictException;
import com.networkinventory.equipmentservice.exception.ResourceNotFoundException;
import com.networkinventory.equipmentservice.mapper.EquipmentMapper;
import com.networkinventory.equipmentservice.repository.CardRepository;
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
public class CardService {

    private final CardRepository cardRepository;
    private final SlotRepository slotRepository;
    private final EquipmentMapper mapper;
    private final RequestValidator requestValidator;

    public CardService(
            CardRepository cardRepository,
            SlotRepository slotRepository,
            EquipmentMapper mapper,
            RequestValidator requestValidator
    ) {
        this.cardRepository = cardRepository;
        this.slotRepository = slotRepository;
        this.mapper = mapper;
        this.requestValidator = requestValidator;
    }

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "slotId",
            "partNumber",
            "serialNumber",
            "cardType",
            "portCount",
            "hardwareRevision",
            "status"
    );

    @Transactional
    public CardResponse patchCard(
            Long id,
            Map<String, Object> patch
    ) {

        Card card = findCard(id);

        PatchUtils.validateFields(patch, PATCHABLE_FIELDS);

        CardRequest request = new CardRequest();

        Long currentSlotId = card.getSlot() == null
                ? null
                : card.getSlot().getId();

        request.setSlotId(
                PatchUtils.getLong(
                        patch, "slotId", currentSlotId
                )
        );

        request.setPartNumber(
                PatchUtils.getString(
                        patch, "partNumber", card.getPartNumber()
                )
        );

        request.setSerialNumber(
                PatchUtils.getString(
                        patch, "serialNumber", card.getSerialNumber()
                )
        );

        request.setCardType(
                PatchUtils.getString(
                        patch, "cardType", card.getCardType()
                )
        );

        request.setPortCount(
                PatchUtils.getInteger(
                        patch, "portCount", card.getPortCount()
                )
        );

        request.setHardwareRevision(
                PatchUtils.getString(
                        patch, "hardwareRevision",
                        card.getHardwareRevision()
                )
        );

        request.setStatus(
                PatchUtils.getString(
                        patch, "status", card.getStatus()
                )
        );

        requestValidator.validate(request);

        return updateCard(id, request);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(
            String status,
            String cardType,
            Pageable pageable
    ) {

        Specification<Card> specification =
                EquipmentSpecifications
                        .<Card>textEquals("status", status)
                        .and(
                                EquipmentSpecifications
                                        .<Card>textEquals(
                                                "cardType", cardType
                                        )
                        );

        return cardRepository
                .findAll(specification, pageable)
                .map(mapper::toCardResponse);
    }

    public CardResponse getCardById(Long id) {

        return mapper.toCardResponse(findCard(id));
    }

    public CardResponse getCardBySlotId(Long slotId) {

        findSlot(slotId);

        Card card = cardRepository.findBySlotId(slotId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No card assigned to slot: " + slotId
                        )
                );

        return mapper.toCardResponse(card);
    }

    public List<CardResponse> getUnassignedCards() {

        return cardRepository.findBySlotIsNull()
                .stream()
                .map(mapper::toCardResponse)
                .toList();
    }

    @Transactional
    public CardResponse createCard(CardRequest request) {

        if (cardRepository.existsBySerialNumber(
                request.getSerialNumber()
        )) {
            throw new ConflictException(
                    "Card serial number already exists"
            );
        }

        Slot slot = null;

        if (request.getSlotId() != null) {

            slot = findSlot(request.getSlotId());

            if (cardRepository.existsBySlotId(slot.getId())) {
                throw new ConflictException(
                        "Slot already contains a card"
                );
            }
        }

        Card card = new Card();

        applyRequest(card, request, slot);

        Card savedCard = cardRepository.saveAndFlush(card);

        return mapper.toCardResponse(savedCard);
    }

    @Transactional
    public CardResponse updateCard(
            Long id,
            CardRequest request
    ) {
        Card card = findCard(id);

        if (cardRepository.existsBySerialNumberAndIdNot(
                request.getSerialNumber(), id
        )) {
            throw new ConflictException(
                    "Card serial number already exists"
            );
        }

        Slot slot = null;

        if (request.getSlotId() != null) {

            slot = findSlot(request.getSlotId());

            if (cardRepository.existsBySlotIdAndIdNot(
                    slot.getId(), id
            )) {
                throw new ConflictException(
                        "Slot already contains another card"
                );
            }
        }

        applyRequest(card, request, slot);

        Card updatedCard = cardRepository.saveAndFlush(card);

        return mapper.toCardResponse(updatedCard);
    }

    @Transactional
    public CardResponse assignCardToSlot(
            Long cardId,
            Long slotId
    ) {
        Card card = findCard(cardId);

        Slot slot = findSlot(slotId);

        if (cardRepository.existsBySlotIdAndIdNot(
                slotId, cardId
        )) {
            throw new ConflictException(
                    "Slot already contains another card"
            );
        }

        changeSlot(card, slot);

        Card updatedCard = cardRepository.saveAndFlush(card);

        return mapper.toCardResponse(updatedCard);
    }

    @Transactional
    public CardResponse unassignCard(Long cardId) {

        Card card = findCard(cardId);

        changeSlot(card, null);

        Card updatedCard = cardRepository.saveAndFlush(card);

        return mapper.toCardResponse(updatedCard);
    }

    @Transactional
    public void deleteCard(Long id) {

        Card card = findCard(id);

        changeSlot(card, null);

        cardRepository.delete(card);
    }

    private Card findCard(Long id) {

        return cardRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Card not found: " + id
                        )
                );
    }

    private Slot findSlot(Long id) {

        return slotRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Slot not found: " + id
                        )
                );
    }

    private void changeSlot(Card card, Slot newSlot) {

        Slot oldSlot = card.getSlot();

        if (oldSlot != null) {
            oldSlot.setCard(null);
        }

        card.setSlot(newSlot);

        if (newSlot != null) {
            newSlot.setCard(card);
        }
    }

    // HELPER: MAP REQUEST TO ENTITY

    private void applyRequest(
            Card card,
            CardRequest request,
            Slot slot
    ) {
        changeSlot(card, slot);

        card.setPartNumber(request.getPartNumber());
        card.setSerialNumber(request.getSerialNumber());
        card.setCardType(request.getCardType());
        card.setPortCount(request.getPortCount());
        card.setHardwareRevision(request.getHardwareRevision());
        card.setStatus(request.getStatus());
    }
}