package com.muse_eum.app.auth.dto.out;

import com.muse_eum.app.auth.dto.out.BaseUserInfoResponseDto;
import com.muse_eum.app.common.enums.Provider;
import com.muse_eum.app.common.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ManagerUserInfoResponseDto extends BaseUserInfoResponseDto {
    private ManagerInfo manager;

    public ManagerUserInfoResponseDto(String name, String email, UserType userType, Provider provider,
                                      ManagerInfo manager) {
        super(name, email, userType, provider); // 부모 생성자 호출
        this.manager = manager;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ManagerInfo {
        private String agencyName;
        private String groupName;
        private String profileImg;
    }
}
