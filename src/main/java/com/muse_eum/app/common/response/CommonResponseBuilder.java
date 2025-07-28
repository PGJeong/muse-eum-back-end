package com.muse_eum.app.common.response;

public class CommonResponseBuilder {


    private static final String SUCCESS = "SUCCESS";
    private static final String CREATED = "CREATED";
    //성공 응답(no data)
    public static <T> Response<T> success(String message) {
        return Response.<T>builder().status(SUCCESS).message(message).build();
    }

    // 성공 응답 (with data, success 외 다른 상태)
    public static <T> Response<T> success(String status, String message, T data) {
        return Response.<T>builder().status(status).message(message).data(data).build();
    }

    // 성공 200 응답
    public static <T> Response<T> success(String message, T data) {
        return success(SUCCESS, message, data);
    }

    // 성공 201 응답
    public static <T> Response<T> successCreated(String message, T data) {
        return success(CREATED, message, data);
    }

    // 실패 응답 생성
    public static <T> Response<T> fail(String message) {
        return Response.<T>builder().status("fail").message(message).build();
    }

    private CommonResponseBuilder() {}
}
