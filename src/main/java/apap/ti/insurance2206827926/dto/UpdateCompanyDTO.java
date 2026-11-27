package apap.ti.insurance2206827926.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCompanyDTO {
    private UUID id;
    private String name;
    private String email;
    private String contact;
    private String address;

    @Builder.Default
    private List<Long> listCoverageId = new ArrayList<>();
}