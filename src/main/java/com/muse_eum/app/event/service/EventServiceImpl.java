package com.muse_eum.app.event.service;

import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.repository.EventFansRepository;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.event.repository.EventRepositoryCustom;
import com.muse_eum.app.photobook.service.S3Uploader;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService {

    private final S3Uploader s3Uploader;
    private final EventRepositoryCustom eventRepositoryCustom;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventFansRepository eventFansRepository;

    @Override
    public CursorPage<EventResponseDto> getAllEvents(
            String keyword, String sortBy, Long lastId,
            Integer pageSize, Integer pageNo
    ) {
        return eventRepositoryCustom.getEventByPage(keyword, sortBy, lastId, pageSize, pageNo);
    }

    @Override
    public EventInfoResponseDto getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));

        return EventInfoResponseDto.toDto(event);
    }

    @Override
    @PreAuthorize("hasAnyRole('FAN','MANAGER')")
    public CursorPage<EventResponseDto> getMyEvents(
            String keyword, String uuid, String sortBy, Long lastId,
            Integer pageSize, Integer pageNo
    ) {
        return eventRepositoryCustom.getEventByPage(uuid, keyword, sortBy, lastId, pageSize, pageNo);
    }

    @Transactional
    public void creatEventFanFromExcel(MultipartFile file) throws IOException {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        //이름 연락처 이메일

    }
}
