package com.muse_eum.app.stt.utils;

public class GptResponseSanitizer {
    // 답변 문자열을 순수 텍스트 한 줄로 정리
    public static String sanitizePlainLine(String input) {
        if (input == null) {
            return "";
        }
        // 줄바꿈, 캐리지리턴 제거
        String output = input.replace('\n', ' ')
                .replace('\r', ' ');

        // 마크다운 토큰 제거
        output = output.replace("**", "")
                .replace("*", "")
                .replace("`", "")
                .replace("_", "")
                .replace("~", "")
                .replace("#", "")
                .replace(">", "");

        // 링크/이미지 마크다운 대괄호/괄호 패턴 약하게 제거
        output = output.replace("[", "").replace("]", "")
                .replace("(", "").replace(")", "");

        // 중복 공백 축소
        output = output.replaceAll("\\s{2,}", " ").trim();

        // 너무 길면 자르기 (예: 200자)
        int limit = 200;
        if (output.length() > limit) {
            output = output.substring(0, limit);
        }

        return output;
    }
}
