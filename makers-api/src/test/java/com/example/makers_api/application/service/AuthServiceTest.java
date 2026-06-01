package com.example.makers_api.application.service;

import com.example.makers_api.application.port.in.AuthUseCase;
import com.example.makers_api.domain.exception.EmailAlreadyExistsException;
import com.example.makers_api.domain.exception.InvalidCredentialsException;
import com.example.makers_api.domain.model.Role;
import com.example.makers_api.domain.model.User;
import com.example.makers_api.domain.port.PasswordEncoderPort;
import com.example.makers_api.domain.port.TokenProviderPort;
import com.example.makers_api.domain.port.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepository;
    @Mock
    private PasswordEncoderPort passwordEncoder;
    @Mock
    private TokenProviderPort tokenProvider;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_createsUserWithHashedPasswordAndUserRole() {
        when(userRepository.existsByEmail("new@makers.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> {
                    User u = inv.getArgument(0);
                    return new User(5L, u.name(), u.email(), u.password(), u.role());
                });

        User result = authService.register("New", "new@makers.com", "secret123");

        assertThat(result.id()).isEqualTo(5L);
        assertThat(result.role()).isEqualTo(Role.ROLE_USER);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().password()).isEqualTo("hashed");
    }

    @Test
    void register_failsWhenEmailExists() {
        when(userRepository.existsByEmail("dup@makers.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register("Dup", "dup@makers.com", "secret123"))
                .isInstanceOf(EmailAlreadyExistsException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_returnsTokenForValidCredentials() {
        User user = new User(1L, "Demo", "user@makers.com", "hashed", Role.ROLE_USER);
        when(userRepository.findByEmail("user@makers.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed")).thenReturn(true);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");
        when(tokenProvider.getExpirationMs()).thenReturn(86400000L);

        AuthUseCase.AuthResult result = authService.login("user@makers.com", "secret123");

        assertThat(result.token()).isEqualTo("jwt-token");
        assertThat(result.expiresInMs()).isEqualTo(86400000L);
        assertThat(result.user()).isEqualTo(user);
    }

    @Test
    void login_failsForWrongPassword() {
        User user = new User(1L, "Demo", "user@makers.com", "hashed", Role.ROLE_USER);
        when(userRepository.findByEmail("user@makers.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("user@makers.com", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    void login_failsForUnknownEmail() {
        when(userRepository.findByEmail("ghost@makers.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login("ghost@makers.com", "secret123"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
