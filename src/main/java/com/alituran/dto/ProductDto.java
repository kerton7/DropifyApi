package com.alituran.dto;

import com.alituran.enums.Platform;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductDto implements Serializable {

    private Long id;
    private String name;
    private String currentPrice;
    private String secretUrl;

    @Enumerated(EnumType.STRING)
    private Platform platform;

    private LocalDateTime createdAt;

}
