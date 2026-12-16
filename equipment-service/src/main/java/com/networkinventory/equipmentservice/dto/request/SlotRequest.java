package com.networkinventory.equipmentservice.dto.request;

import jakarta.validation.constraints.*;

public class SlotRequest {

    @NotNull
    @Positive
    private Long shelfId;

    @NotNull
    @PositiveOrZero
    private Integer slotNumber;

    @Size(max = 60)
    private String slotType;

    @NotBlank
    @Size(max = 20)
    private String status;

    public Long getShelfId() {
        return shelfId;
    }

    public void setShelfId(Long shelfId) {
        this.shelfId = shelfId;
    }

    public Integer getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(Integer slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getSlotType() {
        return slotType;
    }

    public void setSlotType(String slotType) {
        this.slotType = slotType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}