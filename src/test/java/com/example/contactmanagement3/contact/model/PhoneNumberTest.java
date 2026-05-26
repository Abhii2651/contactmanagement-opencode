package com.example.contactmanagement3.contact.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhoneNumberTest {

    @Test
    void of_validInput_createsPhoneNumber() {
        PhoneNumber pn = PhoneNumber.of("+1-555-0100", Tag.WORK);

        assertThat(pn.getId()).isNotNull();
        assertThat(pn.getValue()).isEqualTo("+1-555-0100");
        assertThat(pn.getTag()).isEqualTo(Tag.WORK);
    }

    @Test
    void of_generatesUniqueIds() {
        PhoneNumber pn1 = PhoneNumber.of("+1-555-0100", Tag.WORK);
        PhoneNumber pn2 = PhoneNumber.of("+1-555-0200", Tag.PERSONAL);
        assertThat(pn1.getId()).isNotEqualTo(pn2.getId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t"})
    void of_blankValue_throwsIllegalArgumentException(String value) {
        assertThatThrownBy(() -> PhoneNumber.of(value, Tag.WORK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void of_nullTag_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> PhoneNumber.of("+1-555-0100", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tag");
    }
}
