package com.yangxiao.usercenter.service;

import com.yangxiao.usercenter.domain.po.User;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;


/**
 * <p>
 * 用户 服务类
 * </p>
 *
 * @author 潇哥
 * @since 2025-10-16
 */
public interface IUserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 用户二次确认密码
     * @param planetCode 星球编码
     * @return 用户id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword, String planetCode);

    /**
     * 用户登录
     *
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @param request      请求体
     * @return 用户信息
     */
    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 用户登出注销
     * @param request
     * @return
     */
    Integer userLogout(HttpServletRequest request);

    /**
     * 用户管理-查询用户
     *
     * @param username 用户名
     * @param request  请求体
     * @return 用户信息列表
     */
    List<User> searchUser(String username, HttpServletRequest request);

    /**
     * 用户管理-删除用户
     *
     * @param id      用户id
     * @param request 请求体
     * @return 布尔
     */
    Boolean deleteUser(Long id, HttpServletRequest request);

    /**
     * 用户脱敏
     * @param user
     * @return
     */
    User getSafetyUser(User user);

}
