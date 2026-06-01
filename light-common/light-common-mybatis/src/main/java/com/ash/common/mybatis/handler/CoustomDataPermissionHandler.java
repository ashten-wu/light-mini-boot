package com.ash.common.mybatis.handler;

import com.ash.common.core.domain.login.LoginUser;
import com.ash.common.mybatis.annotation.DataColunm;
import com.ash.common.mybatis.annotation.DataPermission;
import com.ash.common.mybatis.enums.DataSqlJoin;
import com.ash.common.mybatis.enums.DataSqlOperator;
import com.ash.common.satoken.domain.LoginHelper;
import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import net.sf.jsqlparser.expression.DateValue;
import net.sf.jsqlparser.expression.DoubleValue;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.NullValue;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.GreaterThan;
import net.sf.jsqlparser.expression.operators.relational.GreaterThanEquals;
import net.sf.jsqlparser.expression.operators.relational.LikeExpression;
import net.sf.jsqlparser.expression.operators.relational.MinorThan;
import net.sf.jsqlparser.expression.operators.relational.MinorThanEquals;
import net.sf.jsqlparser.expression.operators.relational.NotEqualsTo;
import net.sf.jsqlparser.schema.Column;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 数据权限处理器
 * @author wuzw
 * @since 2025/10/20
 */
public class CoustomDataPermissionHandler implements DataPermissionHandler {
    
    @Override
    public Expression getSqlSegment(Expression where, String mappedStatementId) {
        try {
            // 先获取到 Mapper 名，mappedStatementId 为 Mapper.方法名
            String mapperName = mappedStatementId.substring(0, mappedStatementId.lastIndexOf("."));
            Class<?> mapperClazz = Class.forName(mapperName);  // 根据接口名获取反射对象
            
            // 获取 Mapper 方法名
            String methodName = mappedStatementId.substring(mappedStatementId.lastIndexOf(".") + 1);
            Method[] methods = mapperClazz.getMethods(); // 获取所有方(包括获取到父类、接口的方法)
            
            for (Method method : methods) {
                if (method.getName().equals(methodName)) {
                    // 判断方法是否含有权限注解
                    if (method.isAnnotationPresent(DataPermission.class)) {
                        DataPermission annotation = method.getAnnotation(DataPermission.class);
                        if (annotation == null) {
                            return where;
                        }
                        boolean enable = annotation.enable();
                        if (!enable) return where;
                        
                        DataColunm[] colunms = annotation.value(); // 获取字段信息
                        DataSqlJoin dataSqlJoin = annotation.joinStr();
                        for (DataColunm colunm : colunms) {
                            String fieldName = colunm.field(); // java 字段
                            String colunmName = colunm.colunm(); // 数据库字段
                            DataSqlOperator operator = colunm.operator(); // sql 符号
                            
                            // 获取当前登录用户信息
                            LoginUser loginUser = LoginHelper.getLoginUser();
                            if (loginUser == null) {
                                return where;
                            }
                            Class<LoginUser> loginUserClass = LoginUser.class;
                            
                            // 获取字段值
                            Field field = loginUserClass.getDeclaredField(fieldName);
                            field.setAccessible(true);
                            Object fieldValue = field.get(loginUser);
                            
                            Expression newExpression = buildSql(colunmName, operator, fieldValue);
                            if (newExpression != null) {
                                if (dataSqlJoin == DataSqlJoin.AND) {
                                    where = new AndExpression(where, newExpression);
                                } else if (dataSqlJoin == DataSqlJoin.OR) {
                                    where = new OrExpression(where, newExpression);
                                }
                            }
                        }
                        break;
                    }
                }
            }
            return where;
        } catch (Exception e) {
            e.printStackTrace();
            return where;
        }
    }
    
    /**
     * 构建条件 sql
     * @param columnName
     * @param operator
     * @param fieldValue
     * @return
     */
    private Expression buildSql(String columnName, DataSqlOperator operator, Object fieldValue) {
        if (fieldValue == null) {
            return null;
        }
        
        switch (operator) {
            case EQUAL: {
                EqualsTo expression = new EqualsTo();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case NOT_EQUAL: {
                NotEqualsTo expression = new NotEqualsTo();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case GREATER_THAN: {
                GreaterThan expression = new GreaterThan();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case LESS_THAN: {
                MinorThan expression = new MinorThan();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case GREATER_THAN_OR_EQUAL: {
                GreaterThanEquals expression = new GreaterThanEquals();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case LESS_THAN_OR_EQUAL: {
                MinorThanEquals expression = new MinorThanEquals();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case LIKE: {
                LikeExpression expression = new LikeExpression();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                return expression;
            }
            case NOT_LIKE: {
                LikeExpression expression = new LikeExpression();
                expression.setLeftExpression(new Column(columnName));
                expression.setRightExpression(buildValue(fieldValue));
                expression.setNot(true);
                return expression;
            }
            default: {
                return null;
            }
        }
    }
    
    /**
     * 构建sql值
     * @param value
     * @return
     */
    private Expression buildValue(Object value) {
        if (value == null) {
            return new NullValue();
        }
        
        if (value instanceof String) {
            String str = (String) value;
            
            // StringValue 需要带引号，例如 'abc'
            return new StringValue("'" + str + "'");
        }
        
        if (value instanceof Integer || value instanceof Long) {
            return new LongValue(value.toString());
        }
        
        if (value instanceof Double || value instanceof Float) {
            return new DoubleValue(value.toString());
        }
        
        if (value instanceof Boolean) {
            boolean boolVal = Boolean.valueOf(value.toString());
            
            // 可以根据业务转为 1/0 或 true/false
            return new StringValue("'" + boolVal + "'");
        }
        
        if (value instanceof Date) {
            Date date = (Date) value;
            
            // DateValue 需要单引号
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return new DateValue("'" + sdf.format(date) + "'");
        }
        
        if (value instanceof LocalDate) {
            LocalDate localDate = (LocalDate) value;
            return new DateValue("'" + localDate + "'");
        }
        
        if (value instanceof LocalDateTime) {
            LocalDateTime localDateTime = (LocalDateTime) value;
            return new StringValue("'" + localDateTime + "'");
        }
        
        // 兜底：转字符串
        return new StringValue("'" + value + "'");
    }
}
