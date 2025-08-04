drop database if exists museeum_db;
create database museeum_db;
use museeum_db;

-- 사용자
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  uuid CHAR(36) NOT NULL UNIQUE,
  name VARCHAR(10) NOT NULL,
  email VARCHAR(255) NOT NULL,
  password VARCHAR(255),
  type ENUM('FAN', 'MANAGER', 'ARTIST') NOT NULL,
  provider ENUM('NONE', 'GOOGLE', 'KAKAO') NOT NULL
);

-- 팬 프로필 
CREATE TABLE fan_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  uuid CHAR(36) NOT NULL UNIQUE,
  nickname VARCHAR(50),
  language VARCHAR(10) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  birth_date DATE NOT NULL,
  FOREIGN KEY (uuid) REFERENCES users(uuid) ON DELETE CASCADE
);

-- 매니저 프로필 
CREATE TABLE manager_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  uuid CHAR(36) NOT NULL UNIQUE,
  agency_name VARCHAR(100) ,
  group_name VARCHAR(100) NOT NULL,
  profile_img VARCHAR(100),
  FOREIGN KEY (uuid) REFERENCES users(uuid) ON DELETE CASCADE
);

-- 아티스트 프로필 
CREATE TABLE artist_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  uuid CHAR(36) NOT NULL UNIQUE,
  manager_uuid CHAR(36) NOT NULL,
  profile_img VARCHAR(255),
  FOREIGN KEY (uuid) REFERENCES users(uuid) ON DELETE CASCADE
);

-- 행사 
CREATE TABLE events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  manager_uuid CHAR(36) NOT NULL,
  name VARCHAR(255) NOT NULL,
  image_url VARCHAR(255),
  start_at DATETIME NOT NULL,
  end_at DATETIME NOT NULL,
  breaktime INT NOT NULL,
  calltime INT NOT NULL,
  notice TEXT,
  status ENUM('WAITING', 'ONGOING', 'ENDED') NOT NULL, 
  CHECK (calltime > 0),
	CHECK (breaktime >= 0)
);

-- 행사 참여 아티스트 
CREATE TABLE event_artists (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  artist_uuid CHAR(36) NOT NULL,
  artist_order INT NOT NULL
);

-- 행사 참여 팬 
CREATE TABLE event_fans (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  fan_uuid CHAR(36) NOT NULL,
  fan_order INT NOT NULL
);

-- 대본 
CREATE TABLE scripts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  artist_uuid CHAR(36) NOT NULL,
  fan_uuid CHAR(36) NOT NULL,
  content TEXT,
  updated_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL
);

-- 영상통화 대화록
CREATE TABLE conversation_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  fan_uuid CHAR(36) NOT NULL,
  artist_uuid CHAR(36) NOT NULL,
  event_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL, 
  content TEXT NOT NULL,
  summary TEXT NOT NULL
);

-- 포토북 
CREATE TABLE photobooks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  fan_uuid CHAR(36)  NOT NULL,
  event_id BIGINT  NOT NULL,
  created_at DATETIME  NOT NULL
);

-- 웃음 탐지 이미지 
CREATE TABLE smile_detection_images (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  photobook_id BIGINT  NOT NULL,
  artist_uuid CHAR(36) NOT NULL,
  image_url VARCHAR(255) NOT NULL,
  created_at DATETIME NOT NULL
);

-- 웃음탐지 네컷 선택 여부 
CREATE TABLE smile_selection (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  artist_uuid CHAR(36),
  is_selected BOOLEAN DEFAULT false,
  final_image_url VARCHAR(255),
  photobook_id BIGINT
);

-- 실시간 기념 촬영 
CREATE TABLE live_photos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  photobook_id BIGINT NOT NULL,
  artist_uuid CHAR(36) NOT NULL,
  image_url VARCHAR(255) NOT NULL,
  created_at DATETIME NOT NULL,
  image_type ENUM('IMAGE', 'GIF') NOT NULL
);

-- 영상통화 녹화본 
CREATE TABLE video_recordings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  photobook_id BIGINT  NOT NULL,
  fan_uuid CHAR(36)  NOT NULL,
  artist_uuid CHAR(36) NOT NULL,
  event_id BIGINT NOT NULL,
  file_url VARCHAR(255) NOT NULL,
  user_type ENUM('ARTIST', 'FAN') NOT NULL,
  created_at DATETIME NOT NULL,
  duration VARCHAR(100) NOT NULL, -- 영상 길이 
  size VARCHAR(255) NOT NULL -- 용량 
);

-- 녹화본 클립 
CREATE TABLE video_clips (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  video_recording_id BIGINT  NOT NULL,
  file_url VARCHAR(255)  NOT NULL,
  created_at DATETIME  NOT NULL
);

-- 알림 
CREATE TABLE notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  content VARCHAR(255)  NOT NULL,
  type ENUM('EVENT_REMINDER', 'WAITING_ROOM_OPEN', 'INQUIRY_REPLY', 'REPORT', 'BLOCK') NOT NULL
);

-- 회원 알림 
CREATE TABLE user_notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_uuid CHAR(36)  NOT NULL,
  is_read BOOLEAN  NOT NULL DEFAULT FALSE,
  notification_id BIGINT  NOT NULL,
  created_at DATETIME  NOT NULL,
  final_content VARCHAR(255)  NOT NULL
);

-- 신고 
CREATE TABLE reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  manager_uuid CHAR(36) NOT NULL,
  video_recordings_id BIGINT NOT NULL,
  reported_at DATETIME NOT NULL,
  is_checked BOOLEAN NOT NULL DEFAULT FALSE,  
  keyword ENUM('INSULT_OR_DEFAMATION', 'OBSCENITY', 'PRIVACY', 'SENSITIVE_TOPIC', 'OTHER') NOT NULL
);

-- 차단당한 팬 목록 
CREATE TABLE blocked_fans (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  manager_uuid CHAR(36)  NOT NULL,
  fan_uuid CHAR(36)  NOT NULL
);

-- 문의 
CREATE TABLE inquiries (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  writer_uuid CHAR(36) NOT NULL,
  question VARCHAR(255) NOT NULL,
  answer VARCHAR(255),
  responder_uuid CHAR(36)
);

-- Refresh Token 관리
CREATE TABLE refresh_token (
    user_uuid VARCHAR(36) PRIMARY KEY,
    token TEXT NOT NULL,
    expiry_at DATETIME NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 테스트　계정　생성
-- 비밀번호: 12345678 (BCrypt 인코딩된 값)
SET @fan_uuid = '11111111-1111-1111-1111-111111111111';
SET @manager_uuid = '22222222-2222-2222-2222-222222222222';
SET @artist_uuid = '33333333-3333-3333-3333-333333333333';
SET @encoded_password = '$2a$10$tIetysTzmfO.C4S.9Mhcf.AWa/VThu3u9PEjUVhLzRcrfWrHBuyfe'; 

-- 팬　계정
INSERT INTO users (uuid, name, email, password, type, provider)
VALUES (@fan_uuid, '팬유저', 'fan@test.com', @encoded_password, 'FAN', 'NONE');
INSERT INTO fan_profiles (uuid, nickname, language, phone, birth_date)
VALUES (@fan_uuid, '테스트팬', 'ko', '01012345678', '2000-01-01');

-- 매니저　계정
INSERT INTO users (uuid, name, email, password, type, provider)
VALUES (@manager_uuid, '매니저유저', 'manager@test.com', @encoded_password, 'MANAGER', 'NONE');
INSERT INTO manager_profiles (uuid, agency_name, group_name, profile_img)
VALUES (@manager_uuid, '테스트기획사', '테스트그룹', 'https://example.com/profile.jpg');

-- 아티스트　계정
INSERT INTO users (uuid, name, email, password, type, provider)
VALUES (@artist_uuid, '아티스트유저', 'artist@test.com', @encoded_password, 'ARTIST', 'NONE');
INSERT INTO artist_profiles (uuid, manager_uuid, profile_img)
VALUES (@artist_uuid, @manager_uuid, 'https://example.com/artist.jpg');

show tables; 
