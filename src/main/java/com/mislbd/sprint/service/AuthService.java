package com.mislbd.sprint.service;

import com.mislbd.sprint.dto.ApiDtos;
import com.mislbd.sprint.dto.UserDomain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AuthService {
    public ApiDtos.LoginResponse login(ApiDtos.LoginRequest r);

    public String register(UserDomain request);
    public String update(UserDomain request);
    UserDomain getUserById(Long userId);
    byte[] getImageByUserName(String userName);
    List<UserDomain> getUsers(
            String userName,
            String mobileNumber,
            String email
    );

    Page<UserDomain> getUsers(
            String userName,
            String mobileNumber,
            String email,
            Pageable pageable
    );
}
