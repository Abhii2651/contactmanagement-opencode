package com.example.contactmanagement3.contact.dto;

import com.example.contactmanagement3.contact.model.PhoneNumber;
import com.example.contactmanagement3.contact.model.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
public class PhoneNumberResponse {

    private UUID id;
    private String value;
    private Tag tag;

    public static PhoneNumberResponse from(PhoneNumber phoneNumber) {
        return PhoneNumberResponse.builder()
                .id(phoneNumber.getId())
                .value(phoneNumber.getValue())
                .tag(phoneNumber.getTag())
                .build();
    }
}
