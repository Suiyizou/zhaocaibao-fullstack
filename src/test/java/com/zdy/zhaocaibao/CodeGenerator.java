package com.zdy.zhaocaibao;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.util.Collections;

public class CodeGenerator {

    public static void main(String[] args) {
        // 1. 数据库配置
        String url = "jdbc:mysql://localhost:3308/employer-recruitment?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai";
        String username = "root";
        String password = "123456"; // 请替换为您的数据库密码

        // 2. 生成代码
        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> {
                    builder.author("zdy") // 设置作者
                            .enableSwagger() // 开启 swagger 模式 (如果需要)
                            .outputDir(System.getProperty("user.dir") + "/src/main/java"); // 指定输出目录
                })
                .packageConfig(builder -> {
                    builder.parent("com.zdy.zhaocaibao") // 设置父包名
                            .entity("entity") // 实体类包名
                            .service("service") // Service 包名
                            .serviceImpl("service.impl") // ServiceImpl 包名
                            .mapper("mapper") // Mapper 包名
                            .xml("mapper.xml") // Mapper XML 包名
                            .controller("controller") // Controller 包名
                            .pathInfo(Collections.singletonMap(OutputFile.xml, System.getProperty("user.dir") + "/src/main/resources/mapper")); // 设置mapperXml生成路径
                })
                .strategyConfig(builder -> {
                    builder.addInclude("application_record", "enterprise", "interview", "job_post", "resume", "sys_dict", "sys_user") // 设置需要生成的表名
                            .addTablePrefix("t_", "c_") // 设置过滤表前缀 (根据实际情况调整，这里示例)
                            
                            // Entity 策略配置
                            .entityBuilder()
                            .enableLombok() // 开启 Lombok
                            .enableTableFieldAnnotation() // 开启字段注解
                            .logicDeleteColumnName("is_deleted") // 逻辑删除字段名
                            .logicDeletePropertyName("isDeleted") // 逻辑删除属性名
                            
                            // Controller 策略配置
                            .controllerBuilder()
                            .enableRestStyle(); // 开启 @RestController
                })
                .templateEngine(new VelocityTemplateEngine()) // 使用Velocity引擎模板
                .execute();
    }
}
