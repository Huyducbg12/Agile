package udpm.hn.banmaytinh.core.admin.media.service;

import org.springframework.web.multipart.MultipartFile;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface ADMediaService {

    ResponseObject<?> upload(MultipartFile file, String module);

    ResponseObject<?> delete(String path);
}
