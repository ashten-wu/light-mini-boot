package com.ash.common.mybatis.page;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.Collections;

/**
 * 分页结果
 */
@Setter
@Getter
public class PageData<T> {

    @ApiModelProperty("数据列表")
    private Collection<T> list;

    @ApiModelProperty("数据总数")
    private Long total;

    @ApiModelProperty("总页数")
    private Long pages;
    
    /**
     * 初始化分页结果
     * @param list
     * @param total
     * @param pages
     */
    public PageData(Collection<T> list, Long total, Long pages) {
        this.list = list;
        this.total = total;
        this.pages = pages;
    }

    private PageData() {}

    /**
     * 返回空的分页
     * @return 空的分页
     */
    public static <T> PageData<T> emptyData() {
        return new PageData<>(Collections.emptyList(), 0L, 0L);
    }

    /**
     * 分页信息
     * @param list 列表
     * @param total 总数
     * @param pages 总页数
     * @return 分页信息
     */
    public static <T> PageData<T> data(Collection<T> list, long total, long pages) {
        return new PageData<>(list, total, pages);
    }

    /**
     * 分页信息
     * @param page {@link IPage}
     * @return 分页信息
     */
    public static <T> PageData<T> data(IPage<T> page) {
        return new PageData<>(page.getRecords(), page.getTotal(), page.getPages());
    }
}
