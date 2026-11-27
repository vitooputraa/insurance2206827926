package apap.ti.insurance2206827926.dto;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePolicyRegisteredDTO {
    private UUID companyId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;
}