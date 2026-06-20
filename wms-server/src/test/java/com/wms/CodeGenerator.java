package com.wms.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;

import java.sql.Types;
import java.util.Collections;

public class CodeGenerator {
    public static void main(String[] args) {
        FastAutoGenerator.create(
                "jdbc:mysql://localhost:3306/warehouse_db?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=Asia/Shanghai",
                "root", "root")
                .globalConfig(builder -> builder
                        .author("wms")
                        .outputDir(System.getProperty("user.dir") + "/src/main/java")
                        .commentDate("yyyy-MM-dd")
                        .disableOpenDir())
                .dataSourceConfig(builder -> builder
                        .typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
                            if (metaInfo.getJdbcType().getTYPE_CODE() == Types.TINYINT) {
                                return DbColumnType.INTEGER;
                            }
                            return typeRegistry.getColumnType(metaInfo);
                        }))
                .packageConfig(builder -> {
                    builder.parent("com.wms.module")
                            .entity("entity")
                            .mapper("mapper")
                            .service("service")
                            .serviceImpl("service.impl")
                            .controller("controller")
                            .pathInfo(Collections.singletonMap(OutputFile.xml,
                                    System.getProperty("user.dir") + "/src/main/resources/mapper"));
                })
                .strategyConfig(builder -> builder
                        .addTablePrefix("t_")
                        .entityBuilder()
                        .enableLombok()
                        .enableTableFieldAnnotation()
                        .controllerBuilder()
                        .enableRestStyle()
                        .serviceBuilder()
                        .formatServiceFileName("%sService"))
                .strategyConfig(builder -> builder
                        .addInclude(
                                "t_role", "t_permission", "t_role_permission",
                                "t_user", "t_user_role", "t_operation_log",
                                "t_product_category", "t_warehouse_location", "t_product",
                                "t_stock", "t_inbound_order", "t_outbound_order",
                                "t_borrow_record", "t_inventory_check"))
                .execute();
    }
}
