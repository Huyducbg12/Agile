package udpm.hn.banmaytinh.infrastructure.sms;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.infrastructure.notification.config.NotificationProperties;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class SmsService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final NotificationProperties notificationProperties;

    public void sendNewStaffSms(String phoneNumber, String fullName, String username, String password) {
        sendSms(
                phoneNumber,
                "Tai khoan nhan vien moi cua " + fullName
                        + ". Dang nhap: " + username
                        + ", mat khau tam: " + password
                        + ". Vui long doi mat khau sau khi dang nhap.",
                "NEW_STAFF"
        );
    }

    public void sendNewCustomerSms(String phoneNumber, String fullName, String username, String password) {
        sendSms(
                phoneNumber,
                "Xin chao " + fullName
                        + ". Tai khoan mua hang cua ban da duoc tao. Dang nhap: " + username
                        + ", mat khau tam: " + password
                        + ". Vui long doi mat khau sau khi dang nhap.",
                "NEW_CUSTOMER"
        );
    }

    public void sendResetPasswordSms(String phoneNumber, String fullName, String username, String password) {
        sendSms(
                phoneNumber,
                "Xin chao " + fullName
                        + ". Mat khau moi cho tai khoan " + username
                        + " la: " + password
                        + ". Vui long doi mat khau ngay sau khi dang nhap.",
                "RESET_PASSWORD"
        );
    }

    public void sendVoucherSms(String phoneNumber, String customerName, String voucherCode, String voucherName, LocalDateTime endDate) {
        String expiry = endDate == null ? "khong gioi han" : endDate.format(DATE_TIME_FORMATTER);
        sendSms(
                phoneNumber,
                "Xin chao " + customerName
                        + ". Ban vua nhan duoc voucher " + voucherName
                        + " (" + voucherCode + "). Han su dung den " + expiry + ".",
                "VOUCHER"
        );
    }

    public void sendPromotionSms(String phoneNumber, String customerName, String promotionName, LocalDateTime startDate, LocalDateTime endDate) {
        String start = startDate == null ? "ngay bay gio" : startDate.format(DATE_TIME_FORMATTER);
        String end = endDate == null ? "khong gioi han" : endDate.format(DATE_TIME_FORMATTER);
        sendSms(
                phoneNumber,
                "Xin chao " + customerName
                        + ". TechFlow dang co dot giam gia " + promotionName
                        + " tu " + start + " den " + end + ".",
                "PROMOTION"
        );
    }

    private void sendSms(String phoneNumber, String message, String category) {
        if (isBlank(phoneNumber)) {
            return;
        }

        NotificationProperties.Sms smsProperties = notificationProperties.getSms();
        if (!smsProperties.isEnabled() || isBlank(smsProperties.getProviderUrl())) {
            log.info("""
                            [SMS_PREVIEW][{}]
                            to={}
                            message={}
                            """,
                    category,
                    phoneNumber,
                    message
            );
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put(defaultValue(smsProperties.getPhoneField(), "phone"), phoneNumber);
        payload.put(defaultValue(smsProperties.getMessageField(), "message"), message);
        if (!isBlank(smsProperties.getSender())) {
            payload.put(defaultValue(smsProperties.getSenderField(), "sender"), smsProperties.getSender());
        }

        try {
            String body = toJson(payload);
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(smsProperties.getProviderUrl()))
                    .timeout(Duration.ofSeconds(Math.max(5, smsProperties.getTimeoutSeconds())))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));

            if (!isBlank(smsProperties.getApiKey())) {
                requestBuilder.header(defaultValue(smsProperties.getApiKeyHeader(), "X-API-Key"), smsProperties.getApiKey());
            }

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(Math.max(5, smsProperties.getTimeoutSeconds())))
                    .build();
            HttpResponse<String> response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                handleFailure("SMS provider tra ve ma loi " + response.statusCode() + " cho " + category);
                return;
            }

            log.info("[SMS_SENT][{}] to={} status={}", category, phoneNumber, response.statusCode());
        } catch (IOException | InterruptedException exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            handleFailure("Khong the gui SMS " + category + " toi " + phoneNumber + ": " + exception.getMessage());
        }
    }

    private void handleFailure(String message) {
        if (notificationProperties.isFailOnError()) {
            throw new IllegalStateException(message);
        }
        log.error(message);
    }

    private String defaultValue(String value, String fallback) {
        return isBlank(value) ? fallback : value.trim();
    }

    private String toJson(Map<String, Object> payload) {
        StringBuilder builder = new StringBuilder("{");
        boolean isFirst = true;
        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            if (!isFirst) {
                builder.append(',');
            }
            builder.append('"')
                    .append(escapeJson(entry.getKey()))
                    .append('"')
                    .append(':')
                    .append('"')
                    .append(escapeJson(String.valueOf(entry.getValue())))
                    .append('"');
            isFirst = false;
        }
        builder.append('}');
        return builder.toString();
    }

    private String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
