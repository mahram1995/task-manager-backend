package com.mislbd.sprint.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "USERS")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @SequenceGenerator(name = "users_seq", sequenceName = "USERS_SEQ", allocationSize = 1)
    private Long id;
    @Column(name = "USER_NAME", nullable = false, unique = true, length = 100)
    private String userName;
    @Column(name = "PASSWORD", nullable = false, length = 255)
    private String password;
    @Enumerated(EnumType.STRING)
    private Enums.UserCategory category;
    private String email;
    private String mobileNo;
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "USER_PHOTO")
    private byte[] userPhoto;

    @Column(name = "USER_PHOTO_NAME", length = 255)
    private String userPhotoName;

    @Column(name = "IS_ACTIVE", nullable = false)
    private boolean active = true;

    @Column(name = "PASSWORD_RESET_REQUIRED", nullable = false)
    private boolean passwordResetRequired;

    @Column(name = "PASSWORD_RESET_REASON", length = 500)
    private String passwordResetReason;

}
