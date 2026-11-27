package apap.ti.insurance2206827926.dto;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePolicyDTO {
    private String id;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;
}