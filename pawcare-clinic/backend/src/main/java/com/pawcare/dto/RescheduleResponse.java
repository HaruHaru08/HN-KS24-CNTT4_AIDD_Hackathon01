package com.pawcare.dto;

import com.pawcare.model.RescheduleLog;
import com.pawcare.model.Stay;
import java.util.List;

public class RescheduleResponse {
    private final Stay stay;
    private final int fee;
    private final List<RescheduleLog> history;

    public RescheduleResponse(Stay stay, int fee, List<RescheduleLog> history) {
        this.stay = stay;
        this.fee = fee;
        this.history = history;
    }

    public Stay getStay() {
        return stay;
    }

    public int getFee() {
        return fee;
    }

    public List<RescheduleLog> getHistory() {
        return history;
    }
}
