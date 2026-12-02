package com.mislbd.sprint.dto;

import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskNoteDomain {
    private Long id;
    private LocalDateTime noteDate;
    private LocalDateTime updateDate;
    private String noteDescription;
}
