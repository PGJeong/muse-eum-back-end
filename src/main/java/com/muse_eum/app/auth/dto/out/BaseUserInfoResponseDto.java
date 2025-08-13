package com.muse_eum.app.auth.dto.out;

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
public abstract class BaseUserInfoResponseDto {
    private String name;
    private String email;
    private UserType type;
    private Provider provider;
}
