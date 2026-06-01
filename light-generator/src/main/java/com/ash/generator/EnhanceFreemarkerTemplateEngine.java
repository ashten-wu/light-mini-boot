package com.ash.generator;

import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

/**
 * 自定义DTO、Query模版引擎
 * @author Create by whz at 2024/2/19
 */
public class EnhanceFreemarkerTemplateEngine extends FreemarkerTemplateEngine {
    @Override
    protected void outputCustomFile(@NotNull Map<String, String> customFile, @NotNull TableInfo tableInfo, @NotNull Map<String, Object> objectMap) {
        String entityName = tableInfo.getEntityName();
        String otherPath = this.getPathInfo(OutputFile.other);
        customFile.forEach((key, value) -> {
            String outputPath = otherPath;
            switch (key) {
                case "DTO.java": {
                    outputPath = otherPath + File.separator + "dto";
                    break;
                }
                case "VO.java": {
                    outputPath = otherPath + File.separator + "vo";
                    break;
                }
                case "Query.java": {
                    outputPath = otherPath + File.separator + "query";
                    break;
                }
                default: {
                    outputPath = otherPath + File.separator + "other";
                }
            }
            
            String fileName = String.format(outputPath + File.separator + entityName + "%s", key);
            this.outputFile(new File(fileName), objectMap, value, true);
        });
    }
}
