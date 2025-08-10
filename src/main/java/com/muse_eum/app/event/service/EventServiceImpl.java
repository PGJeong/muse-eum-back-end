package com.muse_eum.app.event.service;

import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.ManagerProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.auth.service.AuthService;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.domain.FanProfile;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.common.repository.EventFansRepository;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.in.ArtistEventRequestDto;
import com.muse_eum.app.event.dto.in.FanEventInfoRequestDto;
import com.muse_eum.app.event.dto.in.EventRequestDto;
import com.muse_eum.app.event.dto.in.EventUpdateRequestDto;
import com.muse_eum.app.event.dto.out.ArtistEventResponseDto;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.event.dto.out.FanEventResponseDto;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.event.repository.EventRepositoryCustom;
import com.muse_eum.app.photobook.service.PhotobookService;
import com.muse_eum.app.photobook.service.S3Uploader;

import java.io.IOException;
import java.time.LocalDate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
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
    private final FanProfileRepository fanProfileRepository;
    private final ManagerProfileRepository managerProfileRepository;
    private final EventArtistRepository eventArtistRepository;
    private final AuthService authService;

    private static final String IMAGE_UPLOAD_DIR = "event/images";
    private final PhotobookService photobookService;

    @Override
    public CursorPage<EventResponseDto> getAllEvents(
            String keyword, String sortBy, String status, Long lastId,
            Integer pageSize, Integer pageNo
    ) {
        return eventRepositoryCustom.getEventByPage(keyword, sortBy, status, lastId, pageSize, pageNo);
    }

    @Override
    public EventInfoResponseDto getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));

        return EventInfoResponseDto.toDto(event);
    }

    @Override
    public CursorPage<EventResponseDto> getMyEvents(
            String keyword, String uuid, String sortBy, String status, Long lastId,
            Integer pageSize, Integer pageNo
    ) {
        String role;
        if (fanProfileRepository.existsByUuid(uuid)) {
            role = "FAN";
        } else if (managerProfileRepository.existsByUuid(uuid)) {
            role = "MANAGER";
        } else {
            role = "ARTIST";
        }
        return eventRepositoryCustom.getMyEventByPage(role, uuid, keyword, sortBy, status, lastId, pageSize, pageNo);
    }

    @Override
    public void createEvent(String uuid, EventRequestDto requestDto) {
        String imageUrl;
        try {
            imageUrl = s3Uploader.upload(requestDto.getImage(), IMAGE_UPLOAD_DIR);
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }

        Event created = eventRepository.save(requestDto.toEntity(imageUrl, uuid));

        creatEventFanFromExcel(requestDto.getFanList(), created.getId(), imageUrl);
        int order = 1;
        for (String artistUuid : requestDto.getArtistUuids()) {
            ArtistEventRequestDto dto = ArtistEventRequestDto.toDto(artistUuid, order++);
            eventArtistRepository.save(dto.toEntity(created.getId()));
        }
    }

    @Override
    public String getEventNoticeById(Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        return event.getNotice();
    }

    @Override
    public void createEventArtists(Long eventId, List<ArtistEventRequestDto> requestDto) {
        List<EventArtist> eventArtists = requestDto.stream()
                .map(dto -> dto.toEntity(eventId))
                .collect(Collectors.toList());

        eventArtistRepository.saveAll(eventArtists);
    }

    @Override
    public List<ArtistEventResponseDto> getEventArtists(Long eventId) {
        return eventRepositoryCustom.getEventArtists(eventId);
    }

    @Override
    @Transactional
    public void updateEvent(String uuid, Long eventId, EventUpdateRequestDto requestDto) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        if (!event.getManagerUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
        event.updateInfo(requestDto);
    }

    @Override
    @Transactional
    public void updateEventImage(String uuid, Long eventId, MultipartFile image) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        if (!event.getManagerUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
        if (image != null && !image.isEmpty()) {
            try {
                String imageUrl = s3Uploader.update(event.getImageUrl(), image, IMAGE_UPLOAD_DIR);
                event.updateImage(imageUrl);
            } catch (IOException e) {
                throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
            }
        }
    }

    @Override
    public List<FanEventResponseDto> getEventFans(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new BaseException(BaseResponseStatus.NO_EXIST_EVENT);
        }
        return eventRepositoryCustom.getFanEventList(eventId);
    }

    @Override
    public String getGroupImage(Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        return authService.inquiryGroupProfileImg(event.getManagerUuid());
    }

    public void creatEventFanFromExcel(MultipartFile file, Long eventId, String imageUrl) {
        List<FanEventInfoRequestDto> fanInfoList = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int order = 1;

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String name = row.getCell(0).getStringCellValue();
                LocalDate birth = LocalDate.parse(row.getCell(1).getStringCellValue());
                String email = row.getCell(2).getStringCellValue();

                User user = userRepository.findByEmailAndName(email, name)
                        .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

                FanProfile fanProfile = fanProfileRepository.findByUuid(user.getUuid())
                        .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_USER));

                if (!fanProfile.getBirthDate().equals(birth)) {
                    throw new BaseException(BaseResponseStatus.INVALID_BIRTHDATE);
                }

                FanEventInfoRequestDto requestDto =
                        FanEventInfoRequestDto.toDto(eventId, fanProfile.getUuid(), order++, fanProfile.getNickname());
                fanInfoList.add(requestDto);
            }
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.EXCEL_READ_FAILED);
        }

        for (FanEventInfoRequestDto requestDto : fanInfoList) {
            eventFansRepository.save(requestDto.toEntity());

            //포토북
            log.info("eventId: {}, fanName : {}", eventId, requestDto.getNickName());
            photobookService.createPhotobook(eventId, requestDto.getFanUuid(), imageUrl);
        }
    }
}
