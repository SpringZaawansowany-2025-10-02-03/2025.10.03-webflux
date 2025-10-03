package com.comarch.szkolenia.webflux.service;

import com.comarch.szkolenia.webflux.model.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserService {
    Flux<User> getAllUsers();
    Mono<User> getUserById(Long id);
    Mono<User> createUser(User user);
    Mono<User> updateUser(Long id, User user);
    Mono<Void> deleteUser(Long id);
    Flux<User> getCombinedUserFlux();
    Flux<User> getErrorHandlingUserStream();
}
