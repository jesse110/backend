package com.example.library.service;

import com.example.library.api.dto.RegisterRequest;
import com.example.library.api.dto.UserResponse;
import com.example.library.domain.User;
import com.example.library.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceUnitTest {

    @Test
    void register_trimsUsername_lowercasesEmail_and_hashesPassword() {
        UserRepository userRepository = mock(UserRepository.class);

        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserService service = new UserService(userRepository);
        var req = new RegisterRequest("  alice  ", "Alice@Example.com", "password123");

        UserResponse resp = service.register(req);

        assertThat(resp.username()).isEqualTo("alice");
        assertThat(resp.email()).isEqualTo("alice@example.com");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isNotBlank();
        assertThat(saved.getValue().getPasswordHash()).doesNotContain(req.password());
    }

    @Test
    void register_duplicateUsername_throwsBadRequest() {
        UserRepository userRepository = mock(UserRepository.class);

        when(userRepository.existsByUsername("bob")).thenReturn(true);

        UserService service = new UserService(userRepository);
        var req = new RegisterRequest("bob", "bob1@example.com", "password123");

        assertThatThrownBy(() -> service.register(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("username already exists");
    }

    @Test
    void register_duplicateEmail_throwsBadRequest() {
        UserRepository userRepository = mock(UserRepository.class);

        when(userRepository.existsByUsername("cathy")).thenReturn(false);
        when(userRepository.existsByEmail("same@example.com")).thenReturn(true);

        UserService service = new UserService(userRepository);
        var req = new RegisterRequest("cathy", "same@example.com", "password123");

        assertThatThrownBy(() -> service.register(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("email already exists");
    }
}

