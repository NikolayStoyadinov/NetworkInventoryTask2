package com.networkinventory.equipmentservice.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

public class SlotTreeResponse extends SlotResponse {

    private CardResponse card;

    public CardResponse getCard() {
        return card;
    }

    public void setCard(CardResponse card) {
        this.card = card;
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public List<CardResponse> getCards() {
        return card == null ? List.of() : List.of(card);
    }
}