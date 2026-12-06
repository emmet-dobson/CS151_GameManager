package com.gamemanager.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UserStorageTest {

    @TempDir
    Path tempDir;
    private UserStorage storage;

    @BeforeEach
    void setUp() {
        storage = new UserStorage(tempDir.resolve("user_accounts.txt"));
    }

    @Test
    void returnsEmptyWhenNoFile() {
        assertTrue(storage.loadUsers().isEmpty());
    }

    @Test
    void storesUsernameAndPassword() throws InvalidAccountException{
        storage.createUser("emmet", "c");
        assertEquals(1, storage.loadUsers().size());
        assertEquals("emmet", storage.loadUsers().get(0).getUsername());
    }

    @Test
    void severalAccountsCreated() throws InvalidAccountException {
        storage.createUser("eric", "a");
        storage.createUser("anson", "b");
        storage.createUser("emmet", "c");
        assertEquals(3, storage.loadUsers().size());
    }

    @Test
    void duplicateUsernameRejected() throws InvalidAccountException {
        storage.createUser("eric", "a");
        assertThrows(InvalidAccountException.class, 
            () -> storage.createUser("ERIC", "b"));
    }

    @Test
    void blankUsernameOrPasswordRejected() {
        assertThrows(InvalidAccountException.class, 
            () -> storage.createUser("   ", "a"));
        assertThrows(InvalidAccountException.class, 
            () -> storage.createUser("eric", ""));
    }

    @Test
    void nullUsernameOrPasswordRejected() {
        assertThrows(InvalidAccountException.class, 
            () -> storage.createUser(null, "a"));
        assertThrows(InvalidAccountException.class, 
            () -> storage.createUser("eric", null));
    }

    @Test
    void usernameWithColonRejected() {
        assertThrows(InvalidAccountException.class, 
            () -> storage.createUser("a:b", "pass"));
    }

    @Test
    void authenticateAcceptsLogin() throws InvalidAccountException {
        storage.createUser("eric", "pass123");
        assertNotNull(storage.authenticate("eric", "pass123"));
    }

    @Test
    void authenticateRejectsWrongPasswordAndUser() throws InvalidAccountException {
        storage.createUser("eric", "pass123");
        assertNull(storage.authenticate("eric", "wrong"));
        assertNull(storage.authenticate("nobody", "pass123"));
        assertNull(storage.authenticate(null, null));
    }

    @Test
    void passwordContainsColon() throws InvalidAccountException {
        storage.createUser("eric", "pa:ss");
        assertNotNull(storage.authenticate("eric", "pa:ss"));
    }
}
