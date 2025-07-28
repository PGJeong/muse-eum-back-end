package com.muse_eum.app.common.response;

import lombok.*;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Response<T> {
    private String status;
    private String message;
    private T data;
}
