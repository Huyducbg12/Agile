package udpm.hn.banmaytinh.infrastructure.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.infrastructure.notification.config.NotificationProperties;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final NotificationProperties notificationProperties;

    public void sendNewStaffEmail(String toEmail, String fullName, String staffCode, String username, String password) {
        sendMail(
                toEmail,
                "Tai khoan nhan vien moi - TechFlow Laptop",
                """
                        Xin chao %s,

                        Tai khoan nhan vien cua ban da duoc tao thanh cong.
                        Ma nhan vien: %s
                        Ten dang nhap: %s
                        Mat khau tam thoi: %s

                        Vui long dang nhap va doi mat khau ngay sau lan dau su dung.
                        """.formatted(fullName, staffCode, username, password),
                "STAFF"
        );
    }

    public void sendNewCustomerEmail(String toEmail, String fullName, String customerCode, String username, String password) {
        sendMail(
                toEmail,
                "Tai khoan khach hang moi - TechFlow Laptop",
                """
                        Xin chao %s,

                        Tai khoan khach hang cua ban da duoc tao thanh cong.
                        Ma khach hang: %s
                        Ten dang nhap: %s
                        Mat khau tam thoi: %s

                        Vui long dang nhap va doi mat khau ngay sau lan dau su dung.
                        """.formatted(fullName, customerCode, username, password),
                "CUSTOMER"
        );
    }

    public void sendResetPasswordEmail(String toEmail, String fullName, String username, String password) {
        sendMail(
                toEmail,
                "Dat lai mat khau - TechFlow Laptop",
                """
                        Xin chao %s,

                        He thong vua tao mot mat khau tam thoi moi cho tai khoan %s.
                        Mat khau tam thoi: %s

                        Vui long dang nhap va doi mat khau ngay de dam bao an toan.
                        """.formatted(fullName, username, password),
                "RESET_PASSWORD"
        );
    }

    public void sendVoucherCreatedEmail(String toEmail, String fullName, String voucherCode, String voucherName, LocalDateTime startDate, LocalDateTime endDate) {
        sendMail(
                toEmail,
                "Ban vua nhan duoc voucher moi - TechFlow Laptop",
                """
                        Xin chao %s,

                        He thong vua cap cho ban voucher:
                        Ma voucher: %s
                        Ten voucher: %s
                        Bat dau: %s
                        Ket thuc: %s

                        Vui long dang nhap de xem chi tiet va su dung khi thanh toan.
                        """.formatted(
                        fullName,
                        voucherCode,
                        voucherName,
                        formatDateTime(startDate),
                        formatDateTime(endDate)
                ),
                "VOUCHER"
        );
    }

    public void sendPromotionCreatedEmail(String toEmail, String fullName, String discountCode, String discountName, LocalDateTime startDate, LocalDateTime endDate) {
        sendMail(
                toEmail,
                "Thong bao dot giam gia moi - TechFlow Laptop",
                """
                        Xin chao %s,

                        TechFlow Laptop vua tao dot giam gia moi:
                        Ma dot giam gia: %s
                        Ten dot giam gia: %s
                        Bat dau: %s
                        Ket thuc: %s

                        Truy cap website de cap nhat gia uu dai moi nhat.
                        """.formatted(
                        fullName,
                        discountCode,
                        discountName,
                        formatDateTime(startDate),
                        formatDateTime(endDate)
                ),
                "PROMOTION"
        );
    }

    private void sendMail(String toEmail, String subject, String body, String category) {
        if (isBlank(toEmail)) {
            return;
        }

        NotificationProperties.Mail mailProperties = notificationProperties.getMail();
        if (!mailProperties.isEnabled()) {
            log.info("""
                            [MAIL_PREVIEW][{}]
                            to={}
                            subject={}
                            body={}
                            """,
                    category,
                    toEmail,
                    subject,
                    body
            );
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            handleFailure("Chua khoi tao duoc JavaMailSender de gui mail " + category);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (!isBlank(mailProperties.getFromAddress())) {
                message.setFrom(mailProperties.getFromAddress());
            }
            message.setTo(toEmail.trim());
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("[MAIL_SENT][{}] to={} subject={}", category, toEmail, subject);
        } catch (Exception exception) {
            handleFailure("Khong the gui mail " + category + " toi " + toEmail + ": " + exception.getMessage());
        }
    }

    private void handleFailure(String message) {
        if (notificationProperties.isFailOnError()) {
            throw new IllegalStateException(message);
        }
        log.error(message);
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "Khong gioi han" : value.format(DATE_TIME_FORMATTER);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
