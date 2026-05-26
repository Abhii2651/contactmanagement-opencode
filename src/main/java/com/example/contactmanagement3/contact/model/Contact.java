package com.example.contactmanagement3.contact.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Contact {

    private final UUID id;
    private String firstName;
    private String lastName;
    private List<PhoneNumber> phoneNumbers;
    private List<Email> emails;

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
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("firstName must not be null or blank");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("lastName must not be null or blank");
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

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("firstName must not be null or blank");
        }
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("lastName must not be null or blank");
        }
        this.lastName = lastName;
    }

    public void setPhoneNumbers(List<PhoneNumber> phoneNumbers) {
        this.phoneNumbers = new ArrayList<>(phoneNumbers != null ? phoneNumbers : Collections.emptyList());
    }

    public void setEmails(List<Email> emails) {
        this.emails = new ArrayList<>(emails != null ? emails : Collections.emptyList());
    }
}
