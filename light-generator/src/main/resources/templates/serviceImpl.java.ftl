package ${package.ServiceImpl};

import ${package.Entity}.${entity};
import ${package.Other}.dto.${entity}DTO;
import ${package.Other}.query.${entity}Query;
import ${package.Other}.vo.${entity}VO;
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.${table.serviceName};
import ${superServiceImplClassPackage};
import org.springframework.stereotype.Service;

/**
* ${table.comment!} 服务实现类
* @author Create by ${author} at ${date}
*/
@Service
public class ${table.serviceImplName} extends ${superServiceImplClass}<${table.mapperName}, ${entity}, ${entity}DTO, ${entity}VO, ${entity}Query> implements ${table.serviceName} {

}
