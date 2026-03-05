package com.alituran.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KeycloakEventDto {

    private String type;
    private String userId;
    private Map<String, String> details;
}
