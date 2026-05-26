package com.example.contactmanagement3.contact.controller;

import com.example.contactmanagement3.contact.dto.ContactResponse;
import com.example.contactmanagement3.contact.dto.EmailResponse;
import com.example.contactmanagement3.contact.dto.PhoneNumberResponse;
import com.example.contactmanagement3.contact.model.Tag;
import com.example.contactmanagement3.contact.service.ContactService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContactService contactService;

    @Test
    void create_validBody_returns201WithLocationAndBody() throws Exception {
        UUID contactId = UUID.randomUUID();
        PhoneNumberResponse pnResp = PhoneNumberResponse.builder()
                .id(UUID.randomUUID()).value("+1-555-0100").tag(Tag.WORK).build();
        EmailResponse emailResp = EmailResponse.builder()
                .id(UUID.randomUUID()).value("alice@example.com").tag(Tag.PERSONAL).build();
        ContactResponse response = ContactResponse.builder()
                .id(contactId)
                .firstName("Alice")
                .lastName("Smith")
                .phoneNumbers(List.of(pnResp))
                .emails(List.of(emailResp))
                .build();

        when(contactService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Alice",
                                    "lastName": "Smith",
                                    "phoneNumbers": [{"value": "+1-555-0100", "tag": "WORK"}],
                                    "emails": [{"value": "alice@example.com", "tag": "PERSONAL"}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/contacts/" + contactId))
                .andExpect(jsonPath("$.id").value(contactId.toString()))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.phoneNumbers[0].value").value("+1-555-0100"))
                .andExpect(jsonPath("$.emails[0].value").value("alice@example.com"));
    }

    @Test
    void create_blankFirstName_returns400() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "",
                                    "lastName": "Smith",
                                    "phoneNumbers": [],
                                    "emails": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingTagOnPhone_returns400() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Alice",
                                    "lastName": "Smith",
                                    "phoneNumbers": [{"value": "+1-555-0100"}],
                                    "emails": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
