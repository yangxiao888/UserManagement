package com.yangxiao.usercenter.domain.request;


import lombok.Data;

import java.io.Serializable;

@Data
public class UserLonginRequest implements Serializable {
    private static final long serialVersionUID = 2L;

    private String userAccount;
    private String userPassword;

}
