package com.example.contactmanagement3.contact.model;

import java.util.Objects;
import java.util.UUID;

public class PhoneNumber {

    private final UUID id;
    private final String value;
    private final Tag tag;

    private PhoneNumber(UUID id, String value, Tag tag) {
        this.id = id;
        this.value = value;
        this.tag = tag;
    }

    public static PhoneNumber of(String value, Tag tag) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("phone value must not be null or blank");
        }
        if (tag == null) {
            throw new IllegalArgumentException("tag must not be null");
        }
        return new PhoneNumber(UUID.randomUUID(), value, tag);
    }

    public UUID getId() {
        return id;
    }

    public String getValue() {
        return value;
    }

    public Tag getTag() {
        return tag;
    }
}
