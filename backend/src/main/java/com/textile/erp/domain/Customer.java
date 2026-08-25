package com.textile.erp.domain;

public record Customer(String code, String name, String remark) {

    public Customer(String code, String name) {
        this(code, name, "");
    }
}
