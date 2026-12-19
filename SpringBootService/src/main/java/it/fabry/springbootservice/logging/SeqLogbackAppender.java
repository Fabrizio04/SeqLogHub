package it.fabry.springbootservice.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.AppenderBase;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Map;

public class SeqLogbackAppender extends AppenderBase<ILoggingEvent> {

    private String serverUrl = "http://localhost:5341";
    private String apiKey = "";
    private String application = "SpringBootService";
    private String environment = "Development";

    private HttpClient httpClient;

    @Override
    public void start() {
        this.httpClient = HttpClient.newHttpClient();
        super.start();
    }

    @Override
    protected void append(ILoggingEvent event) {
        try {
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"@t\":\"").append(Instant.ofEpochMilli(event.getTimeStamp())).append("\",");
            json.append("\"@l\":\"").append(mapLevel(event.getLevel().toString())).append("\",");
            json.append("\"@mt\":").append(escapeJson(event.getFormattedMessage())).append(",");
            json.append("\"Application\":").append(escapeJson(application)).append(",");
            json.append("\"Environment\":").append(escapeJson(environment)).append(",");
            json.append("\"LoggerName\":").append(escapeJson(event.getLoggerName())).append(",");
            json.append("\"ThreadName\":").append(escapeJson(event.getThreadName()));

            // Eventuali proprietà MDC
            Map<String, String> mdc = event.getMDCPropertyMap();
            if (mdc != null && !mdc.isEmpty()) {
                for (Map.Entry<String, String> entry : mdc.entrySet()) {
                    json.append(",").append(escapeJson(entry.getKey())).append(":").append(escapeJson(entry.getValue()));
                }
            }

            // Eventuale eccezione / stack trace
            if (event.getThrowableProxy() != null) {
                String stackTrace = ThrowableProxyUtil.asString(event.getThrowableProxy());
                json.append(",\"@x\":").append(escapeJson(stackTrace));
            }

            json.append("}");

            String url = serverUrl.endsWith("/") ? serverUrl + "ingest/clef" : serverUrl + "/ingest/clef";

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/vnd.serilog.clef")
                    .POST(HttpRequest.BodyPublishers.ofString(json.toString()));

            if (apiKey != null && !apiKey.isBlank()) {
                reqBuilder.header("X-Seq-ApiKey", apiKey);
            }

            // Invio asincrono per non bloccare i thread HTTP di Spring
            httpClient.sendAsync(reqBuilder.build(), HttpResponse.BodyHandlers.discarding());

        } catch (Exception e) {
            addError("Errore durante l'invio del log a Seq", e);
        }
    }

    private String mapLevel(String logbackLevel) {
        return switch (logbackLevel) {
            case "TRACE" -> "Verbose";
            case "DEBUG" -> "Debug";
            case "INFO" -> "Information";
            case "WARN" -> "Warning";
            case "ERROR" -> "Error";
            default -> "Information";
        };
    }

    private String escapeJson(String value) {
        if (value == null) return "null";
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }

    // Getter e Setter usati da logback-spring.xml
    public void setServerUrl(String serverUrl) { this.serverUrl = serverUrl; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public void setApplication(String application) { this.application = application; }
    public void setEnvironment(String environment) { this.environment = environment; }
}