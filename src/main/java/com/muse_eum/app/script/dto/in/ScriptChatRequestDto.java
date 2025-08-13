package com.muse_eum.app.script.dto.in;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScriptChatRequestDto {
    @NotBlank
    private String fanUuid;

    @NotBlank
    private String artistUuid;

    @NotBlank
    private String question;
}
