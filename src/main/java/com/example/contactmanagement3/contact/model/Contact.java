package com.example.contactmanagement3.contact.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Contact {

    private final UUID id;
    private final String firstName;
    private final String lastName;
    private final List<PhoneNumber> phoneNumbers;
    private final List<Email> emails;

    private Contact(UUID id, String firstName, String lastName,
                    List<PhoneNumber> phoneNumbers, List<Email> emails) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumbers = new ArrayList<>(phoneNumbers);
        this.emails = new ArrayList<>(emails);
    }

    public static Contact create(String firstName, String lastName,
                                 List<PhoneNumber> phoneNumbers, List<Email> emails) {
        Objects.requireNonNull(firstName, "firstName must not be null");
        Objects.requireNonNull(lastName, "lastName must not be null");
        if (firstName.isBlank()) {
            throw new IllegalArgumentException("firstName must not be blank");
        }
        if (lastName.isBlank()) {
            throw new IllegalArgumentException("lastName must not be blank");
        }
        List<PhoneNumber> pn = phoneNumbers == null ? Collections.emptyList() : phoneNumbers;
        List<Email> em = emails == null ? Collections.emptyList() : emails;
        return new Contact(UUID.randomUUID(), firstName, lastName, pn, em);
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public List<PhoneNumber> getPhoneNumbers() {
        return Collections.unmodifiableList(phoneNumbers);
    }

    public List<Email> getEmails() {
        return Collections.unmodifiableList(emails);
    }
}
