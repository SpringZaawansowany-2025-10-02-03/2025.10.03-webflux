package com.comarch.szkolenia.webflux;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
        /*Mono<String> mono = Mono.just("abc");
        Flux<String> flux = Flux.just("a", "b", "c")
                .delayElements(Duration.of(1, ChronoUnit.SECONDS));

        mono.subscribe(System.out::println);

        flux.subscribe(System.out::println);
        flux.blockLast();*/
    }
}
