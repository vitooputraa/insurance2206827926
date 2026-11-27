package apap.ti.insurance2206827926.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpgradeClassDTO {
    private UUID patientId;
    private Integer pClass;
}