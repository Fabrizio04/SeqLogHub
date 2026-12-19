package it.fabry.springbootservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
public class LogTestController {

    private static final Logger log = LoggerFactory.getLogger(LogTestController.class);

    @GetMapping("/info")
    public String logInfo() {
        MDC.put("Endpoint", "/api/logs/info");
        try {
            log.info("Richiesta INFO ricevuta dal controller Spring Boot");
        } finally {
            MDC.clear();
        }
        return "Log INFO inviato a Seq!";
    }

    @GetMapping("/warn")
    public String logWarn() {
        log.warn("Attenzione: simulazione di warning o latenza elevata");
        return "Log WARN inviato a Seq!";
    }

    @GetMapping("/error")
    public String logError() {
        try {
            int result = 100 / 0;
        } catch (ArithmeticException ex) {
            log.error("Errore durante il calcolo simulato in Spring Boot", ex);
        }
        return "Log ERROR con stack trace inviato a Seq!";
    }
}