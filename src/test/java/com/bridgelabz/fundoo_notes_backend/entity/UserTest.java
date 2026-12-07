package com.bridgelabz.fundoo_notes_backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the User entity's persistence mapping and generated accessors.
 * Checks the required user fields can be stored and read correctly.
 */
class UserTest {
    // Confirms the entity maps to the expected database table.
    @Test void entityMapsToUsersTable() { assertEquals("users", User.class.getAnnotation(Table.class).name()); }
    // Confirms the user class is registered as a JPA entity.
    @Test void classIsMarkedAsEntity() { assertNotNull(User.class.getAnnotation(Entity.class)); }
    // Confirms the no-argument constructor creates an empty user.
    @Test void noArgumentConstructorCreatesUser() { assertNotNull(new User()); }
    // Confirms the ID accessor stores and retrieves an identifier.
    @Test void idAccessorRoundTripsValue() { User user = new User(); user.setId(7L); assertEquals(7L, user.getId()); }
    // Confirms the first-name accessor stores and retrieves a name.
    @Test void firstNameAccessorRoundTripsValue() { User user = new User(); user.setFirstName("Asha"); assertEquals("Asha", user.getFirstName()); }
    // Confirms the email accessor stores and retrieves an email address.
    @Test void emailAccessorRoundTripsValue() { User user = new User(); user.setEmail("asha@example.com"); assertEquals("asha@example.com", user.getEmail()); }
    // Confirms the password accessor stores and retrieves a password value.
    @Test void passwordAccessorRoundTripsValue() { User user = new User(); user.setPassword("encoded"); assertEquals("encoded", user.getPassword()); }
}
