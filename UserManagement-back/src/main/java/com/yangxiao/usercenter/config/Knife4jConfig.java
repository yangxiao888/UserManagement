//注意，下面的配置中的一些信息无关紧要，主要是对knife4j主页中的介绍中的一些配置

package com.yangxiao.usercenter.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        log.info("用户管理系统接口文档生成");

        return new OpenAPI()
                .info(new Info()
                        .title("用户管理系统")//文档的标题
                        .version("1.0")//文档的版本
                        .description("用于用户后台的登录注册等操作，方便管理员操作")//文档的介绍
                        .contact(new Contact()
                                 .name("杨潇")
                                 .email("374959214@qq.com")
                                ));//文档的作者信息，可以使用默认的无关紧要

    }
}
