package com.networkinventory.equipmentservice.dto.response;

import java.util.ArrayList;
import java.util.List;

public class RouterTreeResponse extends RouterResponse {

    private List<ShelfTreeResponse> shelves = new ArrayList<>();

    public List<ShelfTreeResponse> getShelves() {
        return shelves;
    }

    public void setShelves(List<ShelfTreeResponse> shelves) {
        this.shelves = shelves;
    }
}