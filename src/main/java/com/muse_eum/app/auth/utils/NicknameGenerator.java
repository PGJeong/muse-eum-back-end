package com.muse_eum.app.auth.utils;

import com.muse_eum.app.auth.repository.FanProfileRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class NicknameGenerator {
    private final FanProfileRepository fanProfileRepository;
    private static final String[] ADJECTIVES = {
            "행복한", "아름다운", "빠른", "귀여운", "용감한", "상냥한", "기발한", "조용한", "지혜로운", "화려한"
    };

    private static final String[] NOUNS = {
            "고양이", "호랑이", "펭귄", "사자", "토끼", "곰", "고래", "햄스터", "여우", "수달"
    };

    public String generateUniqueNickname() {
        while (true) {
            String adjective = ADJECTIVES[(int) (Math.random() * ADJECTIVES.length)];
            String noun = NOUNS[(int) (Math.random() * NOUNS.length)];
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4);
            String nickname = adjective + noun + suffix;

            if (!fanProfileRepository.existsByNickname(nickname)) {
                return nickname;
            }
        }
    }
}
