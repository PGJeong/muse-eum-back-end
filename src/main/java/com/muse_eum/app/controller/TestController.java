package com.muse_eum.app.controller;

import com.muse_eum.app.common.redis.dto.FanStatusDto;
import com.muse_eum.app.common.redis.service.FanStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Please explain the class!!
 *
 * @author : jonghoon
 * @fileName : TestController
 * @since : 2/5/24
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/test")
public class TestController {
    private final FanStatusService fanStatusService;

    @GetMapping("/hello")
    public ResponseEntity<Object> testApi() {
        String result = "API 통신에 성공하였습니다.";
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
/**
 * Redis 테스트 용 
 */
//    @PostMapping("/redis/test-1/{fanUuid}")
//    public ResponseEntity<Object> testRedisApi(@PathVariable String fanUuid) {
//        FanStatusDto fanDto = FanStatusDto.builder()
//                .currentArtistName("태희")
//                .remainingFans(50)
//                .nextArtistName("유진")
//                .currentStatus("IN_SESSION")
//                .currentMeetingSession("qer")
//                .build();
//        fanStatusService.updateFanStatus(fanUuid, fanDto);
//        Map<Object, Object> result =  fanStatusService.getFanStatus(fanUuid);
//        return new ResponseEntity<>(result, HttpStatus.OK);
//    }
//
//    @DeleteMapping("/redis/test-1/{fanUuid}")
//    public ResponseEntity<Object> testRedis1Api(@PathVariable String fanUuid) {
//        fanStatusService.deleteFanStatus(fanUuid);
//        Map<Object, Object> result =  fanStatusService.getFanStatus(fanUuid);
//        return new ResponseEntity<>(result, HttpStatus.OK);
//    }
}