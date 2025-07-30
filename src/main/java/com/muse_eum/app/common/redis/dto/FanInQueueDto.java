package com.muse_eum.app.common.redis.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FanInQueueDto {
    private String fanUuid;
    private int order; // SortedSet의 score로 사용
}
