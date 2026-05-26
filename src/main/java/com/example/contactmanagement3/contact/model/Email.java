package com.example.contactmanagement3.contact.model;

import java.util.Objects;
import java.util.UUID;

public class Email {

    private final UUID id;
    private final String value;
    private final Tag tag;

    private Email(UUID id, String value, Tag tag) {
        this.id = id;
        this.value = value;
        this.tag = tag;
    }

    public static Email of(String value, Tag tag) {
        Objects.requireNonNull(value, "email value must not be null");
        Objects.requireNonNull(tag, "tag must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("email value must not be blank");
        }
        return new Email(UUID.randomUUID(), value, tag);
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
