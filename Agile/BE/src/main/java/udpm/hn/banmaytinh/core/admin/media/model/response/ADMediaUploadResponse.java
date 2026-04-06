package udpm.hn.banmaytinh.core.admin.media.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ADMediaUploadResponse {

    private String originalFilename;

    private String storedFilename;

    private String module;

    private String relativePath;

    private String url;

    private String contentType;

    private Long size;
}
