package com.example.contactmanagement3.contact.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateContactRequest {

    private String firstName;
    private String lastName;
    private List<CreatePhoneNumberRequest> phoneNumbers;
    private List<CreateEmailRequest> emails;
}
