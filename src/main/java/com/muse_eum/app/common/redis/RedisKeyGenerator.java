package com.muse_eum.app.common.redis;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RedisKeyGenerator {
    private RedisKeyGenerator() {
    }

    private static final String CHAT_SESSION_PREFIX = "chat_session";
    private static final String VIDEO_SESSION_PREFIX = "video_session";
    private static final String VIDEO_SESSION_ID_LIST_PREFIX = "video_session_id_list";
    private static final String AUTH_VERIFIED_PREFIX = "auth_verified";
    private static final String WAITINGROOM_QUEUE_PREFIX = "waiting_room_queue";
    private static final String MEETINGROOM_QUEUE_PREFIX = "meeting_room_queue";
    private static final String MEETINGROOM_ENTERED_FAN_PREFIX = "meeting_room_entered_fan";
    private static final String FAN_STATUS_PREFIX = "fan_status";
    private static final String WAITINGROOM_SESSION_PREFIX = "waiting_room_session";
    private static final String STT_PREFIX = "stt";

    private static final String VIDEO_RECORDING_ID_PREFIX = "video_session_recording";

    private static final String VIDEO_RECORDING_LIST_PREFIX = "video_recording_list";
    private static final String LANE_PREFIX = "meeting_rooms_lane";
    private static final String FAN_RECORDINGS_PREFIX = "fan-recordings";

    // 채팅 세션 관리를 위한 Redis 키 생성. (Hash)
    // 패턴: chat_session:{eventId}:{roomId}
    public static String generateChatSessionKey(Long eventId, Long roomId) {
        return new StringBuilder(CHAT_SESSION_PREFIX)
                .append("-").append(eventId)
                .append("-").append(roomId)
                .toString();
    }

    // 영상 통화 세션 관리를 위한 Redis 키를 생성합니다. (Hash)
    // 패턴: video_session:{eventId}:{artistUuid}:{fanUuid}
    public static String generateVideoSessionKey(Long eventId, String artistUuid) {
        return new StringBuilder(VIDEO_SESSION_PREFIX)
                .append("-").append(eventId)
                .append("-").append(artistUuid)
                .toString();
    }

    public static String generateVideoSessionIdListKey(Long eventId) {
        return new StringBuilder(VIDEO_SESSION_ID_LIST_PREFIX)
                .append("-").append(eventId)
                .toString();
    }

    // 행사 본인 인증 결과 관리를 위한 Redis 키를 생성합니다. (Boolean)
    // 패턴: auth_verified:{eventId}:{fanUuid}
    public static String generateAuthVerifiedKey(Long eventId, String fanUuid) {
        return new StringBuilder(AUTH_VERIFIED_PREFIX)
                .append("-").append(eventId)
                .append("-").append(fanUuid)
                .toString();

    }

    // 영상 통화 입장 전 대기실 큐 관리를 위한 Redis 키를 생성합니다. (SortedSet)
    // 패턴: waiting_room_queue:{eventId}
    public static String generateWaitingRoomQueueKey(Long eventId) {
        return new StringBuilder(WAITINGROOM_QUEUE_PREFIX)
                .append("-").append(eventId)
                .toString();
    }

    // 아티스트 세션 입장 대기 큐를 위한 Redis 키를 생성합니다. (List)
    // 패턴: meeting_room_queue:{eventId}:{artistUuid}
    public static String generateMeetingRoomQueueKey(Long eventId, String artistUuid) {
        return new StringBuilder(MEETINGROOM_QUEUE_PREFIX)
                .append("-").append(eventId)
                .append("-").append(artistUuid)
                .toString();
    }

    // 아티스트 세션에 입장 중인 팬 관리를 위한 Redis 키를 생성합니다. (Hash)
    // 패턴: meeting_room_entered_fan:{eventId}:{artistUuid}
    public static String generateMeetingRoomEnteredFanKey(Long eventId, String artistUuid) {
        return new StringBuilder(MEETINGROOM_ENTERED_FAN_PREFIX)
                .append("-").append(eventId)
                .append("-").append(artistUuid)
                .toString();
    }

    // 팬 행사 참여 상태 관리를 위한 Redis 키를 생성합니다. (Hash)
    public static String generateFanStatusKey(String fanId) {
        return new StringBuilder(FAN_STATUS_PREFIX)
                .append("-").append(fanId)
                .toString();
    }

    // 대기실 세션 관리 redis 키 생성
    public static String generateWaitingRoomSessionKey(Long eventId) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return new StringBuilder(WAITINGROOM_SESSION_PREFIX)
                .append("-").append(eventId)
                .append("-").append(date)
                .toString();
    }

    //stt 키
    public static String generateSttKey(Long eventId, String artistUuid, String fanUuid) {
        return new StringBuilder(STT_PREFIX)
                .append("-").append(eventId)
                .append("-").append(artistUuid)
                .append("-").append(fanUuid)
                .toString();
    }

    public static String generateVideoSessionRecordingKey(String sessionId) {
        return new StringBuilder(VIDEO_RECORDING_ID_PREFIX)
                .append("_").append(sessionId)
                .append("_").append(System.currentTimeMillis())
                .toString();
    }

    public static String generateVideoRecordingListKey(Long eventId, String fanUuid){
        return new StringBuilder(VIDEO_RECORDING_LIST_PREFIX)
                .append("_").append(eventId)
                .append("_").append(fanUuid)
                .toString();
    }

    public static String generateLaneKey(Long eventId){
        return new StringBuilder(LANE_PREFIX)
                .append("_").append(eventId)
                .toString();
    }

    public static String generateFanRecordingsKey(Long eventId, String fanUuid) {
        return new StringBuilder(FAN_RECORDINGS_PREFIX)
                .append(":").append(eventId)
                .append(":").append(fanUuid)
                .toString();
    }
}
