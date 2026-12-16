package com.networkinventory.equipmentservice.dto.response;

import java.util.ArrayList;
import java.util.List;

public class ShelfTreeResponse extends ShelfResponse {

    private List<SlotTreeResponse> slots = new ArrayList<>();

    public List<SlotTreeResponse> getSlots() {
        return slots;
    }

    public void setSlots(List<SlotTreeResponse> slots) {
        this.slots = slots;
    }
}