package com.example.contactmanagement3.contact.service;

import com.example.contactmanagement3.contact.dto.ContactResponse;
import com.example.contactmanagement3.contact.dto.CreateContactRequest;
import com.example.contactmanagement3.contact.dto.UpdateContactRequest;
import com.example.contactmanagement3.contact.exception.ContactNotFoundException;
import com.example.contactmanagement3.contact.model.Contact;
import com.example.contactmanagement3.contact.model.Email;
import com.example.contactmanagement3.contact.model.PhoneNumber;
import com.example.contactmanagement3.contact.repository.ContactRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    @Transactional
    public synchronized ContactResponse create(CreateContactRequest request) {
        List<PhoneNumber> phoneNumbers = request.getPhoneNumbers() != null
                ? request.getPhoneNumbers().stream()
                .map(pn -> PhoneNumber.of(pn.getValue(), pn.getTag()))
                .toList()
                : Collections.emptyList();

        List<Email> emails = request.getEmails() != null
                ? request.getEmails().stream()
                .map(e -> Email.of(e.getValue(), e.getTag()))
                .toList()
                : Collections.emptyList();

        Contact contact = Contact.create(request.getFirstName(), request.getLastName(), phoneNumbers, emails);
        Contact saved = contactRepository.save(contact);
        return ContactResponse.from(saved);
    }

    public ContactResponse findById(UUID id) {
        return contactRepository.findById(id)
                .map(ContactResponse::from)
                .orElseThrow(() -> new ContactNotFoundException(id));
    }

    public List<ContactResponse> findAll() {
        return contactRepository.findAll().stream()
                .map(ContactResponse::from)
                .toList();
    }

    @Transactional
    public synchronized void deleteById(UUID id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
        contactRepository.deleteById(contact.getId());
    }

    public List<ContactResponse> findByFirstName(String firstName) {
        return contactRepository.findByFirstNameIgnoreCase(firstName).stream()
                .map(ContactResponse::from)
                .toList();
    }

    @Transactional
    public synchronized ContactResponse update(UUID id, UpdateContactRequest request) {
        Contact existing = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));

        if (request.getFirstName() != null) {
            existing.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            existing.setLastName(request.getLastName());
        }
        if (request.getPhoneNumbers() != null) {
            List<PhoneNumber> pns = request.getPhoneNumbers().stream()
                    .map(pn -> PhoneNumber.of(pn.getValue(), pn.getTag()))
                    .toList();
            existing.setPhoneNumbers(pns);
        }
        if (request.getEmails() != null) {
            List<Email> ems = request.getEmails().stream()
                    .map(e -> Email.of(e.getValue(), e.getTag()))
                    .toList();
            existing.setEmails(ems);
        }

        contactRepository.save(existing);
        return ContactResponse.from(existing);
    }
}
