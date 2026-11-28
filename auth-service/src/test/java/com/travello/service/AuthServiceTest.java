
package com.travello.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.travello.dto.LoginRequest;
import com.travello.dto.LoginResponse;
import com.travello.dto.RegisterRequest;
import com.travello.entity.User;
import com.travello.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService service;


    // TEST 1: SUCCESSFUL REGISTRATION

    @Test
    void testRegister() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Kundana");
        request.setEmail("kundana@gmail.com");
        request.setPassword("123456");

        when(userRepository.existsByEmail("kundana@gmail.com"))
                .thenReturn(false);

        User savedUser = new User(
                "Kundana",
                "kundana@gmail.com",
                "123456",
                "USER"
        );

        savedUser.setUserId(1L);

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        User result = service.register(request);

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        assertEquals("Kundana", result.getName());
        assertEquals("kundana@gmail.com", result.getEmail());
        assertEquals("USER", result.getRole());

        verify(userRepository).existsByEmail("kundana@gmail.com");
        verify(userRepository).save(any(User.class));
    }


    // TEST 2: DUPLICATE EMAIL REGISTRATION

    @Test
    void testRegisterWithExistingEmail() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Kundana");
        request.setEmail("kundana@gmail.com");
        request.setPassword("123456");

        when(userRepository.existsByEmail("kundana@gmail.com"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.register(request)
        );

        assertEquals("Email already registered", exception.getMessage());

        verify(userRepository).existsByEmail("kundana@gmail.com");
        verify(userRepository, never()).save(any(User.class));
    }


    // TEST 3: SUCCESSFUL LOGIN

    @Test
    void testLogin() {

        LoginRequest request = new LoginRequest();
        request.setEmail("kundana@gmail.com");
        request.setPassword("123456");

        User user = new User(
                "Kundana",
                "kundana@gmail.com",
                "123456",
                "USER"
        );

        user.setUserId(1L);

        when(userRepository.findByEmail("kundana@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(user))
                .thenReturn("test-jwt-token");

        LoginResponse result = service.login(request);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.getToken());
        assertEquals(1L, result.getUserId());
        assertEquals("Kundana", result.getName());
        assertEquals("kundana@gmail.com", result.getEmail());
        assertEquals("USER", result.getRole());

        verify(userRepository).findByEmail("kundana@gmail.com");
        verify(jwtService).generateToken(user);
    }


    // TEST 4: LOGIN WITH INVALID EMAIL

    @Test
    void testLoginWithInvalidEmail() {

        LoginRequest request = new LoginRequest();
        request.setEmail("wrong@gmail.com");
        request.setPassword("123456");

        when(userRepository.findByEmail("wrong@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verify(userRepository).findByEmail("wrong@gmail.com");
        verify(jwtService, never()).generateToken(any(User.class));
    }


    // TEST 5: LOGIN WITH INVALID PASSWORD

    @Test
    void testLoginWithInvalidPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("kundana@gmail.com");
        request.setPassword("wrongpassword");

        User user = new User(
                "Kundana",
                "kundana@gmail.com",
                "123456",
                "USER"
        );

        user.setUserId(1L);

        when(userRepository.findByEmail("kundana@gmail.com"))
                .thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verify(userRepository).findByEmail("kundana@gmail.com");
        verify(jwtService, never()).generateToken(any(User.class));
    }


    // TEST 6: REGISTER WITH ADMIN ROLE

    @Test
    void testRegisterWithAdminRole() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Admin");
        request.setEmail("admin@gmail.com");
        request.setPassword("123456");
        request.setRole("ADMIN");

        when(userRepository.existsByEmail("admin@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = service.register(request);

        assertNotNull(result);
        assertEquals("ADMIN", result.getRole());

        verify(userRepository).save(any(User.class));
    }


    // TEST 7: REGISTER WITH INVALID ROLE

    @Test
    void testRegisterWithInvalidRole() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test");
        request.setEmail("test@gmail.com");
        request.setPassword("123456");
        request.setRole("MANAGER");

        when(userRepository.existsByEmail("test@gmail.com"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.register(request)
        );

        assertEquals(
                "Invalid role. Use USER or ADMIN",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
    }


    // TEST 8: GET ALL USERS

    @Test
    void testGetAllUsers() {

        User user1 = new User(
                "Kundana",
                "kundana@gmail.com",
                "123456",
                "USER"
        );

        User user2 = new User(
                "Admin",
                "admin@gmail.com",
                "123456",
                "ADMIN"
        );

        when(userRepository.findAll())
                .thenReturn(List.of(user1, user2));

        List<User> result = service.getAllUsers();

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(userRepository).findAll();
    }


    // TEST 9: DELETE EXISTING USER

    @Test
    void testDeleteUser() {

        when(userRepository.existsById(1L))
                .thenReturn(true);

        assertDoesNotThrow(() -> service.deleteUser(1L));

        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }


    // TEST 10: DELETE NON-EXISTING USER

    @Test
    void testDeleteNonExistingUser() {

        when(userRepository.existsById(100L))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.deleteUser(100L)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).existsById(100L);
        verify(userRepository, never()).deleteById(100L);
    }

}
