package com.comarch.szkolenia.webflux.service.impl;

import com.comarch.szkolenia.webflux.model.User;
import com.comarch.szkolenia.webflux.repository.UserRepository;
import com.comarch.szkolenia.webflux.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Mono<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Mono<User> createUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public Mono<User> updateUser(Long id, User user) {
        return userRepository.findById(id)
                .flatMap(existingUser -> {
                    existingUser.setName(user.getName());
                    existingUser.setEmail(user.getEmail());
                    return userRepository.save(existingUser);
                });
    }

    @Override
    public Mono<Void> deleteUser(Long id) {
        return userRepository.deleteById(id);
    }

    @Override
    public Flux<User> getCombinedUserFlux() {
        Flux<User> generatedUsers = Flux.range(1, 5)
                .map(i -> new User(
                        i.longValue(),
                        "GeneratedUser" + i,
                        "generated" + i + "@example.com"))
                .delayElements(Duration.ofSeconds(1));

        Flux<User> dbUsers = userRepository.findAll()
                .delayElements(Duration.ofMillis(300));

        return Flux.merge(generatedUsers, dbUsers);
    }

    public Flux<User> getErrorHandlingUserStream() {
        return Flux.range(1, 15)
                .map(i -> new User(
                        i.longValue(),
                        "GeneratedUser" + i,
                        "generated" + i + "@example.com"))
                .doOnNext(u -> {
                    if (u.getId() == 7) {
                        throw new RuntimeException("Błąd przy użytkowniku o id 7!");
                    }
                })
                /*.onErrorResume(e -> {
                    // Można zwrócić alternatywny strumień lub zakończyć pustym
                    return Flux.just(new User(-1L, "ERROR", e.getMessage()));
                });*/
                .onErrorContinue((error, user) -> {
                    System.out.println("Błąd przy elemencie: " + user + ", wyjątek: " + error.getMessage());
                });
    }
}
