package com.example.BiteSpeed.DTO;

import java.util.Set;

import lombok.Data;

@Data
public class Contact {
    private Integer primaryContactId;
    private Set<String> emails;
    private Set<String> phoneNumbers;
    private Set<Integer> secondaryContactIds;
}
