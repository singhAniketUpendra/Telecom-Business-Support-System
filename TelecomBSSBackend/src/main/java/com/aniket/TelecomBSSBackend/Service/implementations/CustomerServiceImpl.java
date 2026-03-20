package com.aniket.TelecomBSSBackend.Service.implementations;

import com.aniket.TelecomBSSBackend.DTO.CustomerDTO;
import com.aniket.TelecomBSSBackend.Entity.Customer;
import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.CustomerStatus;
import com.aniket.TelecomBSSBackend.Exceptions.DuplicateResourceException;
import com.aniket.TelecomBSSBackend.Exceptions.ResourceNotFoundException;
import com.aniket.TelecomBSSBackend.Repositry.CustomerRepositry;
import com.aniket.TelecomBSSBackend.ResponseDTO.CustomerResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepositry customerRepository;

    @Override
    public CustomerResponseDTO createCustomer(CustomerDTO customerDTO) {

        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (customerRepository.existsByPhoneNumber(customerDTO.getPhoneNumber())) {
            throw new DuplicateResourceException("Phone number already exists");
        }

        Customer customer = Customer.builder()
                .name(customerDTO.getName())
                .email(customerDTO.getEmail())
                .phoneNumber(customerDTO.getPhoneNumber())
                .customerType(customerDTO.getCustomerType())
                .status(CustomerStatus.ACTIVE)
                .build();

        Customer saved =  customerRepository.save(customer);
        return mapToResponseDTO(saved);
    }

    @Override
    public CustomerResponseDTO getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + customerId));
        return mapToResponseDTO(customer);
    }

    @Override
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepository
                .findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    public CustomerResponseDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {

        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + customerId));


        //
        String newEmail = customerDTO.getEmail();
        if (!existingCustomer.getEmail().equalsIgnoreCase(newEmail)
                && customerRepository.existsByEmail(newEmail)) {
            throw new DuplicateResourceException("Email already exists");
        }


        String newPhone = customerDTO.getPhoneNumber();
        if (!existingCustomer.getPhoneNumber().equals(newPhone)
                && customerRepository.existsByPhoneNumber(newPhone)) {
            throw new DuplicateResourceException("Phone number already exists");
        }

        existingCustomer.setName(customerDTO.getName());
        existingCustomer.setEmail(newEmail);
        existingCustomer.setPhoneNumber(newPhone);
        existingCustomer.setCustomerType(customerDTO.getCustomerType());

        Customer saved = customerRepository.save(existingCustomer);
        return mapToResponseDTO(saved);

    }

    @Override
    public void updateStatus(Long customerId, String status) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + customerId));

        CustomerStatus customerStatus =
                CustomerStatus.valueOf(status.toUpperCase());

        customer.setStatus(customerStatus);
        customerRepository.save(customer);
    }

    private CustomerResponseDTO mapToResponseDTO(Customer customer) {
        return CustomerResponseDTO.builder()
                .customerId(customer.getCustomerId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .customerType(customer.getCustomerType())
                .status(customer.getStatus())
                .build();
    }

}
