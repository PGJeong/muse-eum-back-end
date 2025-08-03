package com.muse_eum.app.photobook.vo.out;

import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class PhotobookResponseVo {
    private int totalCount;
    private List<PhotobookResponseDto> photobookList;
}
