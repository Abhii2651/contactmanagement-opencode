package com.example.contactmanagement3.contact.service;

import com.example.contactmanagement3.contact.dto.ContactResponse;
import com.example.contactmanagement3.contact.dto.CreateContactRequest;
import com.example.contactmanagement3.contact.dto.CreateEmailRequest;
import com.example.contactmanagement3.contact.dto.CreatePhoneNumberRequest;
import com.example.contactmanagement3.contact.dto.UpdateContactRequest;
import com.example.contactmanagement3.contact.exception.ContactNotFoundException;
import com.example.contactmanagement3.contact.model.Contact;
import com.example.contactmanagement3.contact.model.Tag;
import com.example.contactmanagement3.contact.repository.ContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @Captor
    private ArgumentCaptor<Contact> contactCaptor;

    private ContactService contactService;

    @BeforeEach
    void setUp() {
        contactService = new ContactService(contactRepository);
    }

    @Test
    void create_validRequest_returnsContactResponse() {
        CreateContactRequest request = new CreateContactRequest();
        request.setFirstName("Alice");
        request.setLastName("Smith");
        CreatePhoneNumberRequest pnReq = new CreatePhoneNumberRequest();
        pnReq.setValue("+1-555-0100");
        pnReq.setTag(Tag.WORK);
        request.setPhoneNumbers(List.of(pnReq));
        CreateEmailRequest emailReq = new CreateEmailRequest();
        emailReq.setValue("alice@example.com");
        emailReq.setTag(Tag.PERSONAL);
        request.setEmails(List.of(emailReq));

        doAnswer(inv -> inv.getArgument(0)).when(contactRepository).save(any());

        ContactResponse response = contactService.create(request);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getFirstName()).isEqualTo("Alice");
        assertThat(response.getLastName()).isEqualTo("Smith");
        assertThat(response.getPhoneNumbers()).hasSize(1);
        assertThat(response.getEmails()).hasSize(1);
        assertThat(response.getPhoneNumbers().get(0).getValue()).isEqualTo("+1-555-0100");
        assertThat(response.getEmails().get(0).getValue()).isEqualTo("alice@example.com");

        verify(contactRepository).save(contactCaptor.capture());
        Contact saved = contactCaptor.getValue();
        assertThat(saved.getId()).isEqualTo(response.getId());
    }

    @Test
    void create_nullPhoneAndEmailLists_createsWithEmptyLists() {
        CreateContactRequest request = new CreateContactRequest();
        request.setFirstName("Bob");
        request.setLastName("Jones");

        doAnswer(inv -> inv.getArgument(0)).when(contactRepository).save(any());

        ContactResponse response = contactService.create(request);

        assertThat(response.getPhoneNumbers()).isEmpty();
        assertThat(response.getEmails()).isEmpty();
    }

    @Test
    void create_throwsWhenFirstNameBlank() {
        CreateContactRequest request = new CreateContactRequest();
        request.setFirstName("  ");
        request.setLastName("Smith");

        assertThatThrownBy(() -> contactService.create(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_concurrent10Threads_allContactsSavedSuccessfully() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);

        doAnswer(inv -> inv.getArgument(0)).when(contactRepository).save(any());

        List<Future<ContactResponse>> futures = IntStream.range(0, threadCount)
                .mapToObj(i -> executor.submit(() -> {
                    latch.await();
                    CreateContactRequest request = new CreateContactRequest();
                    request.setFirstName("User" + i);
                    request.setLastName("Test" + i);
                    return contactService.create(request);
                }))
                .toList();

        latch.countDown();

        List<ContactResponse> results = futures.stream()
                .map(f -> {
                    try { return f.get(); } catch (Exception e) { throw new RuntimeException(e); }
                })
                .toList();

        assertThat(results).hasSize(threadCount);
        assertThat(results.stream().map(ContactResponse::getId).distinct()).hasSize(threadCount);

        verify(contactRepository, times(threadCount)).save(any());

        executor.shutdown();
    }

    @Test
    void create_concurrentThreads_eachContactHasUniqueId() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);

        doAnswer(inv -> inv.getArgument(0)).when(contactRepository).save(any());

        List<Future<ContactResponse>> futures = IntStream.range(0, threadCount)
                .mapToObj(i -> executor.submit(() -> {
                    latch.await();
                    CreateContactRequest request = new CreateContactRequest();
                    request.setFirstName("First" + i);
                    request.setLastName("Last" + i);
                    return contactService.create(request);
                }))
                .toList();

        latch.countDown();

        List<UUID> ids = futures.stream()
                .map(f -> {
                    try { return f.get().getId(); } catch (Exception e) { throw new RuntimeException(e); }
                })
                .toList();

        assertThat(ids).doesNotHaveDuplicates();

        executor.shutdown();
    }

    // ── findById ────────────────────────────────

    @Test
    void findById_existingId_returnsContactResponse() {
        UUID id = UUID.randomUUID();
        Contact contact = Contact.create("Alice", "Smith", null, null);
        when(contactRepository.findById(id)).thenReturn(Optional.of(contact));

        ContactResponse result = contactService.findById(id);

        assertThat(result.getFirstName()).isEqualTo("Alice");
        assertThat(result.getLastName()).isEqualTo("Smith");
        verify(contactRepository).findById(id);
    }

    @Test
    void findById_nonExistentId_throwsContactNotFoundException() {
        UUID id = UUID.randomUUID();
        when(contactRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactService.findById(id))
                .isInstanceOf(ContactNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    // ── findAll ────────────────────────────────

    @Test
    void findAll_multipleContacts_returnsAll() {
        Contact alice = Contact.create("Alice", "Smith", null, null);
        Contact bob = Contact.create("Bob", "Jones", null, null);
        when(contactRepository.findAll()).thenReturn(List.of(alice, bob));

        List<ContactResponse> result = contactService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ContactResponse::getFirstName)
                .containsExactly("Alice", "Bob");
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        when(contactRepository.findAll()).thenReturn(List.of());

        List<ContactResponse> result = contactService.findAll();

        assertThat(result).isEmpty();
    }

    // ── deleteById ──────────────────────────────

    @Test
    void deleteById_existingId_deletesAndVerifies() {
        Contact contact = Contact.create("Alice", "Smith", null, null);
        when(contactRepository.findById(contact.getId())).thenReturn(Optional.of(contact));

        contactService.deleteById(contact.getId());

        verify(contactRepository).deleteById(contact.getId());
    }

    @Test
    void deleteById_nonExistentId_throwsContactNotFoundException() {
        UUID id = UUID.randomUUID();
        when(contactRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactService.deleteById(id))
                .isInstanceOf(ContactNotFoundException.class)
                .hasMessageContaining(id.toString());

        verify(contactRepository, never()).deleteById(any());
    }

    // ── findByFirstName ────────────────────────

    @Test
    void findByFirstName_returnsMatchingContacts() {
        Contact alice = Contact.create("Alice", "Smith", null, null);
        Contact alice2 = Contact.create("Alice", "Johnson", null, null);
        Contact bob = Contact.create("Bob", "Jones", null, null);
        when(contactRepository.findByFirstNameIgnoreCase("Alice")).thenReturn(List.of(alice, alice2));

        List<ContactResponse> result = contactService.findByFirstName("Alice");

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ContactResponse::getFirstName)
                .containsOnly("Alice");
    }

    @Test
    void findByFirstName_noMatch_returnsEmptyList() {
        when(contactRepository.findByFirstNameIgnoreCase("Zzz")).thenReturn(List.of());

        List<ContactResponse> result = contactService.findByFirstName("Zzz");

        assertThat(result).isEmpty();
    }

    @Test
    void findByFirstName_blankName_returnsEmptyList() {
        when(contactRepository.findByFirstNameIgnoreCase("  ")).thenReturn(List.of());

        List<ContactResponse> result = contactService.findByFirstName("  ");

        assertThat(result).isEmpty();
    }

    // ── update ────────────────────────────────

    @Test
    void update_partialFields_updatesOnlyProvidedFields() {
        UUID id = UUID.randomUUID();
        Contact existing = Contact.create("Alice", "Smith", null, null);
        when(contactRepository.findById(id)).thenReturn(Optional.of(existing));
        when(contactRepository.save(existing)).thenReturn(existing);

        UpdateContactRequest request = new UpdateContactRequest();
        request.setFirstName("AliceUpdated");

        ContactResponse result = contactService.update(id, request);

        assertThat(result.getFirstName()).isEqualTo("AliceUpdated");
        assertThat(result.getLastName()).isEqualTo("Smith");
        verify(contactRepository).save(existing);
    }

    @Test
    void update_allFields_replacesAllFields() {
        UUID id = UUID.randomUUID();
        Contact existing = Contact.create("Alice", "Smith", null, null);
        when(contactRepository.findById(id)).thenReturn(Optional.of(existing));
        when(contactRepository.save(existing)).thenReturn(existing);

        UpdateContactRequest request = new UpdateContactRequest();
        request.setFirstName("Bob");
        request.setLastName("Jones");
        CreatePhoneNumberRequest pnReq = new CreatePhoneNumberRequest();
        pnReq.setValue("+1-555-0200");
        pnReq.setTag(Tag.WORK);
        request.setPhoneNumbers(List.of(pnReq));
        CreateEmailRequest emailReq = new CreateEmailRequest();
        emailReq.setValue("bob@example.com");
        emailReq.setTag(Tag.PERSONAL);
        request.setEmails(List.of(emailReq));

        ContactResponse result = contactService.update(id, request);

        assertThat(result.getFirstName()).isEqualTo("Bob");
        assertThat(result.getLastName()).isEqualTo("Jones");
        assertThat(result.getPhoneNumbers()).hasSize(1);
        assertThat(result.getPhoneNumbers().get(0).getValue()).isEqualTo("+1-555-0200");
        assertThat(result.getEmails()).hasSize(1);
        assertThat(result.getEmails().get(0).getValue()).isEqualTo("bob@example.com");
        verify(contactRepository).save(existing);
    }

    @Test
    void update_nonExistentId_throwsContactNotFoundException() {
        UUID id = UUID.randomUUID();
        when(contactRepository.findById(id)).thenReturn(Optional.empty());

        UpdateContactRequest request = new UpdateContactRequest();
        request.setFirstName("Alice");

        assertThatThrownBy(() -> contactService.update(id, request))
                .isInstanceOf(ContactNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void update_blankFirstName_throwsIllegalArgument() {
        UUID id = UUID.randomUUID();
        Contact existing = Contact.create("Alice", "Smith", null, null);
        when(contactRepository.findById(id)).thenReturn(Optional.of(existing));

        UpdateContactRequest request = new UpdateContactRequest();
        request.setFirstName("  ");

        assertThatThrownBy(() -> contactService.update(id, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("firstName must not be null or blank");
    }
}
