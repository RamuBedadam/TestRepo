package com.example.demo1;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final KafkaProducerService kafkaProducerService;

    public User createUser(UserDTO dto) {
        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .build();

        User saved = userRepository.save(user);

        UserEvent event = UserEvent.builder()
                .eventType("CREATE")
                .userId(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .phone(saved.getPhone())
                .timestamp(LocalDateTime.now())
                .build();

        kafkaProducerService.sendEvent(event);
        return saved;
    }

    public User updateUser(Long id, UserDTO dto) {
        User user = userRepository.findById(id).orElseThrow();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());

        User updated = userRepository.save(user);

        UserEvent event = UserEvent.builder()
                .eventType("UPDATE")
                .userId(updated.getId())
                .name(updated.getName())
                .email(updated.getEmail())
                .phone(updated.getPhone())
                .timestamp(LocalDateTime.now())
                .build();

        kafkaProducerService.sendEvent(event);
        return updated;
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        userRepository.deleteById(id);

        UserEvent event = UserEvent.builder()
                .eventType("DELETE")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .timestamp(LocalDateTime.now())
                .build();

        kafkaProducerService.sendEvent(event);
    }

    public User getUser(Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Kafka event processors
    public void createUserFromEvent(UserEvent event) {
        if (userRepository.findByEmail(event.getEmail()).isEmpty()) {
            User user = User.builder()
                    .name(event.getName())
                    .email(event.getEmail())
                    .phone(event.getPhone())
                    .build();
            userRepository.save(user);
        }
    }

    public void updateUserFromEvent(UserEvent event) {
        userRepository.findById(event.getUserId()).ifPresent(user -> {
            user.setName(event.getName());
            user.setEmail(event.getEmail());
            user.setPhone(event.getPhone());
            userRepository.save(user);
        });
    }

    public void deleteUserFromEvent(UserEvent event) {
        userRepository.deleteById(event.getUserId());
    }
}