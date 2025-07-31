package com.muse_eum.app.room.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class EventSessionDto {
    private String roomId; // 영상통화 세션 id
    private String artistUuid; // 영상 통화 참여한 아티스트 uuid
    private Integer order; // 아티스트 영상통화 순서
}
