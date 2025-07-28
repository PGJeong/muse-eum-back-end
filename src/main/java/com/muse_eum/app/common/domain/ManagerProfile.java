package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "manager_profiles")
public class ManagerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 36, nullable = false, unique = true)
    private String uuid;

    @Column(name = "agency_name", length = 100)
    private String agencyName;

    @Column(name = "group_name", length = 100, nullable = false)
    private String groupName;

    @Column(name = "profile_img", length = 100)
    private String profileImg;
}
