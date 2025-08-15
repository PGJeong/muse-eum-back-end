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
import com.muse_eum.app.auth.dto.out.ArtistUserInfoResponseDto;
import com.muse_eum.app.auth.dto.out.FanUserInfoResponseDto;
import com.muse_eum.app.auth.dto.out.LoginResponseDto;
import com.muse_eum.app.auth.dto.out.ManagerUserInfoResponseDto;
import com.muse_eum.app.auth.dto.out.SignupResponseDto;
import com.muse_eum.app.auth.entity.RefreshToken;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.jwt.JwtTokenProvider;
import com.muse_eum.app.auth.repository.ArtistProfileRepository;
import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.ManagerProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.auth.utils.NicknameGenerator;
import com.muse_eum.app.auth.utils.PasswordGenerator;
import com.muse_eum.app.common.domain.ArtistProfile;
import com.muse_eum.app.common.domain.FanProfile;
import com.muse_eum.app.common.domain.ManagerProfile;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.Provider;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.photobook.service.S3Uploader;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final S3Uploader s3Uploader;
    private final RedisTemplate<String, Object> redisTemplate;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final FanProfileRepository fanProfileRepository;
    private final ManagerProfileRepository managerProfileRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final RefreshTokenService refreshTokenService;
    private final EmailVerificationService emailVerificationService;

    private static final String IMAGE_UPLOAD_DIR = "profile/image";

    // 통합 로그인
    @Override
    public LoginResponseDto login(LoginRequestDto request) {
        // 1. 사용자 이메일로 DB에서 조회
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.FAILED_TO_LOGIN));

        // 2. 비밀번호 검증
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BaseException(BaseResponseStatus.FAILED_TO_LOGIN);
        }

        // 3. Access Token 발급
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUuid(), user.getType());

        // 4. Refresh Token 발급
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUuid());

        // 5. Refresh Token DB에 저장
        refreshTokenService.saveRefreshToken(user.getUuid(), refreshToken);

        // 6. LoginResponse 생성 후 반환
        return LoginResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    // 통합 로그아웃
    @Override
    public void logout(String refreshToken) {
        // 1. token 유효성 검사
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BaseException(BaseResponseStatus.TOKEN_NOT_VALID);
        }

        // 2. UUID 추출
        String userUuid = jwtTokenProvider.getClaims(refreshToken).get("uuid", String.class);

        // 3. 저장된 refresh token 삭제
        refreshTokenService.deleteRefreshToken(userUuid);
    }

    // access token 재발급
    @Override
    public LoginResponseDto refresh(String refreshToken) {
        // 1. token 유효성 검사
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BaseException(BaseResponseStatus.TOKEN_NOT_VALID);
        }

        // 2. UUID 추출
        String userUuid = jwtTokenProvider.getClaims(refreshToken).get("uuid", String.class);

        // 3. 저장된 refresh token 조회 및 비교
        RefreshToken stored = refreshTokenService.inquiryRefreshToken(userUuid);

        if (!stored.getToken().equals(refreshToken)) {
            throw new BaseException(BaseResponseStatus.TOKEN_NOT_VALID);
        }

        // 4. 사용자 조회
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        // 5. access token 재발급
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getUuid(), user.getType());

        // 6. refresh token 재발급
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getUuid());

        // 7. refresh token DB 갱신
        refreshTokenService.saveRefreshToken(user.getUuid(), newRefreshToken);

        // 8. LoginResponse 생성 후 반환
        return LoginResponseDto.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    // 팬 회원가입
    @Override
    @Transactional
    public SignupResponseDto fanSignup(FanSignupRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_USER);
        }

        // 계정 등록 전 이메일 인증여부 검증
        String verified = (String) redisTemplate.opsForValue().get("email_verified:" + request.getEmail());

        if (!"true".equals(verified)) {
            throw new BaseException(BaseResponseStatus.EMAIL_NOT_VERIFIED);
        }

        // UUID 생성
        String uuid = UUID.randomUUID().toString();

        // 닉네임 생성
        String nickname = NicknameGenerator.generateUniqueNickname();

        while (fanProfileRepository.existsByNickname(nickname)) {
            nickname = NicknameGenerator.generateUniqueNickname();
        }

        // User Entity 생성 및 저장
        User user = User.builder()
                .uuid(uuid)
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .type(UserType.FAN)
                .provider(Provider.NONE)
                .build();

        userRepository.save(user);

        // FanProfile Entity 생성 및 저장
        FanProfile fanProfile = FanProfile.builder()
                .uuid(uuid)
                .nickname(nickname)
                .language(request.getLanguage())
                .phone(request.getPhone())
                .birthDate(request.getBirthDate())
                .build();

        fanProfileRepository.save(fanProfile);

        // 회원가입 후 인증상태 삭제
        redisTemplate.delete("email_verified:" + request.getEmail());

        return SignupResponseDto.builder().uuid(uuid).build();
    }

    // 매니저 회원가입
    @Override
    @Transactional
    public SignupResponseDto managerSignup(ManagerSignupRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_USER);
        }

        // 계정 등록 전 이메일 인증여부 검증
        String verified = (String) redisTemplate.opsForValue().get("email_verified:" + request.getEmail());

        if (!"true".equals(verified)) {
            throw new BaseException(BaseResponseStatus.EMAIL_NOT_VERIFIED);
        }

        // UUID 생성
        String uuid = UUID.randomUUID().toString();

        // 프로필 이미지 S3 업로드 및 URL 받기
        String profileImgUrl;

        if (request.getProfileImg() != null && !request.getProfileImg().isEmpty()) {
            // 파일이 존재하면
            try {
                profileImgUrl = s3Uploader.upload(request.getProfileImg(), IMAGE_UPLOAD_DIR);
            } catch (IOException e) {
                throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
            }
        } else {
            // 파일이 없으면 기본 프로필 이미지 저장
            profileImgUrl = "https://museeum-bucket.s3.ap-northeast-2.amazonaws.com/photobooks/profile/image+(1).png";
        }

        // User Entity 생성 및 저장
        User user = User.builder()
                .uuid(uuid)
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .type(UserType.MANAGER)
                .provider(Provider.NONE)
                .build();

        userRepository.save(user);

        // ManagerProfile Entity 생성 및 저장
        ManagerProfile managerProfile = ManagerProfile.builder()
                .uuid(uuid)
                .agencyName(request.getAgencyName())
                .groupName(request.getGroupName())
                .profileImg(profileImgUrl)
                .build();

        managerProfileRepository.save(managerProfile);

        // 회원가입 후 인증상태 삭제
        redisTemplate.delete("email_verified:" + request.getEmail());

        return SignupResponseDto.builder().uuid(uuid).build();
    }

    // 아티스트 계정생성
    @Override
    @Transactional
    public SignupResponseDto artistSignup(ArtistSignupRequestDto request, String managerUuid) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_USER);
        }

        // UUID 생성
        String uuid = UUID.randomUUID().toString();

        // 프로필 이미지 S3 업로드 및 URL 받기
        String profileImgUrl;

        if (request.getProfileImg() != null && !request.getProfileImg().isEmpty()) {
            // 파일이 존재하면
            try {
                profileImgUrl = s3Uploader.upload(request.getProfileImg(), IMAGE_UPLOAD_DIR);
            } catch (IOException e) {
                throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
            }
        } else {
            // 파일이 없으면 기본 프로필 이미지 저장
            profileImgUrl = "https://museeum-bucket.s3.ap-northeast-2.amazonaws.com/photobooks/profile/image+(1).png";
        }

        // 비밀번호 생성
        String password = PasswordGenerator.generate();

        // User Entity 생성 및 저장
        User user = User.builder()
                .uuid(uuid)
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(password))
                .type(UserType.ARTIST)
                .provider(Provider.NONE)
                .build();

        userRepository.save(user);

        // ArtistProfile Entity 생성 및 저장
        ArtistProfile artistProfile = ArtistProfile.builder()
                .uuid(uuid)
                .managerUuid(managerUuid)
                .profileImg(profileImgUrl)
                .build();

        artistProfileRepository.save(artistProfile);

        // 비밀번호 이메일 전송
        emailVerificationService.sendPassword(user.getEmail(), password);

        return SignupResponseDto.builder().uuid(uuid).build();
    }

    // 회원탈퇴 (팬, 매니저)
    @Override
    @Transactional
    public void deleteAccount(String uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        switch (user.getType()) {
            case FAN -> {
                fanProfileRepository.deleteByUuid(uuid);
                userRepository.deleteByUuid(uuid);
            }
            case MANAGER -> {
                managerProfileRepository.deleteByUuid(uuid);
                userRepository.deleteByUuid(uuid);
            }
            default -> throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
    }

    // 계정삭제(아티스트)
    @Override
    @Transactional
    public void deleteArtistAccount(String managerUuid, String artistUuid) {
        ArtistProfile artist = artistProfileRepository.findByUuid(artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        // 아티스트가 해당 매니저의 소속이 아니면
        if (!artist.getManagerUuid().equals(managerUuid)) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }

//        오류: 항상 자식(참조하는 엔티티)을 먼저 삭제한 후 부모(참조당하는 엔티티)를 삭제해야
//        userRepository.deleteByUuid(artistUuid);
//        artistProfileRepository.deleteByUuid(artistUuid);

        artistProfileRepository.deleteByUuid(artistUuid);
        userRepository.deleteByUuid(artistUuid);
    }

    // 회원정보 조회(공용)
    @Override
    @Transactional(readOnly = true)
    public Object inquiryAccount(String uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        Object info = null;

        switch (user.getType()) {
            case FAN -> {
                FanProfile fanProfile = fanProfileRepository.findByUuid(uuid)
                        .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

                info = new FanUserInfoResponseDto(
                        user.getName(),
                        user.getEmail(),
                        user.getType(),
                        user.getProvider(),
                        new FanUserInfoResponseDto.FanInfo(
                                fanProfile.getNickname(),
                                fanProfile.getLanguage(),
                                fanProfile.getPhone(),
                                fanProfile.getBirthDate()
                        )
                );
            }

            case MANAGER -> {
                ManagerProfile managerProfile = managerProfileRepository.findByUuid(uuid)
                        .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

                info = new ManagerUserInfoResponseDto(
                        user.getName(),
                        user.getEmail(),
                        user.getType(),
                        user.getProvider(),
                        new ManagerUserInfoResponseDto.ManagerInfo(
                                managerProfile.getAgencyName(),
                                managerProfile.getGroupName(),
                                managerProfile.getProfileImg()
                        )
                );
            }

            case ARTIST -> {
                ArtistProfile artistProfile = artistProfileRepository.findByUuid(uuid)
                        .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

                ManagerProfile managerProfile = managerProfileRepository.findByUuid(artistProfile.getManagerUuid())
                        .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

                info = new ArtistUserInfoResponseDto(
                        user.getName(),
                        user.getEmail(),
                        user.getType(),
                        user.getProvider(),
                        new ArtistUserInfoResponseDto.ArtistInfo(
                                artistProfile.getProfileImg()
                        ),
                        new ArtistUserInfoResponseDto.ManagerInfo(
                                managerProfile.getAgencyName(),
                                managerProfile.getGroupName(),
                                managerProfile.getProfileImg()
                        )
                );
            }
        }

        return info;
    }

    // 회원정보 수정(팬)
    @Override
    @Transactional
    public void updateFanAccount(String uuid, UpdateFanAccountRequestDto request) {
        // 영속 상태의 JPA 엔티티(영속성 컨텍스트)에서 setter를 호출하면, 별도로 save() 메서드를 호출하지 않아도 DB 변경 가능
        // @Transactional 필수

        FanProfile fanProfile = fanProfileRepository.findByUuid(uuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        if (request.getNickname() != null) {
            fanProfile.updateNickname(request.getNickname());
        }
        if (request.getLanguage() != null) {
            fanProfile.updateLanguage(request.getLanguage());
        }
        if (request.getPhone() != null) {
            fanProfile.updatePhone(request.getPhone());
        }
        // multipart/form-data에서 모든 필드는 String 또는 파일로 전송됨
        // 생년월일에서 LocalDate 타입 등 사용 시 오류 발생
    }

    // 회원정보 수정(매니저)
    @Override
    @Transactional
    public void updateManagerAccount(String uuid, UpdateManagerAccountRequestDto request) {
        // 영속 상태의 JPA 엔티티(영속성 컨텍스트)에서 setter를 호출하면, 별도로 save() 메서드를 호출하지 않아도 DB 변경 가능
        // @Transactional 필수

        ManagerProfile managerProfile = managerProfileRepository.findByUuid(uuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        if (request.getAgencyName() != null) {
            managerProfile.updateAgencyName(request.getAgencyName());
        }
        if (request.getGroupName() != null) {
            managerProfile.updateGroupName(request.getGroupName());
        }

        // 프로필 이미지 S3 업로드 및 URL 받기
        if (request.getProfileImg() != null && !request.getProfileImg().isEmpty()) {
            // 파일이 존재하면
            try {
                String profileImgUrl = s3Uploader.upload(request.getProfileImg(), IMAGE_UPLOAD_DIR);
                managerProfile.updateProfileImg(profileImgUrl);
            } catch (IOException e) {
                throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
            }
        }
    }

    // 회원정보 수정(아티스트)
    @Override
    @Transactional
    public void updateArtistAccount(CustomUserDetails userDetails, String artistUuid,
                                    UpdateArtistAccountRequestDto request) {
        // 영속 상태의 JPA 엔티티(영속성 컨텍스트)에서 setter를 호출하면, 별도로 save() 메서드를 호출하지 않아도 DB 변경 가능
        // @Transactional 필수

        User user = userRepository.findByUuid(artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        ArtistProfile artistProfile = artistProfileRepository.findByUuid(artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        // 아티스트 계정은 본인 또는 매니저만 가능
        // 매니저인 경우 소속 검증
        if (userDetails.getType() == UserType.MANAGER) {
            if (!artistProfile.getManagerUuid().equals(userDetails.getUuid())) {
                throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
            }
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            user.updateName(request.getName());
        }

        // 프로필 이미지 S3 업로드 및 URL 받기
        if (request.getProfileImg() != null && !request.getProfileImg().isEmpty()) {
            // 파일이 존재하면
            try {
                String profileImgUrl = s3Uploader.upload(request.getProfileImg(), IMAGE_UPLOAD_DIR);
                artistProfile.updateProfileImg(profileImgUrl);
            } catch (IOException e) {
                throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
            }
        }
    }

    // 비밀번호 변경
    @Override
    @Transactional
    public void changePassword(String uuid, ChangePasswordRequestDto request) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        // 현재 비밀번호가 틀린 경우
        // 오류: passwordEncoder.encode()는 암호화를 매번 다르게 하기 때문에, passwordEncoder.matches(rawPassword, encodedPassword)를 사용해야
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BaseException(BaseResponseStatus.PASSWORD_MATCH_FAILED);
        }

        // 영속 상태의 JPA 엔티티(영속성 컨텍스트)에서 setter를 호출하면, 별도로 save() 메서드를 호출하지 않아도 DB 변경 가능
        // @Transactional 필수
        user.updatePassword(passwordEncoder.encode(request.getNewPassword()));
    }

    // 아티스트 목록조회(매니저 관리용)
    @Override
    public ArtistListResponseDto inquiryArtists4manager(String managerUuid) {
        // 매니저 프로필 조회
        ManagerProfile managerProfile = managerProfileRepository.findByUuid(managerUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        // 해당 매니저의 아티스트 프로필 조회
        List<ArtistProfile> artistProfiles = artistProfileRepository.findAllByManagerUuid(managerUuid);

        List<ArtistInfoDto> artistDtoList = artistProfiles.stream()
                .map(artist -> {
                    // 아티스트 계정 정보 조회 (User)
                    User user = userRepository.findByUuid(artist.getUuid())
                            .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));
                    return ArtistInfoDto.builder()
                            .uuid(user.getUuid())
                            .name(user.getName())
                            .email(user.getEmail())
                            .profileImg(artist.getProfileImg())
                            .build();
                })
                .toList();

        // ArtistListResponseDto 객체 리턴
        return ArtistListResponseDto.builder()
                .agencyName(managerProfile.getAgencyName())
                .groupName(managerProfile.getGroupName())
                .content(artistDtoList)
                .build();
    }

    // 아티스트 목록조회(행사 관리용)
    public List<ArtistInfoDto> inquiryArtists4event(List<String> artistUuids) {
        if (artistUuids == null || artistUuids.isEmpty()) {
            return List.of();
        }

        List<ArtistProfile> profiles = artistProfileRepository.findByUuidIn(artistUuids);

        return profiles.stream()
                .map(artist -> {
                    User user = userRepository.findByUuid(artist.getUuid())
                            .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));
                    return ArtistInfoDto.builder()
                            .uuid(user.getUuid())
                            .name(user.getName())
                            .email(user.getEmail())
                            .profileImg(artist.getProfileImg())
                            .build();
                })
                .toList();
    }

    // 이메일 중복확인
    @Override
    public boolean checkEmailDuplicate(String email) {
        return userRepository.existsByEmail(email);
    }

    // 그룹명 중복확인
    @Override
    public boolean checkGroupNameDuplicate(String groupName) {
        return managerProfileRepository.existsByGroupName(groupName);
    }

    // 닉네임 중복확인
    @Override
    public boolean checkNicknameDuplicate(String nickname) {
        return fanProfileRepository.existsByNickname(nickname);
    }

    // UUID로 성명 조회
    @Override
    public String inquiryName(String uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        return user.getName();
    }

    // 그룹 프로필 이미지 조회
    @Override
    public String inquiryGroupProfileImg(String managerUuid) {
        // 매니저 프로필 조회
        ManagerProfile managerProfile = managerProfileRepository.findByUuid(managerUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

        return managerProfile.getProfileImg();
    }

    // 아티스트 프로필이미지 S3 저장 (개발용 API)
    @Override
    @Transactional
    public String saveArtistProfileImg(MultipartFile profileImg) {
        // 프로필 이미지 S3 업로드 및 URL 받기
        String profileImgUrl;

        try {
            profileImgUrl = s3Uploader.upload(profileImg, IMAGE_UPLOAD_DIR);
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }

        return profileImgUrl;
    }
}
