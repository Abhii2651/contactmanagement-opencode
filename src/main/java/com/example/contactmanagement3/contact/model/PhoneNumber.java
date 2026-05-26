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
        Objects.requireNonNull(value, "phone value must not be null");
        Objects.requireNonNull(tag, "tag must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("phone value must not be blank");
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
