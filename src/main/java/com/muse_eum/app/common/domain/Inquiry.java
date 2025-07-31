package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inquiries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "writer_uuid", length = 36, nullable = false)
    private String writerUuid;

    @Column(nullable = false)
    private String question;

    private String answer;

    @Column(name = "responder_uuid", length = 36)
    private String responderUuid;
}
