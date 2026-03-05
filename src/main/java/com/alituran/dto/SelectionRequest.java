package com.alituran.dto;


import lombok.*;

import java.math.BigDecimal;

@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class SelectionRequest {

    private String requestId;
    private int index;
    private Boolean isActive=false;
    private BigDecimal targetPrice;
}
