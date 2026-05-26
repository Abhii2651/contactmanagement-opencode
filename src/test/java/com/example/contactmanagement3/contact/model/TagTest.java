package com.example.contactmanagement3.contact.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TagTest {

    @Test
    void hasExpectedValues() {
        assertThat(Tag.values()).containsExactly(Tag.WORK, Tag.PERSONAL);
    }
}
