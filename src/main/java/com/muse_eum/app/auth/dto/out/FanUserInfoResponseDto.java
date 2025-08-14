package com.muse_eum.app.auth.dto.out;

import com.muse_eum.app.auth.dto.out.BaseUserInfoResponseDto;
import com.muse_eum.app.common.enums.Provider;
import com.muse_eum.app.common.enums.UserType;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FanUserInfoResponseDto extends BaseUserInfoResponseDto {
    private FanInfo fan;

    public FanUserInfoResponseDto(String name, String email, UserType userType, Provider provider, FanInfo fan) {
        super(name, email, userType, provider); // 부모 생성자 호출
        this.fan = fan;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FanInfo {
        private String nickname;
        private String language;
        private String phone;
        private LocalDate birthDate;
    }
}
