package com.bridgelabz.fundoo_notes_backend.repository;

import com.bridgelabz.fundoo_notes_backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the UserRepository declaration and its custom email lookup contract.
 * Verifies the Spring Data base type, entity type, and query method signature.
 */
class UserRepositoryTest {
    // Confirms Spring recognizes the interface as a repository.
    @Test void interfaceIsMarkedAsRepository() { assertNotNull(UserRepository.class.getAnnotation(Repository.class)); }
    // Confirms the repository extends Spring Data JPA's CRUD repository.
    @Test void extendsJpaRepository() { assertTrue(JpaRepository.class.isAssignableFrom(UserRepository.class)); }
    // Confirms the repository uses User as its entity type.
    @Test void repositoryUsesUserEntity() { ParameterizedType type = (ParameterizedType) UserRepository.class.getGenericInterfaces()[0]; assertEquals(User.class, type.getActualTypeArguments()[0]); }
    // Confirms the custom lookup method is present.
    @Test void declaresFindByEmail() { assertDoesNotThrow(() -> UserRepository.class.getMethod("findByEmail", String.class)); }
    // Confirms the email lookup accepts a String.
    @Test void emailLookupAcceptsOneString() throws NoSuchMethodException { assertEquals(String.class, emailLookup().getParameterTypes()[0]); }
    // Confirms the email lookup returns an Optional user.
    @Test void emailLookupReturnsOptionalUser() throws NoSuchMethodException { assertEquals(Optional.class, emailLookup().getReturnType()); }
    // Locates the custom email query method.
    private Method emailLookup() throws NoSuchMethodException { return UserRepository.class.getMethod("findByEmail", String.class); }
}
