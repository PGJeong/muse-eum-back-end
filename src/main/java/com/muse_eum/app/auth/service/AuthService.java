package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.dto.in.ArtistSignupRequestDto;
import com.muse_eum.app.auth.dto.in.ChangePasswordRequestDto;
import com.muse_eum.app.auth.dto.in.FanSignupRequestDto;
import com.muse_eum.app.auth.dto.in.LoginRequestDto;
import com.muse_eum.app.auth.dto.in.ManagerSignupRequestDto;
import com.muse_eum.app.auth.dto.in.UpdateArtistAccountRequestDto;
import com.muse_eum.app.auth.dto.in.UpdateFanAccountRequestDto;
import com.muse_eum.app.auth.dto.in.UpdateManagerAccountRequestDto;
import com.muse_eum.app.auth.dto.out.ArtistInfoDto;
import com.muse_eum.app.auth.dto.out.ArtistListResponseDto;
import com.muse_eum.app.auth.dto.out.LoginResponseDto;
import com.muse_eum.app.auth.dto.out.SignupResponseDto;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface AuthService {
    // 통합 로그인
    LoginResponseDto login(LoginRequestDto request);

    // 통합 로그아웃
    void logout(String refreshToken);

    // access token 재발급
    LoginResponseDto refresh(String refreshToken);

    // 팬 회원가입
    SignupResponseDto fanSignup(FanSignupRequestDto request);

    // 매니저 회원가입
    SignupResponseDto managerSignup(ManagerSignupRequestDto request);

    // 아티스트 계정생성
    SignupResponseDto artistSignup(ArtistSignupRequestDto request, String managerUuid);

    // 회원탈퇴 (팬, 매니저)
    void deleteAccount(String uuid);

    // 계정삭제(아티스트)
    void deleteArtistAccount(String managerUuid, String artistUuid);

    // 회원정보 조회(공용)
    Object inquiryAccount(String uuid);

    // 회원정보 수정(팬)
    void updateFanAccount(String uuid, UpdateFanAccountRequestDto request);

    // 회원정보 수정(매니저)
    void updateManagerAccount(String uuid, UpdateManagerAccountRequestDto request);

    // 회원정보 수정(아티스트)
    void updateArtistAccount(CustomUserDetails userDetails, String artistUuid, UpdateArtistAccountRequestDto request);

    // 비밀번호 변경
    void changePassword(String uuid, ChangePasswordRequestDto request);

    // 아티스트 목록조회(매니저 관리용)
    ArtistListResponseDto inquiryArtists4manager(String managerUuid);

    // 아티스트 목록조회(행사 관리용)
    List<ArtistInfoDto> inquiryArtists4event(List<String> artistUuids);

    // 이메일 중복확인
    boolean checkEmailDuplicate(String email);

    // 그룹명 중복확인
    boolean checkGroupNameDuplicate(String groupName);

    // 닉네임 중복확인
    boolean checkNicknameDuplicate(String nickname);

    // UUID로 성명 조회
    String inquiryName(String uuid);

    // 그룹 프로필 이미지 조회
    String inquiryGroupProfileImg(String managerUuid);

    // 아티스트 프로필이미지 S3 저장 (개발용 API)
    String saveArtistProfileImg(MultipartFile profileImg);
}
