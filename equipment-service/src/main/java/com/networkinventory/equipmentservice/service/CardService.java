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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CardService {

    private final CardRepository cardRepository;
    private final SlotRepository slotRepository;
    private final EquipmentMapper mapper;

    public CardService(
            CardRepository cardRepository,
            SlotRepository slotRepository,
            EquipmentMapper mapper
    ) {
        this.cardRepository = cardRepository;
        this.slotRepository = slotRepository;
        this.mapper = mapper;
    }

    // GET ALL CARDS

    public List<CardResponse> getAllCards() {

        return cardRepository.findAll()
                .stream()
                .map(mapper::toCardResponse)
                .toList();
    }

    // GET CARD BY ID

    public CardResponse getCardById(Long id) {

        return mapper.toCardResponse(findCard(id));
    }

    // GET CARD BY SLOT ID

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

    // GET UNASSIGNED CARDS

    public List<CardResponse> getUnassignedCards() {

        return cardRepository.findBySlotIsNull()
                .stream()
                .map(mapper::toCardResponse)
                .toList();
    }

    // CREATE CARD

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

    // UPDATE CARD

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

    // ASSIGN CARD TO SLOT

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

    // UNASSIGN CARD FROM SLOT

    @Transactional
    public CardResponse unassignCard(Long cardId) {

        Card card = findCard(cardId);

        changeSlot(card, null);

        Card updatedCard = cardRepository.saveAndFlush(card);

        return mapper.toCardResponse(updatedCard);
    }

    // DELETE CARD

    @Transactional
    public void deleteCard(Long id) {

        Card card = findCard(id);

        changeSlot(card, null);

        cardRepository.delete(card);
    }

    // HELPER: FIND CARD

    private Card findCard(Long id) {

        return cardRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Card not found: " + id
                        )
                );
    }

    // HELPER: FIND SLOT

    private Slot findSlot(Long id) {

        return slotRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Slot not found: " + id
                        )
                );
    }

    // HELPER: CHANGE CARD ASSIGNMENT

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