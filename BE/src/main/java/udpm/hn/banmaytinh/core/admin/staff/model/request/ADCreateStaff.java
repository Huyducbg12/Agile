package udpm.hn.banmaytinh.core.admin.staff.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ADCreateStaff {

    @NotBlank(message = "Ho ten khong duoc de trong")
    private String fullName;

    @NotBlank(message = "Chuc vu khong duoc de trong")
    private String role;

    @NotBlank(message = "CCCD khong duoc de trong")
    private String citizenIdentifyCard;

    private LocalDate birthday;

    private String hometown;

    private String gender;

    @NotBlank(message = "Email khong duoc de trong")
    @Email(message = "Email khong hop le")
    private String email;

    @NotBlank(message = "So dien thoai khong duoc de trong")
    @Pattern(regexp = "^(03|05|07|08|09)[0-9]{8}$", message = "So dien thoai khong hop le")
    private String phone;

    private String avatarUrl;

    private String provinceCity;

    private String ward;

    private String detailAddress;
}
