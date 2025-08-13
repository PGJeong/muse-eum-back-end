package com.muse_eum.app.common.redis.service;

import java.util.List;

public interface ArtistLanesService {
    void initLanes(long eventId, int n);              // ""로 N칸 채우기
    List<String> getLanes(long eventId);              // LRANGE 0 -1
    void replaceLanes(long eventId, List<String> next); // MULTI 또는 DEL+RPUSH
    boolean areAllLanesEmpty(long eventId);           // 모두 "" 인지
    void deleteLanes(long eventId);
}
