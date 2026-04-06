package udpm.hn.banmaytinh.core.admin.thuonghieu.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ThuongHieuDTO {

    private String id;

    private String maThuongHieu;

    private String tenThuongHieu;
}
