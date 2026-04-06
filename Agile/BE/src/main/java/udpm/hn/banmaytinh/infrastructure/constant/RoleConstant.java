package udpm.hn.banmaytinh.infrastructure.constant;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public enum RoleConstant {

    QUAN_LY("Quan Ly"),
    NHAN_VIEN("Nhan Vien"),
    KHACH_HANG("Khach Hang");

    private final String nameInVietnamese;

    RoleConstant(String nameInVietnamese) {
        this.nameInVietnamese = nameInVietnamese;
    }

    public static List<String> getAllRoles() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    public static List<String> getAllRolesInVietnamese() {
        return Arrays.stream(values())
                .map(RoleConstant::getNameInVietnamese)
                .collect(Collectors.toList());
    }
}
