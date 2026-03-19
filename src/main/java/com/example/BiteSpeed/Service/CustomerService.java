package com.example.BiteSpeed.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.BiteSpeed.DTO.Contact;
import com.example.BiteSpeed.DTO.CustomerRequest;
import com.example.BiteSpeed.DTO.ResponseMaker;
import com.example.BiteSpeed.Exceptions.InvalidRequestException;
import com.example.BiteSpeed.Model.Customer;
import com.example.BiteSpeed.Model.Precendence;
import com.example.BiteSpeed.Repository.CustomerRepo;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepo customerRepo;

    public ResponseMaker identifyCustomer(CustomerRequest customerRequest) {

        if (customerRequest.getEmail() == null && customerRequest.getPhoneNumber() == null)
            throw new InvalidRequestException("Both the values are null");

        List<Customer> list = customerRepo
                .findByEmailAndPhoneNumber(customerRequest.getEmail(), customerRequest.getPhoneNumber()).get();

        List<Customer> list1 = customerRepo.findByEmail(customerRequest.getEmail()).get();
        List<Customer> list2 = customerRepo.findByPhoneNumber(customerRequest.getPhoneNumber()).get();

        // Case 1: When Neither Email nor Phone Number matches (Creating a new entry)
        if (list1.isEmpty() && list2.isEmpty()) {
            Customer cs = new Customer();
            cs.setEmail(customerRequest.getEmail());
            cs.setPhoneNumber(customerRequest.getPhoneNumber());
            cs.setLinkPrecendence(Precendence.primary);
            cs = customerRepo.save(cs);

            Contact contact = new Contact();
            contact.setPrimaryContactId(cs.getId());
            contact.setEmails(Set.of(cs.getEmail()));
            contact.setPhoneNumbers(Set.of(cs.getPhoneNumber()));
            contact.setSecondaryContactIds(new LinkedHashSet<>());

            ResponseMaker rs = new ResponseMaker();
            rs.setContact(contact);

            return rs;
        }

        // Case 2: when the phone number and email both matches to a single entry.
        if (!list.isEmpty()) {
            Customer cs = list.get(0);

            Set<Integer> secContactId = new LinkedHashSet<>();
            Set<String> emails = new LinkedHashSet<>();
            Set<String> pNumbers = new LinkedHashSet<>();
            emails.add(cs.getEmail());
            pNumbers.add(cs.getPhoneNumber());

            for (Customer customer : list1) {
                pNumbers.add(customer.getPhoneNumber());
                if (cs.getId() != customer.getId())
                    secContactId.add(customer.getId());
            }

            for (Customer customer : list2) {
                emails.add(customer.getEmail());
                if (cs.getId() != customer.getId())
                    secContactId.add(customer.getId());
            }

            Customer primary = cs;

            List<Customer> primaryRelated = customerRepo.findByLinkedId(primary.getId()).get();

            for (Customer customer : primaryRelated) {
                emails.add(customer.getEmail());
                pNumbers.add(customer.getPhoneNumber());
                secContactId.add(customer.getId());
            }

            Contact contact = new Contact();
            contact.setPrimaryContactId(cs.getId());
            contact.setEmails(emails);
            contact.setPhoneNumbers(pNumbers);
            contact.setSecondaryContactIds(secContactId);

            ResponseMaker rs = new ResponseMaker();
            rs.setContact(contact);

            return rs;
        }

        // Case 3: When Email already exists but phone number does not.
        if (!list1.isEmpty() && list2.isEmpty()) {
            Customer primary = null;

            for (Customer cs : list1) {
                if (cs.getLinkedId() == null) {
                    primary = cs;
                    break;
                }
            }

            Customer newCustomer = new Customer();
            newCustomer.setEmail(customerRequest.getEmail());
            newCustomer.setPhoneNumber(customerRequest.getPhoneNumber());
            newCustomer.setLinkedId(primary.getId());
            newCustomer.setLinkPrecendence(Precendence.secondary);
            newCustomer = customerRepo.save(newCustomer);

            Set<Integer> secContactId = new LinkedHashSet<>();
            Set<String> emails = new LinkedHashSet<>();
            Set<String> pNumbers = new LinkedHashSet<>();
            emails.add(primary.getEmail());
            pNumbers.add(primary.getPhoneNumber());
            pNumbers.add(newCustomer.getPhoneNumber());
            secContactId.add(newCustomer.getId());

            for (Customer cs : list1) {
                pNumbers.add(cs.getPhoneNumber());
                if (cs.getId() != primary.getId())
                    secContactId.add(cs.getId());
            }

            List<Customer> primaryRelated = customerRepo.findByLinkedId(primary.getId()).get();

            for (Customer customer : primaryRelated) {
                emails.add(customer.getEmail());
                pNumbers.add(customer.getPhoneNumber());
                secContactId.add(customer.getId());
            }

            Contact contact = new Contact();
            contact.setPrimaryContactId(primary.getId());
            contact.setEmails(emails);
            contact.setPhoneNumbers(pNumbers);
            contact.setSecondaryContactIds(secContactId);

            ResponseMaker rs = new ResponseMaker();
            rs.setContact(contact);

            return rs;
        }

        // Case 4: When Phone Number already exists but email does not.
        if (list1.isEmpty() && !list2.isEmpty()) {
            Customer primary = null;

            for (Customer cs : list2) {
                if (cs.getLinkedId() == null) {
                    primary = cs;
                    break;
                }
            }

            Customer newCustomer = new Customer();
            newCustomer.setEmail(customerRequest.getEmail());
            newCustomer.setPhoneNumber(customerRequest.getPhoneNumber());
            newCustomer.setLinkedId(primary.getId());
            newCustomer.setLinkPrecendence(Precendence.secondary);
            newCustomer = customerRepo.save(newCustomer);

            Set<Integer> secContactId = new LinkedHashSet<>();
            Set<String> emails = new LinkedHashSet<>();
            Set<String> pNumbers = new LinkedHashSet<>();
            emails.add(primary.getEmail());
            emails.add(newCustomer.getEmail());
            pNumbers.add(primary.getPhoneNumber());
            secContactId.add(newCustomer.getId());

            for (Customer cs : list2) {
                emails.add(cs.getEmail());
                if (cs.getId() != primary.getId())
                    secContactId.add(cs.getId());
            }

            List<Customer> primaryRelated = customerRepo.findByLinkedId(primary.getId()).get();

            for (Customer customer : primaryRelated) {
                emails.add(customer.getEmail());
                pNumbers.add(customer.getPhoneNumber());
                secContactId.add(customer.getId());
            }

            Contact contact = new Contact();
            contact.setPrimaryContactId(primary.getId());
            contact.setEmails(emails);
            contact.setPhoneNumbers(pNumbers);
            contact.setSecondaryContactIds(secContactId);

            ResponseMaker rs = new ResponseMaker();
            rs.setContact(contact);

            return rs;
        }

        // Case 5: When email and phone number both exists but in different contact
        if (!list1.isEmpty() && !list2.isEmpty()) {
            Customer ePrimary = null;
            Customer pPrimary = null;

            for (Customer customer : list1) {
                if (customer.getLinkedId() == null) {
                    ePrimary = customer;
                    break;
                }
            }

            for (Customer customer : list2) {
                if (customer.getLinkedId() == null) {
                    pPrimary = customer;
                    break;
                }
            }

            Customer primary = pPrimary, secondary = ePrimary;

            Set<Integer> secContactId = new LinkedHashSet<>();
            Set<String> emails = new LinkedHashSet<>();
            Set<String> pNumbers = new LinkedHashSet<>();

            if (primary == null || secondary == null) {
                if (primary == null)
                    primary = secondary;
            } else {
                if (ePrimary.getCreatedAt().isBefore(pPrimary.getCreatedAt())) {
                    primary = ePrimary;
                    secondary = pPrimary;
                }

                List<Customer> secRelated = customerRepo
                        .findByEmailOrPhoneNumber(secondary.getEmail(), secondary.getPhoneNumber()).get();

                for (Customer customer : secRelated) {
                    if (customer.getLinkedId() != primary.getId()) {
                        Customer tempCust = customer;
                        tempCust.setLinkPrecendence(Precendence.secondary);
                        tempCust.setLinkedId(primary.getId());
                        customerRepo.save(tempCust);
                    }
                }

                for (Customer customer : list1) {
                    emails.add(customer.getEmail());
                    pNumbers.add(customer.getPhoneNumber());
                    if (customer.getId() != primary.getId()) {
                        secContactId.add(customer.getId());
                        if (customer.getLinkedId() != primary.getId()) {
                            Customer tempCust = customer;
                            tempCust.setLinkPrecendence(Precendence.secondary);
                            tempCust.setLinkedId(primary.getId());
                            customerRepo.save(tempCust);
                        }
                    }
                }

                for (Customer customer : list2) {
                    emails.add(customer.getEmail());
                    pNumbers.add(customer.getPhoneNumber());
                    if (customer.getId() != primary.getId()) {
                        secContactId.add(customer.getId());
                        if (customer.getLinkedId() != primary.getId()) {
                            Customer tempCust = customer;
                            tempCust.setLinkPrecendence(Precendence.secondary);
                            tempCust.setLinkedId(primary.getId());
                            customerRepo.save(tempCust);
                        }
                    }
                }
            }

            List<Customer> primaryRelated = customerRepo.findByLinkedId(primary.getId()).get();

            for (Customer customer : primaryRelated) {
                emails.add(customer.getEmail());
                pNumbers.add(customer.getPhoneNumber());
                secContactId.add(customer.getId());
            }

            Contact contact = new Contact();
            contact.setPrimaryContactId(primary.getId());
            contact.setEmails(emails);
            contact.setPhoneNumbers(pNumbers);
            contact.setSecondaryContactIds(secContactId);

            ResponseMaker rs = new ResponseMaker();
            rs.setContact(contact);

            return rs;
        }

        return new ResponseMaker();
    }

}
