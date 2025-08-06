package com.muse_eum.app.common.redis.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FanInQueueDto {
    private String fanUuid;
    private int order; // SortedSet의 score로 사용
}
