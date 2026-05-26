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
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("email value must not be null or blank");
        }
        if (tag == null) {
            throw new IllegalArgumentException("tag must not be null");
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
