package com.zeyun.model.dto.req;

import lombok.Data;

@Data
public class UserUpdatePasswordReqDTO {
    private String username;
    private String oldPassword;
    private String newPassword;
}
