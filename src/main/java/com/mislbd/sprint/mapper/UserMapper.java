package com.mislbd.sprint.mapper;

import com.mislbd.sprint.dto.UserDomain;
import com.mislbd.sprint.entity.Enums;
import com.mislbd.sprint.entity.UserEntity;

import java.util.Arrays;

public class UserMapper {

    private UserMapper() {
    }

    // Entity to DTO
    public static UserDomain toDTO(UserEntity entity) {

        if (entity == null) {
            return null;
        }

        UserDomain dto = new UserDomain();

        dto.setId(entity.getId());
        dto.setUserName(entity.getUserName());
        dto.setPassword(entity.getPassword());
        dto.setCategory(entity.getCategory());
        dto.setEmail(entity.getEmail());
        dto.setMobileNo(entity.getMobileNo());
        dto.setUserPhoto(entity.getUserPhoto());
        dto.setUserPhotoName(entity.getUserPhotoName());
        dto.setActive(entity.isActive());

        return dto;
    }

    public static Enums.UserCategory toUserCategory(String category) {

        if (category == null || category.isBlank()) {
            return null;
        }

        try {
            return Enums.UserCategory.valueOf(
                    category.trim().toUpperCase()
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid user category: " + category +
                            ". Accepted values: " +
                            Arrays.toString(Enums.UserCategory.values())
            );
        }
    }
    // DTO to Entity
    public static UserEntity toEntity(UserDomain dto) {

        if (dto == null) {
            return null;
        }

        UserEntity entity = new UserEntity();

        entity.setId(dto.getId());
        entity.setUserName(dto.getUserName());
        entity.setPassword(dto.getPassword());
        entity.setCategory(toUserCategory(dto.getCategory().name()));
        entity.setEmail(dto.getEmail());
        entity.setMobileNo(dto.getMobileNo());
        entity.setUserPhoto(dto.getUserPhoto());
        entity.setUserPhotoName(dto.getUserPhotoName());
        entity.setActive(dto.isActive());

        return entity;
    }
}

