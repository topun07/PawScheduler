package com.paws.api.dto;

public class DurationQuoteResponse {
    public int minutes;
    public String rationale;
    public DurationQuoteResponse(int minutes, String rationale) {
        this.minutes = minutes;
        this.rationale = rationale;
    }
}
