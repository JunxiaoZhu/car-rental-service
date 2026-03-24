package com.rental.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.system.entity.Customer;

public interface CustomerService extends IService<Customer> {
    Customer enrichCustomerMetrics(Customer customer);

    void refreshCustomerMetrics(Long customerId);

    void refreshCustomerMetrics(Long customerId, String reason);
}
