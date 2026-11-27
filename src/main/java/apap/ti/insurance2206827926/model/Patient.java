package apap.ti.insurance2206827926.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "patient")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String nik;

    @Column(nullable = false)
    private String name;

    /**
     * 0: Laki-laki (Male)
     * 1: Perempuan (Female)
     */
    @Column(nullable = false)
    private Integer gender;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false)
    private String email;

    /**
     * 1: Limit Rp100.000.000
     * 2: Limit Rp50.000.000
     * 3: Limit Rp25.000.000
     */
    @Column(name = "p_class", nullable = false)
    private Integer pClass;

    @OneToMany(mappedBy = "patient", fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Policy> listPolicy = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    public long getInsuranceLimit() {
        if (pClass == null)
            return 0L;
        return switch (pClass) {
            case 1 -> 100_000_000L;
            case 2 -> 50_000_000L;
            case 3 -> 25_000_000L;
            default -> 0L;
        };
    }

    public long getAvailableLimit() {
        long usedCoverage = 0L;
        if (listPolicy != null) {
            usedCoverage = listPolicy.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus() != 4) // 4 = Cancelled
                    .mapToLong(p -> p.getTotalCoverage() != null ? p.getTotalCoverage() : 0L)
                    .sum();
        }
        return getInsuranceLimit() - usedCoverage;
    }
}