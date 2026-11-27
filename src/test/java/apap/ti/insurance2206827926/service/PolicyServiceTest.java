package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.model.Patient;
import apap.ti.insurance2206827926.model.Policy;
import apap.ti.insurance2206827926.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private PatientService patientService;

    @Mock
    private CompanyService companyService;

    @InjectMocks
    private PolicyServiceImpl policyService;

    private List<Policy> samplePolicies;

    @BeforeEach
    void setUp() {
        Patient patient = Patient.builder()
                .id(UUID.randomUUID())
                .nik("32759384729481272")
                .name("Upin Ibin")
                .gender(0)
                .birthDate(LocalDate.of(2000, 1, 1))
                .email("upin@apapmedika.id")
                .pClass(1)
                .build();

        Company company = Company.builder()
                .id(UUID.randomUUID())
                .name("AmanTrust Assurance")
                .contact("+622198765432")
                .email("cs@amantrust.id")
                .address("Jakarta")
                .build();

        Policy p1 = Policy.builder()
                .id("POLUIAMA0001")
                .patient(patient)
                .company(company)
                .status(0) // Created
                .expiryDate(LocalDate.now().plusYears(1))
                .totalCoverage(99_500_000L)
                .totalCovered(0L)
                .build();

        Policy p2 = Policy.builder()
                .id("POLUIAMA0002")
                .patient(patient)
                .company(company)
                .status(1) // Partially Claimed
                .expiryDate(LocalDate.now().plusYears(1))
                .totalCoverage(45_000_000L)
                .totalCovered(10_000_000L)
                .build();

        Policy p3 = Policy.builder()
                .id("POLUIAMA0003")
                .patient(patient)
                .company(company)
                .status(0) // Created
                .expiryDate(LocalDate.now().plusYears(1))
                .totalCoverage(15_000_000L)
                .totalCovered(0L)
                .build();

        Policy p4 = Policy.builder()
                .id("POLUIAMA0004")
                .patient(patient)
                .company(company)
                .status(4) // Cancelled
                .expiryDate(LocalDate.now().plusYears(1))
                .totalCoverage(30_000_000L)
                .totalCovered(0L)
                .build();

        samplePolicies = List.of(p1, p2, p3, p4);
    }

    @Test
    void testGetFilteredPolicies_NoFilter_ReturnsAllPolicies() {
        when(policyRepository.findAllByOrderByIdAsc()).thenReturn(samplePolicies);

        List<Policy> result = policyService.getFilteredPolicies(null, null, null);

        assertEquals(4, result.size());
    }

    @Test
    void testGetFilteredPolicies_FilterByStatus_ReturnsMatchingPolicies() {
        when(policyRepository.findAllByOrderByIdAsc()).thenReturn(samplePolicies);

        List<Policy> result = policyService.getFilteredPolicies(0, null, null);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getStatus() == 0));
    }

    @Test
    void testGetFilteredPolicies_FilterByCoverageRange_ReturnsMatchingPolicies() {
        when(policyRepository.findAllByOrderByIdAsc()).thenReturn(samplePolicies);

        List<Policy> result = policyService.getFilteredPolicies(null, 20_000_000L, 50_000_000L);

        assertEquals(2, result.size());
        assertTrue(result.stream()
                .allMatch(p -> p.getTotalCoverage() >= 20_000_000L && p.getTotalCoverage() <= 50_000_000L));
    }

    @Test
    void testGetFilteredPolicies_FilterByStatusAndCoverageRange_ReturnsMatchingPolicies() {
        when(policyRepository.findAllByOrderByIdAsc()).thenReturn(samplePolicies);

        List<Policy> result = policyService.getFilteredPolicies(0, 50_000_000L, 100_000_000L);

        assertEquals(1, result.size());
        assertEquals("POLUIAMA0001", result.get(0).getId());
    }

    @Test
    void testGetFilteredPolicies_NoMatchingFilter_ReturnsEmptyList() {
        when(policyRepository.findAllByOrderByIdAsc()).thenReturn(samplePolicies);

        List<Policy> result = policyService.getFilteredPolicies(2, 80_000_000L, 100_000_000L);

        assertTrue(result.isEmpty());
    }
}