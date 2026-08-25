package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.Customer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class CustomerEntity {

    @Id
    @Column(name = "code", nullable = false, length = 32)
    private String code;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "remark", length = 255)
    private String remark;

    protected CustomerEntity() {
    }

    public static CustomerEntity fromDomain(Customer customer) {
        CustomerEntity entity = new CustomerEntity();
        entity.code = customer.code();
        entity.name = customer.name();
        entity.remark = customer.remark();
        return entity;
    }

    public Customer toDomain() {
        return new Customer(code, name, remark == null ? "" : remark);
    }
}
