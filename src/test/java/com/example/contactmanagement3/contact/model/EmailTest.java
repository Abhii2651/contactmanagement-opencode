package com.example.contactmanagement3.contact.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void of_validInput_createsEmail() {
        Email email = Email.of("alice@example.com", Tag.PERSONAL);

        assertThat(email.getId()).isNotNull();
        assertThat(email.getValue()).isEqualTo("alice@example.com");
        assertThat(email.getTag()).isEqualTo(Tag.PERSONAL);
    }

    @Test
    void of_generatesUniqueIds() {
        Email e1 = Email.of("alice@example.com", Tag.PERSONAL);
        Email e2 = Email.of("bob@work.com", Tag.WORK);
        assertThat(e1.getId()).isNotEqualTo(e2.getId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t"})
    void of_blankValue_throwsIllegalArgumentException(String value) {
        assertThatThrownBy(() -> Email.of(value, Tag.PERSONAL))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void of_nullTag_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> Email.of("alice@example.com", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tag");
    }
}
