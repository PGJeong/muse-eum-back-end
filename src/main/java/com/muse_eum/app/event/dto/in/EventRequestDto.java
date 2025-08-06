package com.muse_eum.app.event.dto.in;

import lombok.*;

import java.time.LocalDateTime;
import org.springframework.web.multipart.MultipartFile;

@Data
public class EventRequestDto {
    private String name;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer breaktime;
    private Integer calltime;
    private String notice;
    private String description;
    private MultipartFile image;
    private MultipartFile fanList;
}
