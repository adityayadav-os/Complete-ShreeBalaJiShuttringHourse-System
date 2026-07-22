package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepo customerRepo;

    public List<CustomerEntity> findByAll() {
        return customerRepo.findAll();
    }

    public CustomerEntity findById(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id = " + id));
    }

    public CustomerEntity addCustomer(CustomerEntity customer) {
        customer.setId(null);
        return customerRepo.save(customer);
    }

    public CustomerEntity updateCustomer(Long id, CustomerEntity update) {
        CustomerEntity existing = findById(id);
        existing.setName(update.getName());
        existing.setAddress(update.getAddress());
        existing.setPhone(update.getPhone());
        existing.setFatherName(update.getFatherName());
        return customerRepo.save(existing);
    }

    public void deleteCustomer(Long id) {
        CustomerEntity existing = findById(id);
        customerRepo.delete(existing);
    }
}
