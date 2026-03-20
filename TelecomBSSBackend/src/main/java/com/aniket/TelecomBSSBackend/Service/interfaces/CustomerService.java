package com.aniket.TelecomBSSBackend.Service.interfaces;

import com.aniket.TelecomBSSBackend.DTO.CustomerDTO;
import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.CustomerStatus;
import com.aniket.TelecomBSSBackend.ResponseDTO.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {

    CustomerResponseDTO createCustomer(CustomerDTO customerDTO);

    CustomerResponseDTO getCustomerById(Long customerId);

    List<CustomerResponseDTO> getAllCustomers();

    CustomerResponseDTO updateCustomer(Long customerId, CustomerDTO customerDTO);

    void updateStatus(Long customerId, String status);

}
