package com.muse_eum.app.common.enums;

public enum ArtworkType {
    POP_ART("팝아트"),
    MARBLE_SCULPTURE("대리석 조각상"),
    BRONZE_SCULPTURE("청동 조각상"),
    BANKSY_WORK("뱅크시 작품"),
    CAVE_PAINTING("동굴 벽화"),
    PICASSO_WORK("피카소 작품"),
    OIL_PAINTING("유화"),
    GENERAL_IMAGE("일반 이미지");

    private final String labelKo;
    ArtworkType(String labelKo) { this.labelKo = labelKo; }
    public String labelKo() { return labelKo; }
}
