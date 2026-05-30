package cn.edu.lntu.childsys.common;

import lombok.Data;

/**
 * 分页查询参数
 */
@Data
public class PageQuery {
    
    /**
     * 当前页码，默认1
     */
    private Long current = 1L;
    
    /**
     * 每页大小，默认10
     */
    private Long size = 10L;
    
    /**
     * 排序字段
     */
    private String orderBy;
    
    /**
     * 是否升序，默认降序
     */
    private Boolean asc = false;
}
