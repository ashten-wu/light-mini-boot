package ${package.Service};

import ${package.Entity}.${entity};
import ${superServiceClassPackage};
import ${package.Other}.dto.${entity}DTO;
import ${package.Other}.query.${entity}Query;
import ${package.Other}.vo.${entity}VO;

/**
* ${table.comment!} 服务类
* @author Create by ${author} at ${date}
*/
<#if kotlin>
interface ${table.serviceName} : ${superServiceClass}<${entity}>
<#else>
public interface ${table.serviceName} extends ${superServiceClass}<${entity}, ${entity}DTO, ${entity}VO, ${entity}Query> {

}
</#if>
