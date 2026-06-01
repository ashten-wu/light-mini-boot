package com.ash.common.mybatis.controller;

import com.ash.common.core.domain.R;
import com.ash.common.core.domain.dto.BaseDTO;
import com.ash.common.core.domain.vo.BaseVO;
import com.ash.common.core.validation.AddGroup;
import com.ash.common.core.validation.UpdateGroup;
import com.ash.common.mybatis.entity.BaseEntity;
import com.ash.common.mybatis.page.PageData;
import com.ash.common.mybatis.page.PageQuery;
import com.ash.common.mybatis.service.BaseService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 基础 Controller
 * @author wuzw
 * @since 2026/5/15
 */
public abstract class BaseController <T extends BaseEntity, S extends BaseService<T, D, V, Q>, D extends BaseDTO, V extends BaseVO, Q extends PageQuery> {
    
    @SuppressWarnings("all")
    @Autowired
    private S service;
    
    public BaseController() {
    }
    
    protected S getService() {
        return this.service;
    }
    
    @ApiOperation("获取")
    @GetMapping("{id}")
    public R<V> get(@PathVariable Long id) {
        T entity = service.getById(id);
        if (entity == null) {
            throw new RuntimeException("数据不存在");
        }
        return R.ok("操作成功", service.afterQueryHandler(entity));
    }
    
    @ApiOperation("删除")
    @DeleteMapping("{id}")
    public R<Boolean> delete(@PathVariable Long id) {
        return R.ok("操作成功", service.removeById(id));
    }
    
    @ApiOperation("添加")
    @PostMapping
    public R<V> add(@Validated(AddGroup.class) @RequestBody D dto) {
        return R.ok("操作成功", service.add(dto));
    }
    
    @ApiOperation("更新")
    @PutMapping
    public R<V> update(@Validated(UpdateGroup.class) @RequestBody D dto) {
        return R.ok("操作成功", service.updateById(dto));
    }
    
    @ApiOperation("分页")
    @GetMapping("page")
    public R<PageData<V>> page(Q query) {
        return R.ok("操作成功", service.page(query));
    }
    
    @ApiOperation("列表")
    @GetMapping("list")
    public R<List<V>> list(Q query) {
        return R.ok("操作成功", service.list(query));
    }
}
