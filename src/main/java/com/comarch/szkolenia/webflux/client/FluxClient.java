package com.comarch.szkolenia.webflux.client;

import com.comarch.szkolenia.webflux.model.User;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FluxClient {
    public static void main(String[] args) {
        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:8080")
                .build();


        System.out.println("Rozpoczynam pobieranie użytkowników...");
        System.out.println("Endpoint: http://localhost:8080/api/users/");

        // tworzenie pliku do zapisu danych
        String fileName = "users_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xml";

        try(FileWriter fileWriter = new FileWriter(fileName)) {
            fileWriter.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fileWriter.write("<users>\n");
            fileWriter.flush();

            System.out.println("Utworzono plik: " + fileName);

            Flux<User> userFlux = webClient.get()
                    .uri("/api/users/")
                    .retrieve()
                    .bodyToFlux(User.class);
                    /*.exchangeToFlux(response -> {
                        if (response.statusCode().is2xxSuccessful()) {
                            return response.bodyToFlux(User.class);
                        } else {
                            return Flux.error(new RuntimeException("HTTP Error: " + response.statusCode()));
                        }
                    });*/

            userFlux
                    .doOnSubscribe(subscription ->
                            System.out.println("połączono ze strumieniem"))
                    .filter(user -> user.getId() % 5 != 0)
                    .doOnNext(user -> System.out.println("User: " + user + " przeszedł filtr"))
                    .map(FluxClient::mapUserToXml)
                    .doOnNext(xmlUser -> {
                        System.out.println("Otrzymano użytkownika w XML: " + xmlUser.trim());
                        try {
                            fileWriter.write(xmlUser);
                            fileWriter.flush();
                            System.out.println("Zapisano do pliku");
                        } catch (Exception e) {
                            System.err.println("Błąd zapisu do pliku: " + e.getMessage());
                        }
                    })
                    .doOnComplete(() -> {
                        try {
                            fileWriter.write("</users>\n");
                            fileWriter.flush();

                            System.out.println("Strumień zakończony, plik XML został zamknięty.");
                        } catch (IOException e) {
                            System.out.println("Bła zamykania pliku: " + e.getMessage());
                        }
                    })
                    .blockLast(Duration.ofMinutes(5));
        } catch (Exception e) {
            System.err.println("Błąd przy tworzeniu pliku: " + e.getMessage());
        }
    }

    private static String mapUserToXml(User user) {
        return String.format("  <user>\n" +
                "    <id>%d</id>\n" +
                "    <name>%s</name>\n" +
                "    <email>%s</email>\n" +
                "  </user>\n", user.getId(), user.getName(), user.getEmail());
    }
}
