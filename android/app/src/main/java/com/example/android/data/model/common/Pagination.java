package com.example.android.data.model.common;

import com.google.gson.annotations.SerializedName;

/**
 * Pagination model - pagination info for list responses
 */
public class Pagination {

    @SerializedName("page")
    private int page;

    @SerializedName("limit")
    private int limit;

    @SerializedName("total")
    private int total;

    @SerializedName("totalPages")
    private int totalPages;

    @SerializedName("hasNextPage")
    private boolean hasNextPage;

    @SerializedName("hasPrevPage")
    private boolean hasPrevPage;

    // Constructor
    public Pagination() {}

    // Getters and Setters
    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isHasNextPage() {
        return hasNextPage;
    }

    public void setHasNextPage(boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    public boolean isHasPrevPage() {
        return hasPrevPage;
    }

    public void setHasPrevPage(boolean hasPrevPage) {
        this.hasPrevPage = hasPrevPage;
    }

    // Helper methods
    public boolean canLoadMore() {
        return hasNextPage;
    }

    public boolean isFirstPage() {
        return page <= 1;
    }

    public boolean isLastPage() {
        return page >= totalPages;
    }

    public int getNextPage() {
        return hasNextPage ? page + 1 : page;
    }

    public int getPrevPage() {
        return hasPrevPage ? page - 1 : page;
    }

    public String getPageInfo() {
        return page + "/" + totalPages;
    }

    public int getStartIndex() {
        return (page - 1) * limit + 1;
    }

    public int getEndIndex() {
        return Math.min(page * limit, total);
    }
}
