package udpm.hn.banmaytinh.core.admin.media.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.banmaytinh.core.admin.media.service.ADMediaService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_MEDIA)
public class ADMediaController {

    private final ADMediaService mediaService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "module", required = false) String module
    ) {
        return Helper.createResponseEntity(mediaService.upload(file, module));
    }

    @DeleteMapping
    public ResponseEntity<?> delete(@RequestParam("path") String path) {
        return Helper.createResponseEntity(mediaService.delete(path));
    }
}
