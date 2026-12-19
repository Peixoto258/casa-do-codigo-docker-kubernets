package org.alvesneto.productapi.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ErrorDTO {

    private Integer status;
    private String message;
    private LocalDateTime timestamp;

}
