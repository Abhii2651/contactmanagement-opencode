package com.example.contactmanagement3.contact.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "emails")
public class Email {

    @Id
    private UUID id;

    private String value;

    @Enumerated(EnumType.STRING)
    private Tag tag;

    protected Email() {}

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
