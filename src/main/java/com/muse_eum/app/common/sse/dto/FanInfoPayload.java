package com.muse_eum.app.common.sse.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class FanInfoPayload {
    private String fanName;
    private List<PastEventInfo> pastEvents;
}
