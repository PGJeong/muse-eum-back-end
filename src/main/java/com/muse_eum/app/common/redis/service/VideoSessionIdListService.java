package com.muse_eum.app.common.redis.service;

import java.util.List;

public interface VideoSessionIdListService {
    void addKeyToList(Long eventId, String VideoSessionId);
    String getVideoSessionKeyInList(Long eventId, Integer index);
    String getFirstVideoSessionKey(Long eventId);

    int getIdxByVideoSessionKey(String listKey, String sessionKey);
    String getVideoSessionKeyByIdx(String listKey, int index);
    Boolean deleteVideoSessionIdList(Long eventId, Integer index);
    List<String> getVideoSessionIdList(Long eventId);
    Boolean deleteVideoSessionIdListAll(Long eventId);
}
