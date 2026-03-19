package com.example.BiteSpeed.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.BiteSpeed.DTO.CustomerRequest;
import com.example.BiteSpeed.DTO.ResponseMaker;
import com.example.BiteSpeed.Service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class MainController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/")
    public ResponseEntity<String> getHellResponseEntity() {
        String message = "Working";
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    @PostMapping("/identify")
    public ResponseEntity<ResponseMaker> createCustomer(@Valid @RequestBody CustomerRequest customerRequest) {
        ResponseMaker rs = customerService.identifyCustomer(customerRequest);
        return new ResponseEntity<>(rs, HttpStatus.OK);
    }

}
