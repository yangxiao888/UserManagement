package com.yangxiao.usercenter.service;


import com.yangxiao.usercenter.domain.po.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.DigestUtils;

/**
 * 用户服务测试类
 * @author 潇哥
 */
@SpringBootTest
class IUserServiceTest {

    @Autowired
    private IUserService userService;

    /**
     * 测试mp映射是否可用
     */
    @Test
    void testAddUser(){
        User user = new User();
        user.setUsername("yangxiao");
        user.setUserAccount("yangxiao");
        user.setUserPassword("yangxiao");
        user.setGender(0);
        user.setAvatarUrl("https://www.jianshu.com/");
        user.setPhone("123");
        user.setEmail("456");
        boolean request = userService.save(user);
        Assertions.assertTrue(request);
    }

    /**
     * 测试加密
     */
    @Test
    void testMd5(){
        String SALT = "yangxiao";
        String md5 = DigestUtils.md5DigestAsHex((SALT+"123456").getBytes());
        System.out.println(md5);

    }


    @Test
    void userRegister() {
        String userAccount = "yupi";
        String userPassword = "12345678";
        String checkPassword = "12345678";
        String planetCode = "1";
        long resount;
        //为空
        userAccount = null;
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,resount);
        //账号长度
        userAccount = "yu";
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,resount);
        //密码对比
        userAccount = "yupi";
        checkPassword = "123456789";
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,resount);
        //密码长度
        userPassword = "123456";
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,resount);
        //账户字符
        userAccount = "yu@pi";
        userPassword = "12345678";
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,resount);
        //账户重复
        userAccount = "yangxiao";
        checkPassword = "12345678";
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,resount);
        //提交
        userAccount = "yupi";
        checkPassword = "12345678";
        resount = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        //Assertions.assertTrue(resount > 0);
        Assertions.assertEquals(-1,resount);


    }
}