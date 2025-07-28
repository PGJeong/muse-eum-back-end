package com.muse_eum.app.event.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificationRequest {
    private String name;
    private String birthDay;
}
