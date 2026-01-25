package com.zeyun.model.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRespDTO {
    private Long id;
    private String username;
    private String realName;
    private String createTime;
    private Integer onlineCount;
}
