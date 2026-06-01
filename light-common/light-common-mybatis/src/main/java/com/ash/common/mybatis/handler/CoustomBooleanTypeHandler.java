package com.ash.common.mybatis.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 自定义整型（数据库）-布尔型（Java）类型转换器
 * @author wuzw
 * @since 2025/2/18
 */
public class CoustomBooleanTypeHandler extends BaseTypeHandler<Boolean> {
    
    @Override
    public void setNonNullParameter(PreparedStatement preparedStatement, int i, Boolean aBoolean, JdbcType jdbcType) throws SQLException {
        preparedStatement.setInt(i, aBoolean ? 1 : 0);
    }
    
    @Override
    public Boolean getNullableResult(ResultSet resultSet, String s) throws SQLException {
        int value = resultSet.getInt(s);
        return value == 1;
    }
    
    @Override
    public Boolean getNullableResult(ResultSet resultSet, int i) throws SQLException {
        int value = resultSet.getInt(i);
        return value == 1;
    }
    
    @Override
    public Boolean getNullableResult(CallableStatement callableStatement, int i) throws SQLException {
        int value = callableStatement.getInt(i);
        return value == 1;
    }
}
