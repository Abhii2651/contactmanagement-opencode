package com.example.contactmanagement3.contact.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateContactRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Valid
    private List<CreatePhoneNumberRequest> phoneNumbers;

    @Valid
    private List<CreateEmailRequest> emails;
}
