package com.zdy.zhaocaibao.vo;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class LoginVO {
    private String token;
    private String role;
}
