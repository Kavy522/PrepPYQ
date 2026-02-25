package testapp.preppyq.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class Msg91Service {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${msg91.authkey}")
    private String authKey;

    @Value("${msg91.otp.expire-minutes:5}")
    private int otpExpireMinutes;

    @Value("${msg91.base-url:https://api.msg91.com}")
    private String baseUrl;

    @Value("${msg91.sms.endpoint:/api/v2/sendsms}")
    private String smsEndpoint;

    @Value("${msg91.sms.sender:MSG91}")
    private String sender;

    @Value("${msg91.sms.route:4}")
    private String route;

    @Value("${msg91.sms.country:91}")
    private String countryCode;

    @Value("${msg91.sms.template-id:}")
    private String templateId;

    public Mono<String> sendOtp(String mobile, String otp) {
        String message = String.format("Your PrepPYQ OTP is %s. Valid for %d mins. Do not share this code.", 
                                        otp, otpExpireMinutes);

        Map<String, Object> smsRequest = new HashMap<>();
        smsRequest.put("sender", sender);
        smsRequest.put("route", route);
        smsRequest.put("country", countryCode);
        smsRequest.put("sms", List.of(Map.of(
                "message", message,
                "to", List.of(mobile)
        )));

        if (StringUtils.hasText(templateId)) {
            smsRequest.put("DLT_TE_ID", templateId);
        }

        return webClient.post()
                .uri(baseUrl + smsEndpoint)
                .header("Content-Type", "application/json")
                .header("authkey", authKey)
                .bodyValue(smsRequest)
                .exchangeToMono(clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .flatMap(responseBody -> {
                                    if (!clientResponse.statusCode().is2xxSuccessful()) {
                                        String errorMessage = String.format(
                                                "MSG91 API returned HTTP %d: %s",
                                                clientResponse.statusCode().value(),
                                                responseBody);
                                        return Mono.error(new RuntimeException(errorMessage));
                                    }

                                    if (!isSuccessfulResponse(responseBody)) {
                                        return Mono.error(new RuntimeException(
                                                "MSG91 rejected OTP request: " + responseBody));
                                    }

                                    return Mono.just(responseBody);
                                }))
                .doOnSuccess(response -> log.info("MSG91 response: {}", response))
                .doOnError(error -> log.error("MSG91 error: {}", error.getMessage(), error));
    }

    public Mono<String> resendOtp(String mobile, String otp) {
        String url = "https://api.msg91.com/api/v5/otp/retry";

        Map<String, Object> requestBody = Map.of(
                "mobile", "91" + mobile,
                "authkey", authKey,
                "retrytype", "voice"
        );

        return webClient.post()
                .uri(url)
                .header("Content-Type", "application/json")
                .header("authkey", authKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(response -> log.info("MSG91 resend response: {}", response))
                .doOnError(error -> log.error("MSG91 resend error: {}", error.getMessage()));
    }

    private boolean isSuccessfulResponse(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return false;
        }

        try {
            JsonNode root = objectMapper.readTree(responseBody);

            if (root.has("type")) {
                return "success".equalsIgnoreCase(root.path("type").asText(""));
            }

            if (root.has("status")) {
                String status = root.path("status").asText("");
                return "success".equalsIgnoreCase(status) || "ok".equalsIgnoreCase(status);
            }

            if (root.has("message")) {
                String message = root.path("message").asText("").toLowerCase(Locale.ROOT);
                if (message.contains("error") || message.contains("failed")) {
                    return false;
                }
            }

            return true;
        } catch (Exception parseError) {
            return !responseBody.toLowerCase(Locale.ROOT).contains("error");
        }
    }
}
