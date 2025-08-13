package com.muse_eum.app.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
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

    @Column(name = "profile_img")
    private String profileImg;

    public void updateAgencyName(String agencyName) {
        this.agencyName = agencyName;
    }

    public void updateGroupName(String groupName) {
        this.groupName = groupName;
    }

    public void updateProfileImg(String profileImg) {
        this.profileImg = profileImg;
    }
}
