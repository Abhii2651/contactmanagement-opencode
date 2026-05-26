package com.example.contactmanagement3.contact.dto;

import com.example.contactmanagement3.contact.model.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePhoneNumberRequest {

    @NotBlank
    private String value;

    @NotNull
    private Tag tag;
}
