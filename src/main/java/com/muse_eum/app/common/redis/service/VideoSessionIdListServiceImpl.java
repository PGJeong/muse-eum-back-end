package com.muse_eum.app.common.redis.service;


import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoSessionIdListServiceImpl implements VideoSessionIdListService{
    private final RedisHandler redisHandler;

    @Override
    public void addKeyToList(Long eventId, String VideoSessionId) {
        String key = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);
        redisHandler.rightPushList(key, VideoSessionId);
        log.info("비디오 세션 ID 추가 성공: eventId={}, videoSessionId={}", eventId, VideoSessionId);
    }

    @Override
    public String getVideoSessionKeyInList(Long eventId, Integer index) {
        String key = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);
        List<Object> elements = redisHandler.getListRange(key, index, index);

        if (elements != null && !elements.isEmpty()) {
            String videoSessionId = (String) elements.get(0);
            log.info("비디오 세션 키 조회 성공: eventId={}, index={}, videoSessionId={}",
                    eventId, index, videoSessionId);
            return videoSessionId;
        }

        log.warn("비디오 세션 키 조회 실패: eventId={}, index={} - 해당 인덱스에 데이터 없음", eventId, index);
        return null;
    }

    @Override
    public String getFirstVideoSessionKey(Long eventId) {
        String key = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);
        Object firstElement = redisHandler.getListFirstElement(key);

        if (firstElement != null) {
            String videoSessionId = (String) firstElement;
            log.info("첫 번째 비디오 세션 키 조회 성공: eventId={}, videoSessionId={}", eventId, videoSessionId);
            return videoSessionId;
        }

        log.warn("첫 번째 비디오 세션 키 조회 실패: eventId={} - 리스트가 비어있음", eventId);
        return null;
    }

    @Override
    public int getIdxByVideoSessionKey(String listKey, String sessionKey) {
        List<Object> videoSessionList = redisHandler.getList(listKey);
        // Object → String 으로 캐스팅 후 비교
        for (int i = 0; i < videoSessionList.size(); i++) {
            if (sessionKey.equals(String.valueOf(videoSessionList.get(i)))) {
                return i;
            }
        }
        return -1; // 못 찾았을 경우
    }

    @Override
    public String getVideoSessionKeyByIdx(String listKey, int index) {
        List<Object> list = redisHandler.getListRange(listKey, index, index);

        if (list != null && !list.isEmpty()) {
            String videoSessionId = (String) list.get(0);
            log.info("비디오 세션 키 조회 성공 (by index): listKey={}, index={}, videoSessionId={}",
                    listKey, index, videoSessionId);
            return videoSessionId;
        }

        log.warn("비디오 세션 키 조회 실패 (by index): listKey={}, index={} - 리스트에 없음", listKey, index);
        return null;
    }

    @Override
    public Boolean deleteVideoSessionIdList(Long eventId, Integer index) {
        String key = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);

        // 먼저 해당 인덱스의 값을 조회
        String videoSessionId = getVideoSessionKeyInList(eventId, index);
        if (videoSessionId == null) {
            log.warn("삭제할 비디오 세션 ID가 존재하지 않음: eventId={}, index={}", eventId, index);
            return false;
        }

        // 해당 값을 리스트에서 제거 (첫 번째로 일치하는 것만 제거)
        Long removedCount = redisHandler.removeListElement(key, 1, videoSessionId);

        if (removedCount != null && removedCount > 0) {
            log.info("비디오 세션 ID 삭제 성공: eventId={}, index={}, videoSessionId={}",
                    eventId, index, videoSessionId);
            return true;
        } else {
            log.warn("비디오 세션 ID 삭제 실패: eventId={}, index={}, videoSessionId={}",
                    eventId, index, videoSessionId);
            return false;
        }
    }

    @Override
    public List<String> getVideoSessionIdList(Long eventId) {
        String key = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);
        List<Object> raw = redisHandler.getList(key);         // 전체 리스트 조회

        if (raw == null || raw.isEmpty()) {
            log.warn("비디오 세션 ID 리스트가 비어있음: eventId={}", eventId);
            return List.of();                                 // 빈 리스트 반환
        }

        // Object → String 캐스팅
        List<String> sessionIds = raw.stream()
                .map(String::valueOf)
                .toList();

        log.info("비디오 세션 ID 리스트 조회 성공: eventId={}, size={}", eventId, sessionIds.size());
        return sessionIds;
    }

    @Override
    public Boolean deleteVideoSessionIdListAll(Long eventId) {
        String key = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);

        try {
            Boolean deleted = redisHandler.delete(key);

            if (deleted != null && deleted) {
                log.info("비디오 세션 ID 리스트 전체 삭제 성공: eventId={}", eventId);
                return true;
            } else {
                log.warn("비디오 세션 ID 리스트 전체 삭제 실패: eventId={} - 키가 존재하지 않거나 삭제 실패", eventId);
                return false;
            }
        } catch (Exception e) {
            log.error("비디오 세션 ID 리스트 전체 삭제 중 오류 발생: eventId={}, error={}", eventId, e.getMessage(), e);
            return false;
        }
    }


}
