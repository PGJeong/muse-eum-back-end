package com.muse_eum.app.auth.utils;

import java.util.UUID;

public class NicknameGenerator {
    private static final String[] ADJECTIVES = {
            "행복한", "아름다운", "빠른", "귀여운", "용감한", "상냥한", "기발한", "조용한", "지혜로운", "화려한"
    };

    private static final String[] NOUNS = {
            "고양이", "호랑이", "펭귄", "사자", "토끼", "곰", "고래", "햄스터", "여우", "수달"
    };

    public static String generateUniqueNickname() {
        String adjective = ADJECTIVES[(int) (Math.random() * ADJECTIVES.length)];
        String noun = NOUNS[(int) (Math.random() * NOUNS.length)];
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4);

        return adjective + noun + suffix;
    }
}
