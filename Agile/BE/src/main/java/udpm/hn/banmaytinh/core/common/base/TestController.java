package udpm.hn.banmaytinh.core.common.base;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class TestController {

    @GetMapping("/admin/ping")
    public ResponseEntity<?> admin() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "BE dang chay OK!");
        response.put("status", "success");
        return Helper.createResponseEntity(ResponseObject.successForward(response, "Ping thanh cong"));
    }
}
