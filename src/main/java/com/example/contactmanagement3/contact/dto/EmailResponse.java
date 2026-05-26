package com.example.contactmanagement3.contact.dto;

import com.example.contactmanagement3.contact.model.Email;
import com.example.contactmanagement3.contact.model.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
public class EmailResponse {

    private UUID id;
    private String value;
    private Tag tag;

    public static EmailResponse from(Email email) {
        return EmailResponse.builder()
                .id(email.getId())
                .value(email.getValue())
                .tag(email.getTag())
                .build();
    }
}
