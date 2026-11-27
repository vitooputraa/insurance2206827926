package apap.ti.insurance2206827926.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyStatResponseDTO {
    private String period;
    private Integer year;
    private List<String> labels;
    private List<Long> data;
}