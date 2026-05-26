package com.example.contactmanagement3.contact.repository;

import com.example.contactmanagement3.contact.model.Contact;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ContactRepository {

    private final ConcurrentHashMap<UUID, Contact> store = new ConcurrentHashMap<>();

    public Contact save(Contact contact) {
        store.put(contact.getId(), contact);
        return contact;
    }

    public Optional<Contact> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    public Collection<Contact> findAll() {
        return store.values();
    }

    public List<Contact> findByFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            return List.of();
        }
        return store.values().stream()
                .filter(c -> c.getFirstName().equalsIgnoreCase(firstName))
                .toList();
    }
}
