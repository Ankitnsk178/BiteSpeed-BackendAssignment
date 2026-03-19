package com.example.BiteSpeed.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.BiteSpeed.Model.Customer;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, Integer> {
    public Optional<List<Customer>> findByEmail(String email);

    public Optional<List<Customer>> findByPhoneNumber(String phoneNumber);

    public Optional<List<Customer>> findByEmailAndPhoneNumber(String email, String phoneNumber);

    public Optional<List<Customer>> findByEmailOrPhoneNumber(String email, String phoneNumber);

    public Optional<List<Customer>> findByLinkedId(Integer id);
}
