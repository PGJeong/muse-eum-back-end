package com.muse_eum.app.room.service;

import io.openvidu.java.client.OpenViduHttpException;
import io.openvidu.java.client.OpenViduJavaClientException;

import java.util.Map;

public interface OpenViduService {
    public void initializeSession (Map<String, Object> params)
            throws OpenViduJavaClientException, OpenViduHttpException;
}
