package com.retailcore.oms.service;

import com.retailcore.oms.exception.BusinessException;
import com.retailcore.oms.model.Customer;
import com.retailcore.oms.repo.CustomerRepository;
import com.retailcore.oms.request.CustomerRequest;
import com.retailcore.oms.response.CustomerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository repo;

    private CustomerResponse map(Customer c) {
        return new CustomerResponse(c.getCustomerId(), c.getFirstName(), c.getLastName(), c.getEmail(), c.getPhoneNumber(), c.getAddress(), c.isStatus());
    }

    private void apply(Customer c, CustomerRequest r) {
        c.setFirstName(r.firstName());
        c.setLastName(r.lastName());
        c.setEmail(r.email());
        c.setPhoneNumber(r.phoneNumber());
        c.setAddress(r.address());
        c.setStatus(r.status());
    }

    @Transactional
    public CustomerResponse create(CustomerRequest r) {
        Customer c = new Customer();
        apply(c, r);
        return map(repo.save(c));
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return map(repo.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Customer not found")));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> all() {
        return repo.findAll().stream().map(this::map).toList();
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest r) {
        Customer c = repo.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Customer not found"));
        apply(c, r);
        return map(c);
    }
}
