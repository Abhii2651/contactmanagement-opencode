package com.example.contactmanagement3.contact.service;

import com.example.contactmanagement3.contact.dto.ContactResponse;
import com.example.contactmanagement3.contact.dto.CreateContactRequest;
import com.example.contactmanagement3.contact.model.Contact;
import com.example.contactmanagement3.contact.model.Email;
import com.example.contactmanagement3.contact.model.PhoneNumber;
import com.example.contactmanagement3.contact.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactResponse create(CreateContactRequest request) {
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
}
