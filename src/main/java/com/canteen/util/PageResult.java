package com.canteen.util;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装类
 * @param <T> 数据类型
 */
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 当前页码
    private int pageNum;
    // 每页数量
    private int pageSize;
    // 总记录数
    private long total;
    // 总页数
    private int pages;
    // 数据列表
    private List<T> list;
    // 是否有上一页
    private boolean hasPreviousPage;
    // 是否有下一页
    private boolean hasNextPage;
    // 是否为第一页
    private boolean isFirstPage;
    // 是否为最后一页
    private boolean isLastPage;
    // 导航页码
    private int[] navigatepageNums;
    // 导航第一页
    private int navigateFirstPage;
    // 导航最后一页
    private int navigateLastPage;
    
    // 导航页码数量
    private int navigatePages = 8;
    
    public PageResult() {
    }
    
    public PageResult(List<T> list, int pageNum, int pageSize, long total) {
        this.list = list;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        
        // 计算总页数
        this.pages = (int) ((total + pageSize - 1) / pageSize);
        
        // 计算导航页码
        calcNavigatepageNums();
        
        // 计算页面边界
        calcPageBoundary();
    }
    
    /**
     * 计算导航页码
     */
    private void calcNavigatepageNums() {
        if (pages <= navigatePages) {
            // 总页数小于等于导航页数，显示所有页码
            navigatepageNums = new int[pages];
            for (int i = 0; i < pages; i++) {
                navigatepageNums[i] = i + 1;
            }
        } else {
            // 总页数大于导航页数，需要计算显示哪些页码
            navigatepageNums = new int[navigatePages];
            int startNum = pageNum - navigatePages / 2;
            int endNum = pageNum + navigatePages / 2;
            
            if (startNum < 1) {
                startNum = 1;
                // 前navigatePages页
                for (int i = 0; i < navigatePages; i++) {
                    navigatepageNums[i] = startNum++;
                }
            } else if (endNum > pages) {
                endNum = pages;
                // 最后navigatePages页
                for (int i = navigatePages - 1; i >= 0; i--) {
                    navigatepageNums[i] = endNum--;
                }
            } else {
                // 中间页
                for (int i = 0; i < navigatePages; i++) {
                    navigatepageNums[i] = startNum++;
                }
            }
        }
    }
    
    /**
     * 计算页面边界
     */
    private void calcPageBoundary() {
        // 是否有上一页
        hasPreviousPage = pageNum > 1;
        
        // 是否有下一页
        hasNextPage = pageNum < pages;
        
        // 是否为第一页
        isFirstPage = pageNum == 1;
        
        // 是否为最后一页
        isLastPage = pageNum == pages || pages == 0;
        
        // 导航第一页
        if (navigatepageNums != null && navigatepageNums.length > 0) {
            navigateFirstPage = navigatepageNums[0];
            navigateLastPage = navigatepageNums[navigatepageNums.length - 1];
        }
    }
    
    // Getters and Setters
    public int getPageNum() {
        return pageNum;
    }
    
    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }
    
    public int getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
    
    public long getTotal() {
        return total;
    }
    
    public void setTotal(long total) {
        this.total = total;
    }
    
    public int getPages() {
        return pages;
    }
    
    public void setPages(int pages) {
        this.pages = pages;
    }
    
    public List<T> getList() {
        return list;
    }
    
    public void setList(List<T> list) {
        this.list = list;
    }
    
    public boolean isHasPreviousPage() {
        return hasPreviousPage;
    }
    
    public void setHasPreviousPage(boolean hasPreviousPage) {
        this.hasPreviousPage = hasPreviousPage;
    }
    
    public boolean isHasNextPage() {
        return hasNextPage;
    }
    
    public void setHasNextPage(boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }
    
    public boolean isFirstPage() {
        return isFirstPage;
    }
    
    public void setFirstPage(boolean firstPage) {
        isFirstPage = firstPage;
    }
    
    public boolean isLastPage() {
        return isLastPage;
    }
    
    public void setLastPage(boolean lastPage) {
        isLastPage = lastPage;
    }
    
    public int[] getNavigatepageNums() {
        return navigatepageNums;
    }
    
    public void setNavigatepageNums(int[] navigatepageNums) {
        this.navigatepageNums = navigatepageNums;
    }
    
    public int getNavigateFirstPage() {
        return navigateFirstPage;
    }
    
    public void setNavigateFirstPage(int navigateFirstPage) {
        this.navigateFirstPage = navigateFirstPage;
    }
    
    public int getNavigateLastPage() {
        return navigateLastPage;
    }
    
    public void setNavigateLastPage(int navigateLastPage) {
        this.navigateLastPage = navigateLastPage;
    }
    
    public int getNavigatePages() {
        return navigatePages;
    }
    
    public void setNavigatePages(int navigatePages) {
        this.navigatePages = navigatePages;
    }
}
