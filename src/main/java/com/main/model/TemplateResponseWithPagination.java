package com.main.model;

public class TemplateResponseWithPagination<T> extends TemplateResponse<T> {
    private Pagination pageable;

    public Pagination getPageable() {
        return pageable;
    }

    public void setPageable(Pagination pageable) {
        this.pageable = pageable;
    }
}
