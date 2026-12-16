package com.networkinventory.equipmentservice.dto.response;

public class SlotTreeResponse extends SlotResponse {

    private CardResponse card;

    public CardResponse getCard() {
        return card;
    }

    public void setCard(CardResponse card) {
        this.card = card;
    }
}