package udpm.hn.banmaytinh.infrastructure.notification.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "notification")
public class NotificationProperties {

    private boolean failOnError = false;

    private Mail mail = new Mail();

    private Sms sms = new Sms();

    @Getter
    @Setter
    public static class Mail {

        private boolean enabled = false;

        private String fromAddress;

        private String fromName = "TechFlow Laptop";
    }

    @Getter
    @Setter
    public static class Sms {

        private boolean enabled = false;

        private String providerUrl;

        private String apiKey;

        private String apiKeyHeader = "X-API-Key";

        private String sender = "TechFlow";

        private String phoneField = "phone";

        private String messageField = "message";

        private String senderField = "sender";

        private int timeoutSeconds = 15;
    }
}
