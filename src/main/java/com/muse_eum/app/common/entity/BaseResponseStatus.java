package com.muse_eum.app.common.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@AllArgsConstructor
public enum BaseResponseStatus {

    /**
     * 200: 요청 성공
     **/
    SUCCESS(HttpStatus.OK, true, 200, "요청에 성공하였습니다."),
    CREATED(HttpStatus.CREATED, true, 201, "생성에 성공하였습니다."),
    /**
     * 400 : security 에러
     */
    WRONG_JWT_TOKEN(HttpStatus.UNAUTHORIZED, false, 401, "다시 로그인 해주세요"),
    NO_SIGN_IN(HttpStatus.UNAUTHORIZED, false, 402, "로그인을 먼저 진행해주세요"),
    NO_ACCESS_AUTHORITY(HttpStatus.FORBIDDEN, false, 403, "접근 권한이 없습니다"),
    DISABLED_USER(HttpStatus.FORBIDDEN, false, 404, "비활성화된 계정입니다. 계정을 복구하시겠습니까?"),
    FAILED_TO_RESTORE(HttpStatus.INTERNAL_SERVER_ERROR, false, 405, "계정 복구에 실패했습니다. 관리자에게 문의해주세요."),

    /**
     * 900: 기타 에러
     */
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, false, 900, "Internal server error"),
    SSE_SEND_FAIL(HttpStatus.INTERNAL_SERVER_ERROR, false, 901, "알림 전송에 실패하였습니다."),
    MAIL_SEND_FAIL(HttpStatus.INTERNAL_SERVER_ERROR, false, 902, "메일 전송에 실패하였습니다."),

    /**
     * 2000: users service error
     */
    // token
    TOKEN_NOT_VALID(HttpStatus.UNAUTHORIZED, false, 2001, "토큰이 유효하지 않습니다."),

    // Users
    DUPLICATED_USER(HttpStatus.CONFLICT, false, 2101, "이미 가입된 사용자입니다."),
    FAILED_TO_LOGIN(HttpStatus.UNAUTHORIZED, false, 2102, "아이디 또는 패스워드를 다시 확인하세요."),
    DUPLICATED_SOCIAL_USER(HttpStatus.CONFLICT, false, 2103, "이미 소셜 연동된 계정입니다."),
    DUPLICATED_SOCIAL_PROVIDER_USER(HttpStatus.CONFLICT, false, 2104, "계정에 동일한 플랫폼이 이미 연동되어있습니다"),
    NO_EXIST_USER(HttpStatus.NOT_FOUND, false, 2105, "존재하지 않는 사용자 정보입니다."),
    PASSWORD_SAME_FAILED(HttpStatus.BAD_REQUEST, false, 2106, "현재 사용중인 비밀번호 입니다."),
    PASSWORD_CONTAIN_NUM_FAILED(HttpStatus.BAD_REQUEST, false, 2107, "휴대폰 번호를 포함한 비밀번호 입니다."),
    PASSWORD_MATCH_FAILED(HttpStatus.BAD_REQUEST, false, 2108, "패스워드를 다시 확인해주세요."),
    NO_SUPPORTED_PROVIDER(HttpStatus.BAD_REQUEST, false, 2109, "지원하지 않는 플랫폼입니다"),
    DUPLICATED_NICKNAME(HttpStatus.CONFLICT, false, 2010, "이미 사용중인 닉네임입니다."),
    SAME_NICKNAME(HttpStatus.CONFLICT, false, 2011, "현재 사용중인 닉네임입니다."),
    INVALID_EMAIL_ADDRESS(HttpStatus.BAD_REQUEST, false, 2012, "이메일을 다시 확인해주세요."),
    FAILED_TO_SIGN_UP(HttpStatus.INTERNAL_SERVER_ERROR, false, 2013, "회원가입에 실패했습니다."),
    LOGINID_SAME_FAILED(HttpStatus.BAD_REQUEST, false, 2014, "현재 사용중인 아이디 입니다."),
    EMAIL_VERIFICATION_CODE_NOT_FOUND(HttpStatus.UNAUTHORIZED, false, 2015, "인증 코드가 만료되었거나 존재하지 않습니다."),
    EMAIL_VERIFICATION_CODE_MISMATCH(HttpStatus.UNAUTHORIZED, false, 2016, "인증 코드가 일치하지 않습니다."),
    EMAIL_NOT_VERIFIED(HttpStatus.UNAUTHORIZED, false, 2017, "이메일 인증코드를 검증해 주세요."),
    INVALID_BIRTHDATE(HttpStatus.CONFLICT, false, 2018, "생년월일이 올바르지 않습니다."),
    DUPLICATED_GROUP(HttpStatus.CONFLICT, false, 2019, "이미 존재하는 그룹입니다."),
    NO_EXIST_ARTIST(HttpStatus.NOT_FOUND, false, 2020, "존재하지 않는 아티스트 정보입니다."),
    // Pet
    NO_EXIST_CATEGORY(HttpStatus.NOT_FOUND, false, 2401, "존재하지 않는 카테고리입니다."),
    DUPLICATED_CATEGORY(HttpStatus.CONFLICT, false, 3006, "이미 등록된 카테고리입니다"),
    //    DUPLICATED_CATEGORY_ORDER(HttpStatus.CONFLICT, false, 3008, "이미 등록된 순서입니다"),
//    // Interest
    NO_EXIST_INTEREST(HttpStatus.NOT_FOUND, false, 2501, "존재하지 않는 관심사입니다."),

    // Event
    REDIS_CONNECTION_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, false, 2600, "Redis Connection Error"),
    NO_EXIST_EVENT(HttpStatus.NOT_FOUND, false, 2601, "존재하지 않는 이벤트입니다."),
    FORBIDDEN_EVENT(HttpStatus.FORBIDDEN, false, 2602, "해당 이벤트에 접근 권한이 없습니다."),
    NO_EXIST_SESSION(HttpStatus.NOT_FOUND, false, 2603, "존재하지 않는 세션입니다."),
    FORBIDDEN_SESSION(HttpStatus.FORBIDDEN, false, 2604, "이미 종료된 세션입니다."),
    DUPLICATE_WAITING_ROOM(HttpStatus.CONFLICT, false, 2605, "이미 만들어진 세션입니다"),
    EXCEL_READ_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, false, 4004, "excel 읽는 중 오류 발생"),
    NO_EXIST_SCRIPT(HttpStatus.NOT_FOUND, false, 2606, "존재하지 않는 대본입니다."),

    /**
     * 3000: product service error
     */

    // Shorts
    NO_EXIST_PRODUCT(HttpStatus.NOT_FOUND, false, 3001, "존재하지 않는 상품입니다"),
    NO_EXIST_OPTION(HttpStatus.NOT_FOUND, false, 3002, "존재하지 않는 옵션입니다"),

    DUPLICATED_PRODUCT(HttpStatus.CONFLICT, false, 3004, "이미 등록된 상품입니다"),
    DUPLICATED_OPTION(HttpStatus.CONFLICT, false, 3005, "이미 등록된 옵션입니다"),

    NO_EXIST_OPTIONS_IN_PRODUCT(HttpStatus.NOT_FOUND, false, 3007, "해당 상품에 옵션이 존재하지 않습니다"),

    /**
     * 4000: photobook service error
     */

    // Photobook
    NO_EXIST_PHOTOBOOK(HttpStatus.NOT_FOUND, false, 4001, "존재하지 않는 포토북입니다"),
    NO_PHOTOBOOK_AUTHORITY(HttpStatus.BAD_REQUEST, false, 4002, "아카이브 접근 권한이 없습니다"),
    S3_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, false, 4003, "S3 업로드 중 오류 발생"),
    DUPLICATED_SMILE_PHOTO(HttpStatus.CONFLICT, false, 4004, "아티스트당 8장을 초과해서 저장할 수 없습니다"),
    NO_DELETE_PHOTO(HttpStatus.CONFLICT, false, 4004, "더 이상 삭제할 수 없습니다"),
    NO_EXIST_VIDEO_RECORDING(HttpStatus.NOT_FOUND, false, 4001, "존재하지 않는 비디오입니다"),
    /**
     * 5000: notification service error
     */

    // Notification
    NO_EXIST_NOTIFICATION_SETTING(HttpStatus.NOT_FOUND, false, 5001, "유저의 알림 설정이 존재하지 않습니다."),
    EXIST_NOTIFICATION_SETTING(HttpStatus.BAD_REQUEST, false, 5002, "유저의 알림 설정이 이미 존재합니다."),
    NO_EXIST_NOTIFICATION(HttpStatus.NOT_FOUND, false, 5003, "존재하지 않는 알림입니다."),
    CANNOT_SHARE(HttpStatus.BAD_REQUEST, false, 5004, "공유할 수 없는 유저입니다."),

    /**
     * 6000: api error
     */
    // Gpt
    GPT_API_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, false, 6001, "GPT API 호출에 실패했습니다."),

    // OpenVidu
    OPENVIDU_API_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, false, 6000, "OpenVidu Exception."),
    OPENVIDU_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, false, 2606, "OPENVIDU 관련 에러"),
    OPENVIDU_SESSION_NOT_FOUND(HttpStatus.INTERNAL_SERVER_ERROR, false, 2606, "OPENVIDU에 해당 세션 없음"),
    OPENVIDU_SESSION_FORBIDDEN(HttpStatus.INTERNAL_SERVER_ERROR, false, 2606, "OPENVIDU 해당 세션에 접근 불가. 권한 없음"),

    /**
     * 7000: review service error
     */
    DUPLICATED_REVIEW(HttpStatus.CONFLICT, false, 7001, "이미 리뷰를 작성하셨습니다."),
    NO_EXIST_REVIEW(HttpStatus.NOT_FOUND, false, 7002, "존재하지 않는 리뷰입니다."),

    /**
     * 8000: media service error
     */
    NO_EXIST_MEDIA(HttpStatus.NOT_FOUND, false, 8001, "존재하지 않는 미디어입니다."),
    SCHEDULE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, false, 8001, "존재하지 않는 미디어입니다."),


    NO_EXIST_CONVERSATION_RECORD(HttpStatus.NOT_FOUND, false, 8002, "대화기록이 존재하지 않습니다.")
    ;
    private final HttpStatusCode httpStatusCode;
    private final boolean isSuccess;
    private final int code;
    private final String message;

}