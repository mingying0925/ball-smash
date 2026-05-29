package com.itheima.ball.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页数据传输对象.
 * 用于统一分页响应格式.
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageDTO<T> {
    
    /** 当前页数据列表. */
    private List<T> content;
    
    /** 当前页码（从0开始）. */
    private int pageNumber;
    
    /** 每页大小. */
    private int pageSize;
    
    /** 总元素数. */
    private long totalElements;
    
    /** 总页数. */
    private int totalPages;
    
    /** 是否是第一页. */
    private boolean first;
    
    /** 是否是最后一页. */
    private boolean last;
    
    /** 是否有下一页. */
    private boolean hasNext;
    
    /** 是否有上一页. */
    private boolean hasPrevious;
    
    /**
     * 从Spring Data Page对象转换.
     * @param page Spring Data Page对象
     * @param <T> 元素类型
     * @return PageDTO
     */
    public static <T> PageDTO<T> fromPage(final Page<T> page) {
        return PageDTO.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
    
    /**
     * 从Spring Data Page对象转换，支持元素类型转换.
     * @param page Spring Data Page对象
     * @param converter 元素转换器
     * @param <S> 源元素类型
     * @param <T> 目标元素类型
     * @return PageDTO
     */
    public static <S, T> PageDTO<T> fromPage(final Page<S> page, final Function<S, T> converter) {
        List<T> content = page.getContent().stream()
                .map(converter)
                .collect(Collectors.toList());
        
        return PageDTO.<T>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
    
    /**
     * 创建空分页.
     * @param pageNumber 页码
     * @param pageSize 每页大小
     * @param <T> 元素类型
     * @return 空PageDTO
     */
    public static <T> PageDTO<T> empty(final int pageNumber, final int pageSize) {
        return PageDTO.<T>builder()
                .content(List.of())
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .totalElements(0)
                .totalPages(0)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
}
