package com.comarch.szkolenia.webflux.controllers;

import com.comarch.szkolenia.webflux.model.User;
import com.comarch.szkolenia.webflux.service.UserService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // GET /api/users/ - pobierz wszystkich użytkowników jako strumień
    @GetMapping(value = "/", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> getAllUsersStream() {
        return userService.getAllUsers().delayElements(Duration.ofMillis(500));
    }

    // GET /api/users/{id} - pobierz użytkownika po ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<User>> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(user))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // POST /api/users - stwórz nowego użytkownika
    @PostMapping("/")
    public Mono<ResponseEntity<User>> createUser(@RequestBody User user) {
        return userService.createUser(user)
                .map(createdUser -> ResponseEntity.status(HttpStatus.CREATED).body(createdUser));
    }

    // PUT /api/users/{id} - zaktualizuj użytkownika
    @PutMapping("/{id}")
    public Mono<ResponseEntity<User>> updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user)
                .map(updatedUser -> ResponseEntity.ok(updatedUser))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // DELETE /api/users/{id} - usuń użytkownika
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteUser(@PathVariable Long id) {
        return userService.getUserById(id)
                .flatMap(existingUser ->
                    userService.deleteUser(id)
                        .then(Mono.just(ResponseEntity.ok().<Void>build()))
                )
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // GET /api/users/combined - pobierz połączony strumień użytkowników (baza + generowani)
    @GetMapping(value = "/combined", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> getCombinedUserFlux() {
        return userService.getCombinedUserFlux();
    }

    @GetMapping(value = "/error-resume", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> getErrorResume() {
        return userService.getErrorHandlingUserStream();
    }
}
