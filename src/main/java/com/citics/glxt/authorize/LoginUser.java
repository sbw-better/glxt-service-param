package com.citics.glxt.authorize;

import lombok.Data;

import java.io.Serializable;
import java.util.Set;

@Data
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private String token;
    private Long userId;
    private String userCode;
    private String userName;
    private Long loginTime;
    private Long expireTime;
    private String ipaddr;
    private Set<String> permissions;
    private Set<String> roles;
    private SysUser sysUser;
}
