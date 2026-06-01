package com.ash.generator;

import cn.hutool.core.util.StrUtil;
import com.ash.common.mybatis.controller.BaseController;
import com.ash.common.mybatis.entity.BaseEntity;
import com.ash.common.mybatis.service.BaseService;
import com.ash.common.mybatis.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.converts.MySqlTypeConvert;
import com.baomidou.mybatisplus.generator.config.querys.MySqlQuery;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.AbstractTemplateEngine;
import com.baomidou.mybatisplus.generator.keywords.MySqlKeyWordsHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Properties;
import java.util.Scanner;

/**
 * @author Create by whz at 2023/8/6
 */
public class Generator {
    // 数据库连接配置
    private static String JDBC_URL;
    private static String JDBC_USER_NAME;
    private static String JDBC_PASSWORD;

    // 包名
    private static String PACKAGE_NAME;
    
    /**
     * mapper 文件存储路径
     */
    private static String MAPPER_PATH;
    
    /**
     * java文件存储路径
     */
    private static String JAVA_OUT_PATH;
    
    private static final Logger log = LoggerFactory.getLogger(Generator.class);
    
    /**
     * 输入器
     * @param tip
     * @return
     */
    public static String scanner(String tip) {
        Scanner scanner = new Scanner(System.in);
        StringBuilder help = new StringBuilder();
        help.append("请输入").append(tip).append("：");
        System.out.println(help);
        if (scanner.hasNext()) {
            String ipt = scanner.next();
            if (StringUtils.isNotBlank(ipt)) {
                return ipt;
            }
        }
        throw new MybatisPlusException("请输入正确的" + tip + "！");
    }
    
    /**
     * 生成代码入口main方法
     */
    public static void main(String[] args) {
        // 输入表名、模块名等
        String[] tableName = scanner("表名，多个英文逗号分割").split(",");
        String tablePrefix = scanner("需要去掉的前缀");
        String moudleName = scanner("模块名（如：cte-system）");
        String packageName = scanner("包名（如：system，最后默认会加上 com.cftzqinzhou.）");
        
        String midmoudleName = "";
        
        getJdbcInfo();
        
        MAPPER_PATH = moudleName + "\\src\\main\\resources\\mapper\\";
        JAVA_OUT_PATH = moudleName + "\\src\\main\\java";
        PACKAGE_NAME = "com.ash." + packageName;
        
        // 1.数据库配置
        DataSourceConfig.Builder dataSourceConfigBuilder = new DataSourceConfig.Builder(
                JDBC_URL,
                JDBC_USER_NAME,
                JDBC_PASSWORD)
                .dbQuery(new MySqlQuery()).typeConvert(new MySqlTypeConvert())
                .keyWordsHandler(new MySqlKeyWordsHandler());

        // 1.1.快速生成器
        FastAutoGenerator fastAutoGenerator = FastAutoGenerator.create(dataSourceConfigBuilder);

        // 2.全局配置
        // 覆盖已生成文件
        // 不打开生成文件目录
        // 指定输出目录,注意使用反斜杠\
        // 设置注释的作者
        // 设置注释的日期格式
        // 使用java8新的时间类型
        fastAutoGenerator.globalConfig(globalConfigBuilder -> globalConfigBuilder
                .disableOpenDir()
                .enableSwagger()
                .outputDir(JAVA_OUT_PATH)
                .author("generator")
                .commentDate("yyyy/M/d")
                .dateType(DateType.ONLY_DATE)
        );

        // 3.包配置
        // 设置父包名
        // 设置父包模块名
        // 设置MVC下各个模块的包名
        // 设置XML资源文件的目录
        fastAutoGenerator.packageConfig(packageConfigBuilder -> packageConfigBuilder
                .parent(PACKAGE_NAME)
                .entity(StrUtil.isBlank(midmoudleName) ? "entity" : midmoudleName + ".entity")
                .mapper(StrUtil.isBlank(midmoudleName) ? "mapper" : midmoudleName + ".mapper")
                .service(StrUtil.isBlank(midmoudleName) ? "service" : midmoudleName + ".service")
                .serviceImpl(StrUtil.isBlank(midmoudleName) ? "service.impl" : midmoudleName + ".service.impl")
                .controller(StrUtil.isBlank(midmoudleName) ? "controller" : midmoudleName + ".controller")
                .other(StrUtil.isBlank(midmoudleName) ? "pojo" : midmoudleName + ".pojo")
                .pathInfo(Collections.singletonMap(OutputFile.xml, StrUtil.isBlank(midmoudleName) ? MAPPER_PATH : MAPPER_PATH + midmoudleName + "\\"))
        );

        fastAutoGenerator.templateConfig(templateConfigBuilder -> templateConfigBuilder
                .entity("/templates/entity.java")
                .service("/templates/service.java")
                .serviceImpl("/templates/serviceImpl.java")
                .mapper("/templates/mapper.java")
                .xml("/templates/mapper.xml")
                .controller("/templates/controller.java")
        );

        // 4.模板配置
        // 使用Freemarker引擎模板，默认的是Velocity引擎模板
        AbstractTemplateEngine templateEngine = new EnhanceFreemarkerTemplateEngine();
        fastAutoGenerator.templateEngine(templateEngine);

        // 5.注入配置-自定义
        fastAutoGenerator.injectionConfig(injectionConfig -> {
            HashMap<String, String> customFileMap = new HashMap<>();
            customFileMap.put("DTO.java", "/templates/dto.java.ftl");
            customFileMap.put("VO.java", "/templates/vo.java.ftl");
            customFileMap.put("Query.java", "/templates/query.java.ftl");
            injectionConfig.customFile(customFileMap);
        });

        // 6.策略配置
        // 设置需要生成的表名
        // 设置过滤表前缀
        fastAutoGenerator.strategyConfig(strategyConfigBuilder -> strategyConfigBuilder.enableCapitalMode()
                .enableSkipView()
                .disableSqlFilter()
                .addInclude(tableName)
                .addTablePrefix(tablePrefix)
        );

        // 6.1.Entity策略配置
        // 生成实体时生成字段的注解，包括@TableId注解等
        // 数据库表和字段映射到实体的命名策略，为下划线转驼峰
        // 实体名称格式化为%sEntity
        fastAutoGenerator.strategyConfig(strategyConfigBuilder -> strategyConfigBuilder.entityBuilder()
                .enableTableFieldAnnotation()
                .naming(NamingStrategy.underline_to_camel)
                .columnNaming(NamingStrategy.underline_to_camel)
                .formatFileName("%s")
                .superClass(BaseEntity.class)
                .enableLombok()
                .disableSerialVersionUID()
        );

        // 6.2.Controller策略配置
        // 开启生成@RestController控制器
        fastAutoGenerator.strategyConfig(strategyConfigBuilder -> strategyConfigBuilder
                .controllerBuilder()
                .enableRestStyle()
                .superClass(BaseController.class)
        );

        // 6.3.Service策略配置
        // 格式化service接口和实现类的文件名称，去掉默认的ServiceName前面的I
        fastAutoGenerator.strategyConfig(strategyConfigBuilder -> strategyConfigBuilder.serviceBuilder()
                .formatServiceFileName("%sService")
                .superServiceClass(BaseService.class)
                .formatServiceImplFileName("%sServiceImpl")
                .superServiceImplClass(BaseServiceImpl.class)
        );

        // 6.4.Mapper策略配置
        // 格式化 mapper文件名,格式化xml实现类文件名称
        fastAutoGenerator.strategyConfig(strategyConfigBuilder -> strategyConfigBuilder.mapperBuilder()
                .formatMapperFileName("%sMapper")
                .formatXmlFileName("%sMapper")
                .enableMapperAnnotation()
                .enableBaseResultMap()
                .enableBaseColumnList()
        );

        // 7.生成代码
        fastAutoGenerator.execute();
    }
    
    /**
     * 加载 jdbc 配置文件中的数据库连接信息
     */
    private static void getJdbcInfo() {
        Properties properties = new Properties();
        InputStream in = Generator.class.getResourceAsStream("/jdbc.properties");
        try {
            properties.load(in);
            JDBC_URL = properties.getProperty("JDBC_URL");
            JDBC_USER_NAME = properties.getProperty("JDBC_USER_NAME");
            JDBC_PASSWORD = properties.getProperty("JDBC_PASSWORD");
        } catch (Exception e) {
            log.error("读取jdbc.properties文件失败", e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    log.error("关闭jdbc.properties文件失败", e);
                }
            }
        }
    }

}