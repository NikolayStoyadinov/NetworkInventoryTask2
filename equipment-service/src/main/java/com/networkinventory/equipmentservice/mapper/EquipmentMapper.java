package com.networkinventory.equipmentservice.mapper;

import com.networkinventory.equipmentservice.entity.*;
import com.networkinventory.equipmentservice.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class EquipmentMapper {

    // ROUTER

    public RouterResponse toRouterResponse(Router router) {

        RouterResponse response = new RouterResponse();

        mapRouterFields(router, response);

        return response;
    }

    private void mapRouterFields(
            Router router,
            RouterResponse response
    ) {
        response.setId(router.getId());
        response.setSiteId(router.getSiteId());
        response.setHostname(router.getHostname());
        response.setVendor(router.getVendor());
        response.setModel(router.getModel());
        response.setSerialNumber(router.getSerialNumber());
        response.setManagementIp(router.getManagementIp());
        response.setSoftwareVersion(router.getSoftwareVersion());
        response.setStatus(router.getStatus());
        response.setCreatedAt(router.getCreatedAt());
        response.setUpdatedAt(router.getUpdatedAt());
    }

    // SHELF

    public ShelfResponse toShelfResponse(Shelf shelf) {

        ShelfResponse response = new ShelfResponse();

        mapShelfFields(shelf, response);

        return response;
    }

    private void mapShelfFields(
            Shelf shelf,
            ShelfResponse response
    ) {
        response.setId(shelf.getId());
        response.setRouterId(shelf.getRouter().getId());
        response.setShelfNumber(shelf.getShelfNumber());
        response.setShelfType(shelf.getShelfType());
        response.setSerialNumber(shelf.getSerialNumber());
        response.setTotalSlots(shelf.getTotalSlots());
        response.setStatus(shelf.getStatus());
        response.setCreatedAt(shelf.getCreatedAt());
        response.setUpdatedAt(shelf.getUpdatedAt());
    }

    // SLOT

    public SlotResponse toSlotResponse(Slot slot) {

        SlotResponse response = new SlotResponse();

        mapSlotFields(slot, response);

        return response;
    }

    private void mapSlotFields(
            Slot slot,
            SlotResponse response
    ) {
        response.setId(slot.getId());
        response.setShelfId(slot.getShelf().getId());
        response.setSlotNumber(slot.getSlotNumber());
        response.setSlotType(slot.getSlotType());
        response.setStatus(slot.getStatus());
        response.setCreatedAt(slot.getCreatedAt());
        response.setUpdatedAt(slot.getUpdatedAt());
    }

    // CARD

    public CardResponse toCardResponse(Card card) {

        if (card == null) {
            return null;
        }

        CardResponse response = new CardResponse();

        response.setId(card.getId());

        response.setSlotId(
                card.getSlot() != null
                        ? card.getSlot().getId()
                        : null
        );

        response.setPartNumber(card.getPartNumber());
        response.setSerialNumber(card.getSerialNumber());
        response.setCardType(card.getCardType());
        response.setPortCount(card.getPortCount());
        response.setHardwareRevision(card.getHardwareRevision());
        response.setStatus(card.getStatus());
        response.setCreatedAt(card.getCreatedAt());
        response.setUpdatedAt(card.getUpdatedAt());

        return response;
    }

    // ROUTER TREE

    public RouterTreeResponse toRouterTreeResponse(Router router) {

        RouterTreeResponse response = new RouterTreeResponse();

        mapRouterFields(router, response);

        response.setShelves(
                router.getShelves()
                        .stream()
                        .map(this::toShelfTreeResponse)
                        .toList()
        );

        return response;
    }

    // SHELF TREE

    public ShelfTreeResponse toShelfTreeResponse(Shelf shelf) {

        ShelfTreeResponse response = new ShelfTreeResponse();

        mapShelfFields(shelf, response);

        response.setSlots(
                shelf.getSlots()
                        .stream()
                        .map(this::toSlotTreeResponse)
                        .toList()
        );

        return response;
    }

    // SLOT TREE

    public SlotTreeResponse toSlotTreeResponse(Slot slot) {

        SlotTreeResponse response = new SlotTreeResponse();

        mapSlotFields(slot, response);

        response.setCard(
                toCardResponse(slot.getCard())
        );

        return response;
    }
}