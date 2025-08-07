package com.muse_eum.app.photobook.service;

import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.photobook.dto.in.PhotobookCreateRequestDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.repository.PhotobookRepository;
import com.muse_eum.app.photobook.repository.PhotobookRepositoryCustom;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.endpoints.internal.Value.Int;

@Service
@RequiredArgsConstructor
@Slf4j
public class PhotobookServiceImpl implements PhotobookService {
    private final PhotobookRepository photobookRepository;
    private final UserRepository userRepository;
    private final PhotobookRepositoryCustom photobookRepositoryCustom;
    private final EventRepository eventRepository;

    @Override
    public Long createPhotobook(Long eventId, String uuid) {
        User user = userRepository.findByUuid(uuid).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_USER));
        if (user.getType() != UserType.FAN) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
        if (!eventRepository.existsById(eventId)) {
            throw new BaseException(BaseResponseStatus.NO_EXIST_EVENT);
        }
        Photobook photobook = photobookRepository.save(PhotobookCreateRequestDto.toEntity(eventId, uuid));
        return photobook.getId();
    }

    @Override
    public List<PhotobookResponseDto> getPhotobookList(String uuid, String keyword) {
        return photobookRepositoryCustom.findPhotobooks(uuid, keyword);
    }

    @Override
    public CursorPage<PhotobookResponseDto> getPhotobookByPage(
            String uuid, String keyword, String sortBy, Long lastId,
            Integer pageSize, Integer pageNo) {
        return photobookRepositoryCustom.getPhotobookByPage(keyword, sortBy, lastId, pageSize, pageNo);
    }
}
