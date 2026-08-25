package com.textile.erp.api;

import com.textile.erp.auth.AuthorizationService;
import com.textile.erp.domain.Customer;
import com.textile.erp.infrastructure.persistence.CustomerEntity;
import com.textile.erp.infrastructure.persistence.CustomerRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CustomerController {

    private final AuthorizationService authorizationService;
    private final CustomerRepository customers;

    public CustomerController(AuthorizationService authorizationService, CustomerRepository customers) {
        this.authorizationService = authorizationService;
        this.customers = customers;
    }

    @GetMapping("/customers")
    public List<CustomerView> listCustomers() {
        authorizationService.currentUser();
        return customers.findAll().stream()
                .map(CustomerEntity::toDomain)
                .map(customer -> new CustomerView(customer.code(), customer.name()))
                .toList();
    }

    @PostMapping("/admin/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerView createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        authorizationService.requirePermission("account:user:update");
        String code = request.code().trim();
        if (customers.existsById(code)) {
            throw new ApiException(HttpStatus.CONFLICT, "CUSTOMER_EXISTS", "客户编码已存在: " + code);
        }
        Customer customer = new Customer(code, request.name().trim(), normalize(request.remark()));
        customers.save(CustomerEntity.fromDomain(customer));
        return new CustomerView(customer.code(), customer.name());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    public record CustomerView(String code, String name) {
    }

    public record CreateCustomerRequest(
            @NotBlank(message = "客户编码不能为空") String code,
            @NotBlank(message = "客户名称不能为空") String name,
            String remark) {
    }
}
