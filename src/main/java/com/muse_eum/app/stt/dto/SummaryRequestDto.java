package com.muse_eum.app.stt.dto;

import java.util.List;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

@Data
@Builder
@Getter
public class SummaryRequestDto {
    private String model;
    private List<Message> messages;
    private Double temperature;
}
