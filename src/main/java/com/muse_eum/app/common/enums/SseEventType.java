package com.muse_eum.app.common.enums;

public enum SseEventType {
    /** 초기 구독 확인 */
    SUBSCRIBED,
    /** 다음 아티스트 세션 토큰 발급 */
    NEXT_ARTIST_TOKEN,
    /** callTime 거의 종료 – 5초 전 알림 */
    CALL_ENDING_SOON,
    /** 서버가 강제 disconnect 수행 */
    FORCED_DISCONNECT,
    /** breakTime 시작 알림 */
    BREAK_TIME_START,
    /** breakTime 종료, 곧 다음 팬 입장 */
    BREAK_TIME_END,
    /** Keep-Alive 핑 */
    KEEP_ALIVE,

    CALL_END,
    TRANSCRIPT,
    EVENT_END
}