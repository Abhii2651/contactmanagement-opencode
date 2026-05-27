package com.example.contactmanagement3.contact.controller;

import com.example.contactmanagement3.contact.dto.ContactResponse;
import com.example.contactmanagement3.contact.dto.EmailResponse;
import com.example.contactmanagement3.contact.dto.PhoneNumberResponse;
import com.example.contactmanagement3.contact.exception.ContactNotFoundException;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

    // ── GET /api/contacts/{id} ─────────────────

    @Test
    void getById_existingContact_returns200() throws Exception {
        UUID contactId = UUID.randomUUID();
        ContactResponse response = ContactResponse.builder()
                .id(contactId)
                .firstName("Alice")
                .lastName("Smith")
                .phoneNumbers(List.of())
                .emails(List.of())
                .build();

        when(contactService.findById(contactId)).thenReturn(response);

        mockMvc.perform(get("/api/contacts/{id}", contactId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(contactId.toString()))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"));
    }

    @Test
    void getById_nonExistentContact_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(contactService.findById(id)).thenThrow(new ContactNotFoundException(id));

        mockMvc.perform(get("/api/contacts/{id}", id))
                .andExpect(status().isNotFound());
    }

    // ── GET /api/contacts ──────────────────────

    @Test
    void getAll_multipleContacts_returns200WithList() throws Exception {
        ContactResponse alice = ContactResponse.builder()
                .id(UUID.randomUUID()).firstName("Alice").lastName("Smith")
                .phoneNumbers(List.of()).emails(List.of()).build();
        ContactResponse bob = ContactResponse.builder()
                .id(UUID.randomUUID()).firstName("Bob").lastName("Jones")
                .phoneNumbers(List.of()).emails(List.of()).build();

        when(contactService.findAll()).thenReturn(List.of(alice, bob));

        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Alice"))
                .andExpect(jsonPath("$[1].firstName").value("Bob"));
    }

    @Test
    void getAll_emptyRepository_returns200WithEmptyList() throws Exception {
        when(contactService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ── DELETE /api/contacts/{id} ───────────────

    @Test
    void deleteById_existingContact_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/contacts/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteById_nonExistentContact_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ContactNotFoundException(id)).when(contactService).deleteById(id);

        mockMvc.perform(delete("/api/contacts/{id}", id))
                .andExpect(status().isNotFound());
    }

    // ── GET /api/contacts?firstName= ──────────

    @Test
    void searchByFirstName_returnsMatchingContacts() throws Exception {
        ContactResponse alice = ContactResponse.builder()
                .id(UUID.randomUUID()).firstName("Alice").lastName("Smith")
                .phoneNumbers(List.of()).emails(List.of()).build();
        ContactResponse alice2 = ContactResponse.builder()
                .id(UUID.randomUUID()).firstName("Alice").lastName("Johnson")
                .phoneNumbers(List.of()).emails(List.of()).build();

        when(contactService.findByFirstName("Alice")).thenReturn(List.of(alice, alice2));

        mockMvc.perform(get("/api/contacts?firstName=Alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Alice"))
                .andExpect(jsonPath("$[1].firstName").value("Alice"));
    }

    @Test
    void searchByFirstName_noMatch_returns200Empty() throws Exception {
        when(contactService.findByFirstName("Zzz")).thenReturn(List.of());

        mockMvc.perform(get("/api/contacts?firstName=Zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void searchByFirstName_emptyParam_returns200Empty() throws Exception {
        when(contactService.findByFirstName("")).thenReturn(List.of());

        mockMvc.perform(get("/api/contacts?firstName="))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ── PATCH /api/contacts/{id} ──────────────

    @Test
    void update_partialFields_returns200() throws Exception {
        UUID contactId = UUID.randomUUID();
        ContactResponse response = ContactResponse.builder()
                .id(contactId)
                .firstName("Alice")
                .lastName("Smith")
                .phoneNumbers(List.of())
                .emails(List.of())
                .build();

        when(contactService.update(eq(contactId), any())).thenReturn(response);

        mockMvc.perform(patch("/api/contacts/{id}", contactId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "Alice"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(contactId.toString()))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"));
    }

    @Test
    void update_allFields_returns200() throws Exception {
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

        when(contactService.update(eq(contactId), any())).thenReturn(response);

        mockMvc.perform(patch("/api/contacts/{id}", contactId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Alice",
                                    "lastName": "Smith",
                                    "phoneNumbers": [{"value": "+1-555-0100", "tag": "WORK"}],
                                    "emails": [{"value": "alice@example.com", "tag": "PERSONAL"}]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(contactId.toString()))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.phoneNumbers[0].value").value("+1-555-0100"))
                .andExpect(jsonPath("$.emails[0].value").value("alice@example.com"));
    }

    @Test
    void update_nonExistentId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(contactService.update(eq(id), any())).thenThrow(new ContactNotFoundException(id));

        mockMvc.perform(patch("/api/contacts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "Alice"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_blankFirstName_returns400() throws Exception {
        UUID id = UUID.randomUUID();
        when(contactService.update(eq(id), any())).thenThrow(new IllegalArgumentException("firstName must not be null or blank"));

        mockMvc.perform(patch("/api/contacts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": " "}
                                """))
                .andExpect(status().isBadRequest());
    }
}
