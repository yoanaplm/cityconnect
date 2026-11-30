package com.cityconnect.main.user.service;

import com.cityconnect.main.exception.UserAlreadyExistsException;
import com.cityconnect.main.exception.UserNotFoundException;
import com.cityconnect.main.user.model.User;
import com.cityconnect.main.user.model.UserRole;
import com.cityconnect.main.user.repository.UserRepository;
import com.cityconnect.main.web.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void createAdminIfMissing_savesAdminWithEncodePassword() {
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        userService.createAdminIfMissing("admin", "admin@test.com", "secret");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("admin", saved.getUsername());
        assertEquals("encoded", saved.getPassword());
        assertEquals(UserRole.ADMIN, saved.getRole());

    }

    @Test
    void createAdminIfMissing_DoesNothingWhenAdminAlreadyExists() {
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        userService.createAdminIfMissing("admin", "admin@test.com", "secret");
        verify(userRepository, never()).save(any(User.class));

    }

    @Test
    void register_savesUserWithRoleUserAndEncodedPassword() {
        when(userRepository.existsByUsername("ani")).thenReturn(false);
        when(userRepository.existsByEmail("ani@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("hash");
        userService.register(buildRequest());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("ani", saved.getUsername());
        assertEquals("hash", saved.getPassword());
        assertEquals("Innsbruck", saved.getCity());
        assertEquals(UserRole.USER, saved.getRole());
    }

    @Test
    void register_throwWhenUsernameIsTaken() {
        when(userRepository.existsByUsername("ani")).thenReturn(true);
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(buildRequest()));
        verify(userRepository, never()).save(any(User.class));

    }

    @Test
    void register_throwsWhenEmailIsTaken() {
        when(userRepository.existsByUsername("ani")).thenReturn(false);
        when(userRepository.existsByEmail("ani@test.com")).thenReturn(true);
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(buildRequest()));
        verify(userRepository, never()).save(any(User.class));

    }

    @Test
    void getById_returnsTheUser() {
        UUID id = UUID.randomUUID();
        User user = new User();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        assertSame(user, userService.getById(id));

    }
    @Test
    void getById_ThrowsWhenUserDoesNotExist(){
        UUID id =UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, ()->userService.getById(id));

    }

    private RegisterRequest buildRequest(){
        RegisterRequest request=new RegisterRequest();
        request.setUsername("ani");
        request.setEmail("ani@test.com");
        request.setPassword("pass123");
        request.setCity("Innsbruck");
        return request;
    }
}
