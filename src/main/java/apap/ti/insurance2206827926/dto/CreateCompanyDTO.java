package apap.ti.insurance2206827926.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCompanyDTO {
    private String name;
    private String email;
    private String contact;
    private String address;

    @Builder.Default
    private List<Long> listCoverageId = new ArrayList<>();
}