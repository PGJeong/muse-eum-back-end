package com.muse_eum.app.event.dto.out;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class FanEventResponseDto {
    private String fanUuid;
    private int order;
    private String fanName;
    private String nickName;
    private String language;
    private String phone;
    private LocalDate birthDay;
}
