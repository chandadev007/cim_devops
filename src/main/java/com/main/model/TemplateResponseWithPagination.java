package com.main.model;

public class TemplateResponseWithPagination<T> {
    private String error;
    private String errorDetail;
    private T data;
    private Pagination pageable;

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Pagination getPageable() {
        return pageable;
    }

    public void setPageable(Pagination pageable) {
        this.pageable = pageable;
    }
}
