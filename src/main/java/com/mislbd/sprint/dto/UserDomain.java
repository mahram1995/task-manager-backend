package com.mislbd.sprint.dto;

import com.mislbd.sprint.entity.Enums;
import lombok.Data;

@Data
public class UserDomain {
    private Long id;
    private String userName;
    private String password;
    private Enums.UserCategory category;
    private String email;
    private String mobileNo;
    private byte[] userPhoto;
    private String userPhotoName;
    private boolean active = true;

}
