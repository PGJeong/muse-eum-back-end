package com.muse_eum.app.common.sse.dto;

import java.time.LocalDate;

public record PastEventInfo(
    String eventName,
    LocalDate eventDate
) {}
