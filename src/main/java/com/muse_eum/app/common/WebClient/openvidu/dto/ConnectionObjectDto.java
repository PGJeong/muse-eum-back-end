package com.muse_eum.app.common.WebClient.openvidu.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionObjectDto {
    private String connectionId;
    private String token;
    private String role;
    private String status;
    private String clientData;
    private Long createAt; // UTC milliseconds
    private Long activeAt; // 발급된 토큰을 사용자가 Session.connect()로 실제 접속한 시간. UTC milliseconds
}
