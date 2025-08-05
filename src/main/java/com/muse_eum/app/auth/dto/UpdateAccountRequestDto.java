package com.muse_eum.app.auth.dto;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAccountRequestDto {

    // FAN 전용
    private String FAN_nickname;
    private String FAN_language;
    private String FAN_phone;
    private LocalDate FAN_birthDate;

    // MANAGER 전용
    private String MANAGER_agencyName;
    private String MANAGER_groupName;
    private String MANAGER_GroupProfileImg;

    // ARTIST 전용
    private String ARTIST_artistProfileImg;
}
