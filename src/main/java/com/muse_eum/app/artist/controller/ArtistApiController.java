package com.muse_eum.app.artist.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/artists")
public class ArtistApiController {

    @Operation(summary = "아티스트 목록 조회(매니저)")
    @GetMapping
    public BaseResponse<?> searchArtists(@AuthenticationPrincipal UserDetails user) {
        String artistList = """
                {
                  "status": "SUCCESS",
                  "message": "아티스트 목록 조회 성공",
                  "data": {
                	  "agency_name": "싸피엔터테인먼트",
                    "group_name": "태희와 아이들",
                    "content": [
                      {
                        "uuid": "a1b2c3d4-5678-90ab-cdef-1234567890ab",
                        "name": "태희",
                        "email": "email@example.com",
                        "profile_img": "https://image.ssafy.com/artist/1.jpg"
                      },
                      {
                        "uuid": "b1c2d3e4-6789-01bc-defa-2345678901bc",
                        "name": "가람",
                        "email": "email@example.com",
                        "profile_img": "https://image.ssafy.com/artist/2.jpg"
                      },
                      {
                        "uuid": "b1c2d3e4-6789-01bc-defa-2345678901bc",
                        "name": "유진",
                        "email": "email@example.com",
                        "profile_img": "https://image.ssafy.com/artist/3.jpg"
                      }
                    ]
                  }
                }
                """;
        return new BaseResponse<>();
    }

    @Operation(summary = "아티스트 계정 생성(매니저)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registArtist(
            @RequestPart String name,
            @RequestPart String email,
            @RequestPart MultipartFile profileImg,
            @AuthenticationPrincipal UserDetails user
    ) {
        String answer = """
                {
                  "status": "SUCCESS",
                  "message": "아티스트 계정 생성 성공",
                  "data": {
                    "uuid": "5a7f23de-3b3a-487a-bd5c-1234567890ab",
                	  "name": "이태희",
                	  "email": "taehee@ssafy.com",
                	  "profile_img": "https://image.ssafy.com/artists/1.jpg",
                    "password": "asdf1234"
                  }
                }
                """;
        return new BaseResponse<>();
    }

    @Operation(summary = "아티스트 계정 삭제(매니저)")
    @DeleteMapping("/{artistUUID}")
    public BaseResponse<?> deleteArtist(@PathVariable String artistUUID, @AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>();
    }

    @Operation(summary = "아티스트 계정 정보 수정(매니저)")
    @PutMapping(value = "/{artistUUID}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> updateArtistProfile(
            @PathVariable String artistUUID,
            @RequestPart String name,
            @RequestPart String email,
            @RequestPart MultipartFile profileImg,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>();
    }


}
