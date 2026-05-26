package com.example.contactmanagement3.contact.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContactTest {

    @Test
    void create_validInput_createsContact() {
        List<PhoneNumber> phones = List.of(PhoneNumber.of("+1-555-0100", Tag.WORK));
        List<Email> emails = List.of(Email.of("alice@example.com", Tag.PERSONAL));

        Contact contact = Contact.create("Alice", "Smith", phones, emails);

        assertThat(contact.getId()).isNotNull();
        assertThat(contact.getFirstName()).isEqualTo("Alice");
        assertThat(contact.getLastName()).isEqualTo("Smith");
        assertThat(contact.getPhoneNumbers()).hasSize(1);
        assertThat(contact.getEmails()).hasSize(1);
    }

    @Test
    void create_nullPhoneList_createsWithEmptyPhones() {
        Contact contact = Contact.create("Alice", "Smith", null, null);
        assertThat(contact.getPhoneNumbers()).isEmpty();
        assertThat(contact.getEmails()).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t"})
    void create_blankFirstName_throwsIllegalArgumentException(String name) {
        assertThatThrownBy(() -> Contact.create(name, "Smith", null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("firstName");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t"})
    void create_blankLastName_throwsIllegalArgumentException(String name) {
        assertThatThrownBy(() -> Contact.create("Alice", name, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("lastName");
    }

    @Test
    void create_generatesUniqueIds() {
        Contact c1 = Contact.create("Alice", "Smith", null, null);
        Contact c2 = Contact.create("Bob", "Jones", null, null);
        assertThat(c1.getId()).isNotEqualTo(c2.getId());
    }

    @Test
    void getPhoneNumbers_returnsUnmodifiableList() {
        List<PhoneNumber> phones = new java.util.ArrayList<>();
        phones.add(PhoneNumber.of("+1-555-0100", Tag.WORK));
        Contact contact = Contact.create("Alice", "Smith", phones, null);

        assertThatThrownBy(() -> contact.getPhoneNumbers().add(null))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void getEmails_returnsUnmodifiableList() {
        List<Email> emails = new java.util.ArrayList<>();
        emails.add(Email.of("alice@example.com", Tag.PERSONAL));
        Contact contact = Contact.create("Alice", "Smith", null, emails);

        assertThatThrownBy(() -> contact.getEmails().add(null))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
