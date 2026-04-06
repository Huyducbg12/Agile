package udpm.hn.banmaytinh.core.admin.statistics.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdChartResponse {

    private String name;

    private Long value;
}
