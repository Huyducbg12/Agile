package udpm.hn.banmaytinh.core.admin.customer.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CustomerCreateUpdateRequest {

    @NotBlank(message = "Ten khach hang khong duoc de trong")
    @Size(min = 2, max = 100, message = "Ten khach hang phai tu 2-100 ky tu")
    private String customerName;

    @NotBlank(message = "So dien thoai khong duoc de trong")
    @Pattern(regexp = "^(03|05|07|08|09)[0-9]{8}$", message = "So dien thoai khong hop le")
    private String customerPhone;

    @Email(message = "Email khong hop le")
    @Size(max = 255, message = "Email khong duoc qua 255 ky tu")
    private String customerEmail;

    @Size(max = 2000, message = "URL anh khong duoc qua 2000 ky tu")
    private String customerAvatar;

    private String customerIdAccount;

    private String customerDescription;

    private Integer customerStatus;

    @NotBlank(message = "Gioi tinh khong duoc de trong")
    private String customerGender;

    @NotNull(message = "Ngay sinh khong duoc de trong")
    private LocalDate customerBirthday;
}
