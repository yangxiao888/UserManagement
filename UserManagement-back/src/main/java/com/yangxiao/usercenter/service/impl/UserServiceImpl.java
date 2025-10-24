package com.yangxiao.usercenter.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yangxiao.usercenter.common.ErrorCode;
import com.yangxiao.usercenter.common.Exception.BusinessException;
import com.yangxiao.usercenter.common.constant.UserConstant;
import com.yangxiao.usercenter.domain.po.User;
import com.yangxiao.usercenter.mapper.UserMapper;
import com.yangxiao.usercenter.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;


import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户 服务实现类
 * </p>
 *
 * @author 潇哥
 * @since 2025-10-16
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {
    @Resource
    private UserMapper userMapper;
/*
    //盐值，用于混淆密码(将其提取到了注册常量类中)
    private static final String SALT = "yangxiao";

    //用户登录态，用于记录到服务器中(将其提取到登录常量类中)
    private static final String USER_LOGIN_STATE = "userloginstate";
*/

    /**
     * 用户注册服务
     *
     * @param userAccount   用户账号
     * @param userPassword  用户密码
     * @param checkPassword 用户二次确认密码
     * @param planetCode 星球编码
     * @return 用户id
     */
    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String planetCode) {
                
        //1.判断
        //检查多个字符串中是否存在任意一个为 null、空字符串（""）或仅包含空白字符（如空格、制表符等），若存在则返回 true，否则返回 false。
        if(!StrUtil.isAllNotBlank(userAccount, userPassword, checkPassword,planetCode)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //账号长度不小于4，密码长度不小于8
        if(userAccount.length()<4||userPassword.length()<8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号长度错误");
        }
        //验证账号是否有不规则字符只允许数字，字母，下划线
        Matcher matcher = Pattern.compile("[^a-zA-Z0-9_]").matcher(userAccount);
        if(matcher.find()){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号包含异常字符");
        }
        //星球编号不大于5
        if(planetCode.length()>5){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"星球编号长度过长");
        }
        //比对密码与二次确认密码
        if(!userPassword.equals(checkPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"密码与二次密码比对错误");
        }
        //密码加密
        String encryptPassword = DigestUtils.md5DigestAsHex((UserConstant.SALT + userPassword).getBytes());
        //2.操作数据库
        //判断账户名是否重复
        QueryWrapper <User> accountQueryWrapper = new QueryWrapper<>();
        accountQueryWrapper.eq("userAccount",userAccount);
        Long accountCount = userMapper.selectCount(accountQueryWrapper);
        if(accountCount>0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户名重复");
        }
        //判断星球编号是否重复
        QueryWrapper <User> planetCodeQueryWrapper = new QueryWrapper<>();
        planetCodeQueryWrapper.eq("planetCode",planetCode);
        Long planetCodeCount = userMapper.selectCount(planetCodeQueryWrapper);
        if(planetCodeCount>0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"星球编号重复");
        }
        //插入数据库
        User user = new User().setUsername(userAccount).setUserAccount(userAccount).setUserPassword(encryptPassword).setPlanetCode(planetCode);
        int reponst = userMapper.insert(user);
        if(reponst == 0){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"插入数据库失败");
        }

        return user.getId();
    }

    /**
     * 用户登录
     *
     * @param userAccount 用户账户
     * @param userPassword 用户密码
     * @param request 请求体
     * @return 用户信息
     */
    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        //1.用户账户密码校验
        //检查多个字符串中是否存在任意一个为 null、空字符串（""）或仅包含空白字符（如空格、制表符等），若存在则返回 true，否则返回 false。
        if(!StrUtil.isAllNotBlank(userAccount, userPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //账号长度不小于4，密码长度不小于8
        if(userAccount.length()<4||userPassword.length()<8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号长度错误");
        }
        //验证账号是否有不规则字符,只允许数字，字母，下划线
        Matcher matcher = Pattern.compile("[^a-zA-Z0-9_]").matcher(userAccount);
        if(matcher.find()){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号包含异常字符");
        }
        //密码加密
        String encryptPassword = DigestUtils.md5DigestAsHex((UserConstant.SALT + userPassword).getBytes());
        //2.操作数据库
        //判断账号密码是否一致
        QueryWrapper <User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        queryWrapper.eq("userPassword",encryptPassword);
        User user = userMapper.selectOne(queryWrapper);
        if(user == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号密码错误");
        }
        User safetyUser = getSafetyUser(user);
        //4.记录登录态
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE,safetyUser);
        //5.返回安全的用户信息
        return safetyUser;

    }

    /**
     * 用户登出注销
     * @param request
     * @return
     */
    @Override
    public Integer userLogout(HttpServletRequest request) {
        request.getSession().removeAttribute(UserConstant.USER_LOGIN_STATE);
        return 1;
    }


    /**
     * 用户脱敏，获取安全用户
     *
     * @param user
     * @return
     */
    @Override
    public  User getSafetyUser(User user)    {
        //3.用户信息脱敏
        if (user == null) {
            return null;
        }
        User safetyUser = new User();
        safetyUser.setId(user.getId());
        safetyUser.setUsername(user.getUsername());
        safetyUser.setUserAccount(user.getUserAccount());
        safetyUser.setPlanetCode(user.getPlanetCode());
        safetyUser.setGender(user.getGender());
        safetyUser.setAvatarUrl(user.getAvatarUrl());
        safetyUser.setPhone(user.getPhone());
        safetyUser.setEmail(user.getEmail());
        safetyUser.setUserStatus(user.getUserStatus());
        safetyUser.setUserRole(user.getUserRole());
        safetyUser.setCreateTime(user.getCreateTime());
        return safetyUser;
    }



    /**
     * 用户管理-查询用户
     *
     * @param username 用户名
     * @param request 请求体
     * @return 用户信息列表
     */
    @Override
    public List<User> searchUser(String username, HttpServletRequest request) {
        //1.权限判断
        if(!isAdmin(request)){
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
        //2.查询数据库
        QueryWrapper <User> queryWrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(username)) {
            queryWrapper.like("username", username);
        }
        List<User> userList = userMapper.selectList(queryWrapper);
        List<User> safetyUserList = userList.stream().map(user -> getSafetyUser(user)).collect(Collectors.toList());
        return safetyUserList;
    }

    /**
     * 用户管理-删除用户
     *
     * @param id 用户id
     * @param request 请求体
     * @return 布尔
     */
    @Override
    public Boolean deleteUser(Long id, HttpServletRequest request) {
        //权限判断
        if(!isAdmin(request)){
            throw  new BusinessException(ErrorCode.NO_AUTH);
        }
        if(id <= 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"请求id错误");
        }
        //操作数据库
        int reponst = userMapper.deleteById(id);
        if(reponst == 0){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"数据库删除操作失败");
        }
        return true;

    }

    /**
     * 用户管理-判断权限方法
     * @param request 请求体
     * @return  布尔
     */
    private Boolean isAdmin(HttpServletRequest request){
        User user = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if(user == null || user.getUserRole() !=UserConstant.ADMIN_ROLE){
            return false;
        }
        return true;
    }


}
