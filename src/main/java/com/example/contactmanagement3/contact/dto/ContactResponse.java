package com.example.contactmanagement3.contact.dto;

import com.example.contactmanagement3.contact.model.Contact;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
public class ContactResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private List<PhoneNumberResponse> phoneNumbers;
    private List<EmailResponse> emails;

    public static ContactResponse from(Contact contact) {
        return ContactResponse.builder()
                .id(contact.getId())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .phoneNumbers(contact.getPhoneNumbers().stream()
                        .map(PhoneNumberResponse::from)
                        .toList())
                .emails(contact.getEmails().stream()
                        .map(EmailResponse::from)
                        .toList())
                .build();
    }
}
