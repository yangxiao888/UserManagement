package com.yangxiao.usercenter.controller;

import com.yangxiao.usercenter.common.ErrorCode;
import com.yangxiao.usercenter.common.Exception.BusinessException;
import com.yangxiao.usercenter.common.Result;
import com.yangxiao.usercenter.common.constant.UserConstant;
import com.yangxiao.usercenter.domain.po.User;
import com.yangxiao.usercenter.domain.request.UserLonginRequest;
import com.yangxiao.usercenter.domain.request.UserRegisterRequest;
import com.yangxiao.usercenter.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;


import java.util.List;

/**
 * <p>
 * 用户控制器
 * </p>
 *
 * @author 潇哥
 * @since 2025-10-16
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户操作相关接口")
public class UserController {
    @Resource
    private IUserService userService;

    /**
     * 用户注册
     *
     * @return 用户id
     */
    @Operation(summary = "注册用户")
    @PostMapping("/register")
    //TODO 验证码校验
    public Result<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest){
        if(userRegisterRequest == null){
            throw new BusinessException(ErrorCode.NULL_ERROR);
        }//请求不到
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        String planetCode = userRegisterRequest.getPlanetCode();
        long userId = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        return Result.success(userId);
    }

    /**
     * 用户登录
     *
     * @param userLonginRequest 用户登录操作
     * @return 用户信息
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    //TODO JWT令牌校验码
    public Result<User> userLogin(@RequestBody UserLonginRequest userLonginRequest, HttpServletRequest request){
        if(userLonginRequest == null){
            throw new BusinessException(ErrorCode.NULL_ERROR);
        }//请求不到
        String userAccount = userLonginRequest.getUserAccount();
        String userPassword = userLonginRequest.getUserPassword();
        User user = userService.userLogin(userAccount, userPassword, request);
        return Result.success(user);

    }

    /**
     * 用户登出注销
     * @param request
     * @return
     */
    @Operation(summary = "用户注销")
    @PostMapping("/logout")
    public Result<Integer> userLogout(HttpServletRequest request){
        if(request == null){
            throw new BusinessException(ErrorCode.NULL_ERROR);
        }
        return Result.success(userService.userLogout(request));
    }



    /**
     * 查询当前登录态
     * @param request
     * @return
     */
    @Operation(summary = "用户管理-查询当前登录态")
    @GetMapping("/current")
    public Result<User> currentUser(HttpServletRequest request){
        User currentUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if(currentUser == null){
            throw new BusinessException(ErrorCode.NO_LOGIN);
        }
        Long  userId = currentUser.getId();
        User user = userService.getById(userId);
        return Result.success(userService.getSafetyUser(user));
    }

    /**
     * 用户管理-查询用户
     *
     * @param username 用户名
     * @param request 请求体
     * @return 用户信息列表
     */
    @Operation(summary = "用户管理-查询用户")
    @GetMapping("/search")
    public Result<List<User>> searchUser(String username, HttpServletRequest request){
        return Result.success(userService.searchUser(username,request));
    }

    /**
     * 用户管理-删除用户
     *
     * @param id 用户id
     * @param request 请求体
     * @return 用户信息列表
     */
    @Operation(summary = "用户管理-删除用户")
    @PostMapping("/delete")
    public Result<Boolean> deletechUser(@RequestParam(value = "userId") Long id, HttpServletRequest request){
        Boolean userRole = userService.deleteUser(id, request);
        return Result.success(userRole);
    }

}
