package com.woodmistri.shiprocketmock.dtos.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignedDateTime {

    private String date;

    @JsonProperty("timezone_type")
    private int timezoneType;

    private String timezone;

    public static AssignedDateTime from(LocalDateTime dt) {
        if (dt == null) {
            return null;
        }
        return AssignedDateTime.builder()
                .date(SandboxUtils.formatSql(dt) + ".000000")
                .timezoneType(3)
                .timezone("Asia/Kolkata")
                .build();
    }
}
