package com.muse_eum.app.stt.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SummaryResponseDto {
    private List<Choice> choices;

    public String firstContent() {
        if (choices == null || choices.isEmpty()) {
            return null;
        }
        Message m = choices.get(0).getMessage();
        return (m != null) ? m.getContent() : null;
    }
}
