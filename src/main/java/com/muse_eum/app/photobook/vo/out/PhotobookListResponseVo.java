package com.muse_eum.app.photobook.vo.out;

import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class PhotobookListResponseVo {
    private int totalCount;
    private List<PhotobookResponseVo> photobookList;

    public static PhotobookListResponseVo of(List<PhotobookResponseVo> photobooks) {
        return PhotobookListResponseVo.builder()
                .photobookList(photobooks)
                .totalCount(photobooks.size())
                .build();
    }
}
