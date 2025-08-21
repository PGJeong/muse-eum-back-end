package com.muse_eum.app.auth.controller;

import com.muse_eum.app.auth.dto.in.ArtistSignupRequestDto;
import com.muse_eum.app.auth.dto.in.ChangePasswordRequestDto;
import com.muse_eum.app.auth.dto.in.EmailRequestDto;
import com.muse_eum.app.auth.dto.in.EmailVerificationRequestDto;
import com.muse_eum.app.auth.dto.in.FanSignupRequestDto;
import com.muse_eum.app.auth.dto.in.LoginRequestDto;
import com.muse_eum.app.auth.dto.in.ManagerSignupRequestDto;
import com.muse_eum.app.auth.dto.in.UpdateArtistAccountRequestDto;
import com.muse_eum.app.auth.dto.in.UpdateFanAccountRequestDto;
import com.muse_eum.app.auth.dto.in.UpdateManagerAccountRequestDto;
import com.muse_eum.app.auth.dto.out.ArtistListResponseDto;
import com.muse_eum.app.auth.dto.out.LoginResponseDto;
import com.muse_eum.app.auth.dto.out.SignupResponseDto;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.service.AuthService;
import com.muse_eum.app.auth.service.EmailVerificationService;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    @Value("${jwt.refresh-expire-time}")
    private long refreshTokenValidityInMilliseconds;

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/login")
    @Operation(summary = "통합 로그인")
    public ResponseEntity<BaseResponse<LoginResponseDto>> login(@RequestBody LoginRequestDto request) {
        LoginResponseDto loginResponse = authService.login(request);

        // refreshToken을 HttpOnly 쿠키로 설정
        ResponseCookie refreshTokenCookie =
                ResponseCookie.from("refreshToken", loginResponse.getRefreshToken()) // name, value
                        .httpOnly(true) // JavaScript에서 접근 불가, XSS 공격 방어
                        .secure(true) // HTTPS 환경에서만
                        .path("/") // 쿠키가 전송(클라이언트 -> 서버)되는 요청 경로 범위, "/"면 모든 경로
                        .maxAge(refreshTokenValidityInMilliseconds / 1000) // 쿠키 유효 기간
                        .build();

        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(new BaseResponse<>(loginResponse));
    }

    @PostMapping("/logout")
    @Operation(summary = "통합 로그아웃")
    @PreAuthorize("hasAnyRole('FAN', 'MANAGER', 'ARTIST')")
    public ResponseEntity<BaseResponse<Void>> logout(@CookieValue(value = "refreshToken") String refreshToken) {
        if (refreshToken == null) {
            throw new BaseException(BaseResponseStatus.TOKEN_NOT_VALID);
        }

        authService.logout(refreshToken);

        // 쿠키 무효화
        ResponseCookie invalidCookie =
                ResponseCookie.from("refreshToken", "")
                        .httpOnly(true)
                        .secure(true)
                        .path("/")
                        .maxAge(0) // 삭제
                        .build();

        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE, invalidCookie.toString())
                .body(new BaseResponse<>());
    }

    @PostMapping("/refresh")
    @Operation(summary = "access token 재발급")
    @PreAuthorize("hasAnyRole('FAN', 'MANAGER', 'ARTIST')")
    public ResponseEntity<BaseResponse<LoginResponseDto>> refresh(
            @CookieValue(value = "refreshToken") String refreshToken) {
        if (refreshToken == null) {
            throw new BaseException(BaseResponseStatus.TOKEN_NOT_VALID);
        }

        LoginResponseDto loginResponse = authService.refresh(refreshToken);

        // 재발급 한 refreshToken을 HttpOnly 쿠키로 설정(갱신)
        ResponseCookie newRefreshTokenCookie =
                ResponseCookie.from("refreshToken", loginResponse.getRefreshToken()) // name, value
                        .httpOnly(true) // JavaScript에서 접근 불가, XSS 공격 방어
                        .secure(true) // HTTPS 환경에서만
                        .path("/") // 쿠키가 전송되는 요청 경로 범위, "/"면 모든 경로
                        .maxAge(refreshTokenValidityInMilliseconds / 1000) // 쿠키 유효 기간
                        .build();

        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE, newRefreshTokenCookie.toString())
                .body(new BaseResponse<>(loginResponse));
    }

    @PostMapping("/verify/email/send-code")
    @Operation(summary = "이메일 인증코드 발송")
    public BaseResponse<Void> sendVerificationCode(@RequestBody EmailRequestDto request) {
        emailVerificationService.sendVerificationCode(request.getEmail());

        return new BaseResponse<>();
    }

    @PostMapping("/verify/email/check-code")
    @Operation(summary = "이메일 인증코드 검증")
    public BaseResponse<Void> verifyCode(@RequestBody EmailVerificationRequestDto request) {
        emailVerificationService.verifyCode(request.getEmail(), request.getCode());

        return new BaseResponse<>();
    }

    @PostMapping("/signup/fan")
    @Operation(summary = "회원가입(팬)")
    public BaseResponse<SignupResponseDto> fanSignup(@RequestBody FanSignupRequestDto request) {
        SignupResponseDto signupResponse = authService.fanSignup(request);

        return new BaseResponse<>(signupResponse);
    }

    @PostMapping(value = "/signup/manager", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "회원가입(매니저)")
    public BaseResponse<SignupResponseDto> managerSignup(
            @RequestPart("name") String name,
            @RequestPart("email") String email,
            @RequestPart("password") String password,
            @RequestPart("agencyName") String agencyName,
            @RequestPart("groupName") String groupName,
            @RequestPart(value = "profileImg", required = false) MultipartFile profileImg
    ) {
        ManagerSignupRequestDto request = new ManagerSignupRequestDto(name, email, password, agencyName, groupName,
                profileImg);
        SignupResponseDto signupResponse = authService.managerSignup(request);

        return new BaseResponse<>(signupResponse);
    }

    @DeleteMapping("/user")
    @Operation(summary = "회원탈퇴(팬, 매니저)")
    @PreAuthorize("hasAnyRole('FAN', 'MANAGER')")
    public BaseResponse<Void> deleteAccount(@AuthenticationPrincipal CustomUserDetails userDetails) {
        authService.deleteAccount(userDetails.getUuid());

        return new BaseResponse<>();
    }

    @PostMapping(value = "/artist-manage/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "아티스트 계정생성")
    @PreAuthorize("hasRole('MANAGER')")
    public BaseResponse<SignupResponseDto> artistSignup(
            @RequestPart("name") String name,
            @RequestPart("email") String email,
            @RequestPart(value = "profileImg", required = false) MultipartFile profileImg,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ArtistSignupRequestDto request = new ArtistSignupRequestDto(name, email, profileImg);
        SignupResponseDto signupResponse = authService.artistSignup(request, userDetails.getUuid());

        return new BaseResponse<>(signupResponse);
    }

    @DeleteMapping("/artist-manage/delete/{artistUuid}")
    @Operation(summary = "아티스트 계정삭제")
    @PreAuthorize("hasRole('MANAGER')")
    public BaseResponse<Void> deleteArtistAccount(@PathVariable String artistUuid,
                                                  @AuthenticationPrincipal CustomUserDetails userDetails) {
        authService.deleteArtistAccount(userDetails.getUuid(), artistUuid);

        return new BaseResponse<>();
    }

    @PutMapping(value = "/artist-manage/update/{artistUuid}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "아티스트 계정수정")
    @PreAuthorize("hasRole('MANAGER')")
    public BaseResponse<Void> updateArtistAccount(@PathVariable String artistUuid,
                                                  @RequestPart(value = "name", required = false) String name,
                                                  @RequestPart(value = "profileImg", required = false) MultipartFile profileImg,
                                                  @AuthenticationPrincipal CustomUserDetails userDetails) {
        UpdateArtistAccountRequestDto request = new UpdateArtistAccountRequestDto(name, profileImg);
        authService.updateArtistAccount(userDetails, artistUuid, request);

        return new BaseResponse<>();
    }

    @GetMapping("/artist-manage/artist-list")
    @Operation(summary = "아티스트 목록조회")
    @PreAuthorize("hasRole('MANAGER')")
    public BaseResponse<ArtistListResponseDto> inquiryArtists(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ArtistListResponseDto artistListResponse = authService.inquiryArtists4manager(userDetails.getUuid());

        return new BaseResponse<>(artistListResponse);
    }

    @GetMapping("/user")
    @Operation(summary = "회원정보 조회(공용)")
    @PreAuthorize("hasAnyRole('FAN', 'MANAGER', 'ARTIST')")
    public BaseResponse<Object> inquiryAccount(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Object userInfo = authService.inquiryAccount(userDetails.getUuid());

        return new BaseResponse<>(userInfo);
    }

    @PutMapping(value = "/user/fan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "회원정보 수정(팬)")
    @PreAuthorize("hasRole('FAN')")
    public BaseResponse<Void> updateFanAccount(@RequestPart(value = "nickname", required = false) String nickname,
                                               @RequestPart(value = "language", required = false) String language,
                                               @RequestPart(value = "phone", required = false) String phone,
                                               @AuthenticationPrincipal CustomUserDetails userDetails) {
        UpdateFanAccountRequestDto request = new UpdateFanAccountRequestDto(nickname, language, phone);
        authService.updateFanAccount(userDetails.getUuid(), request);

        return new BaseResponse<>();
    }

    @PutMapping(value = "/user/manager", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "회원정보 수정(매니저)")
    @PreAuthorize("hasRole('MANAGER')")
    public BaseResponse<Void> updateManagerAccount(
            @RequestPart(value = "agencyName", required = false) String agencyName,
            @RequestPart(value = "groupName", required = false) String groupName,
            @RequestPart(value = "profileImg", required = false) MultipartFile profileImg,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        UpdateManagerAccountRequestDto request = new UpdateManagerAccountRequestDto(agencyName, groupName, profileImg);
        authService.updateManagerAccount(userDetails.getUuid(), request);

        return new BaseResponse<>();
    }

    @PutMapping(value = "/user/artist", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "회원정보 수정(아티스트)")
    @PreAuthorize("hasRole('ARTIST')")
    public BaseResponse<Void> updateArtistAccount(@RequestPart(value = "name", required = false) String name,
                                                  @RequestPart(value = "profileImg", required = false) MultipartFile profileImg,
                                                  @AuthenticationPrincipal CustomUserDetails userDetails) {
        UpdateArtistAccountRequestDto request = new UpdateArtistAccountRequestDto(name, profileImg);
        authService.updateArtistAccount(userDetails, userDetails.getUuid(), request);

        return new BaseResponse<>();
    }

    @PutMapping("/user/password")
    @Operation(summary = "비밀번호 변경")
    @PreAuthorize("hasAnyRole('FAN', 'MANAGER', 'ARTIST')")
    public BaseResponse<Void> changePassword(@RequestBody ChangePasswordRequestDto request,
                                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        authService.changePassword(userDetails.getUuid(), request);

        return new BaseResponse<>();
    }

    @GetMapping("/check-duplicate/email")
    @Operation(summary = "이메일 중복확인")
    public BaseResponse<Void> checkEmailDuplicate(@RequestParam String email) {
        if (authService.checkEmailDuplicate(email)) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_USER);
        }

        return new BaseResponse<>();
    }

    @GetMapping("/check-duplicate/group-name")
    @Operation(summary = "그룹명 중복확인")
    public BaseResponse<Void> checkGroupNameDuplicate(@RequestParam String groupName) {
        if (authService.checkGroupNameDuplicate(groupName)) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_GROUP);
        }

        return new BaseResponse<>();
    }

    @GetMapping("/check-duplicate/nickname")
    @Operation(summary = "닉네임 중복확인")
    public BaseResponse<Void> checkNicknameDuplicate(@RequestParam String nickname) {
        if (authService.checkNicknameDuplicate(nickname)) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_NICKNAME);
        }

        return new BaseResponse<>();
    }

    @GetMapping("/get-name")
    @Operation(summary = "UUID로 성명 조회")
    public BaseResponse<String> inquiryName(@RequestParam String uuid) {
        String name = authService.inquiryName(uuid);

        return new BaseResponse<>(name);
    }

    @PostMapping(value = "/temp/save-profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "아티스트 프로필이미지 S3 저장 (개발용 API)")
    public BaseResponse<String> saveArtistProfileImg(
            @RequestPart(value = "profileImg", required = false) MultipartFile profileImg
    ) {
        String profileImgUrl = authService.saveArtistProfileImg(profileImg);

        return new BaseResponse<>(profileImgUrl);
    }
}
