package com.muse_eum.app.common.openvidu.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class RecordingListResponseDto {
    private List<RecordingResponseDto> items;
}
