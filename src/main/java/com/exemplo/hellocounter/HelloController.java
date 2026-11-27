package com.exemplo.hellocounter;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final HelloCounterRepository repository;
    private final String greeting;

    // app.greeting vem do application.properties, que por sua vez lê a variável APP_GREETING
    public HelloController(HelloCounterRepository repository,
                           @Value("${app.greeting}") String greeting) {
        this.repository = repository;
        this.greeting = greeting;
    }

    @GetMapping("/hello")
    @Transactional
    public Map<String, Object> hello() {
        long total = repository.incrementAndGet();
        return Map.of(
                "mensagem", greeting,
                "chamadas", total,
                // No Kubernetes o hostname é o nome do Pod: útil para ver qual réplica respondeu
                "pod", hostname());
    }

    private static String hostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "desconhecido";
        }
    }
}
