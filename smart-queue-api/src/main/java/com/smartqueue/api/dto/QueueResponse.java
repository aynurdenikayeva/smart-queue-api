package com.smartqueue.api.dto;

import com.smartqueue.api.enums.QueueStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueueResponse {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private QueueStatus status;
    private Integer position;

}
