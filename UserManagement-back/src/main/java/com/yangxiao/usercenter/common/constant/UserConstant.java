package com.yangxiao.usercenter.common.constant;

/**
 * 用户常量
 * @author 潇哥
 */
public class UserConstant {
    //盐值，用于混淆密码
    public static final String SALT = "yangxiao";


    //用户登录态，用于记录到服务器中
    public static final String USER_LOGIN_STATE = "userloginstate";

    //用户权限状态:1-管理员，0-普通用户
    public static final int ADMIN_ROLE = 1;
    public static final int DEFAULT_ROLE = 0;
}
