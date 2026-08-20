package com.citics.glxt.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

// 自定义分页拦截器
public class CustomPaginationInnerInterceptor extends PaginationInnerInterceptor {

    public CustomPaginationInnerInterceptor(DbType dbType) {
        super(dbType);
    }

    @Override
    protected void handlerLimit(IPage<?> page) {
        // 此时，mp已完成对total的查询，将total设置成size值，完成对数据的查询
        final long size = page.getSize();
        if (size == 0) {
            page.setSize(page.getTotal());
        }
        super.handlerLimit(page);
    }
}

