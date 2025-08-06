package com.muse_eum.app.photobook.vo.out;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LivePhotoListResponseVo {
    private int totalCount;
    private List<LivePhotoResponseVo> livePhotoList;

    public static LivePhotoListResponseVo of(List<LivePhotoResponseVo> vos) {
        return LivePhotoListResponseVo.builder()
                .totalCount(vos.size())
                .livePhotoList(vos)
                .build();
    }
}
