package apap.ti.insurance2206827926.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public class PolicyLimitExceededException extends RuntimeException {
    private final UUID patientId;
    private final String patientNik;
    private final Long availableLimit;
    private final Long companyTotalCoverage;

    public PolicyLimitExceededException(UUID patientId, String patientNik, Long availableLimit,
            Long companyTotalCoverage) {
        super("New Policy Total Coverage Exceeds Patient Available Limit");
        this.patientId = patientId;
        this.patientNik = patientNik;
        this.availableLimit = availableLimit;
        this.companyTotalCoverage = companyTotalCoverage;
    }
}