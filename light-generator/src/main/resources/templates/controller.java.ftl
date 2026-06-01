package ${package.Controller};

import org.springframework.web.bind.annotation.RequestMapping;
<#if restControllerStyle>
import org.springframework.web.bind.annotation.RestController;
<#else>
import org.springframework.stereotype.Controller;
</#if>
<#if superControllerClassPackage??>
    import ${superControllerClassPackage};
</#if>
import io.swagger.annotations.Api;
import ${package.Entity}.${entity};
import ${package.Other}.dto.${entity}DTO;
import ${package.Other}.query.${entity}Query;
import ${package.Other}.vo.${entity}VO;
import ${package.Service}.${table.serviceName};

/**
* ${table.comment!} 请求类
* @author Create by ${author} at ${date}
*/
@Api(tags = "${table.comment!}")
@RestController
@RequestMapping("<#if package.ModuleName?? && package.ModuleName != "">/${package.ModuleName}</#if>/<#if controllerMappingHyphenStyle>${controllerMappingHyphen}<#else>${table.entityPath}</#if>")
<#if superControllerClass??>
public class ${table.controllerName} extends ${superControllerClass}<${entity}, ${table.serviceName}, ${entity}DTO, ${entity}VO, ${entity}Query> {
<#else>
public class ${table.controllerName} {
</#if>

}
