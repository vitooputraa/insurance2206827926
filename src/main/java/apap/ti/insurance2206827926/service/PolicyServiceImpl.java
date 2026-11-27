package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.dto.CreatePolicyRegisteredDTO;
import apap.ti.insurance2206827926.dto.CreatePolicyWithPatientDTO;
import apap.ti.insurance2206827926.dto.PolicyStatResponseDTO;
import apap.ti.insurance2206827926.dto.UpdatePolicyDTO;
import apap.ti.insurance2206827926.exception.PolicyLimitExceededException;
import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.model.Patient;
import apap.ti.insurance2206827926.model.Policy;
import apap.ti.insurance2206827926.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final PatientService patientService;
    private final CompanyService companyService;

    @Autowired
    public PolicyServiceImpl(
            PolicyRepository policyRepository,
            PatientService patientService,
            CompanyService companyService) {
        this.policyRepository = policyRepository;
        this.patientService = patientService;
        this.companyService = companyService;
    }

    @Override
    @Transactional
    public List<Policy> getAllPolicies() {
        List<Policy> policies = policyRepository.findAllByOrderByIdAsc();
        for (Policy policy : policies) {
            synchronizePolicyStatus(policy);
        }
        return policies;
    }

    @Override
    @Transactional
    public List<Policy> getFilteredPolicies(Integer status, Long minCoverage, Long maxCoverage) {
        List<Policy> policies = getAllPolicies();
        return policies.stream()
                .filter(p -> status == null || (p.getStatus() != null && p.getStatus().equals(status)))
                .filter(p -> minCoverage == null
                        || (p.getTotalCoverage() != null && p.getTotalCoverage() >= minCoverage))
                .filter(p -> maxCoverage == null
                        || (p.getTotalCoverage() != null && p.getTotalCoverage() <= maxCoverage))
                .toList();
    }

    @Override
    @Transactional
    public Policy getPolicyById(String id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Policy dengan ID " + id + " tidak ditemukan."));
        synchronizePolicyStatus(policy);
        return policy;
    }

    @Override
    @Transactional
    public Policy createPolicyForRegisteredPatient(String nik, CreatePolicyRegisteredDTO dto) {
        if (dto.getCompanyId() == null || dto.getExpiryDate() == null) {
            throw new IllegalArgumentException("Seluruh field bersifat wajib.");
        }

        Patient patient = patientService.getPatientByNik(nik);
        Company company = companyService.getActiveCompanyById(dto.getCompanyId());

        long companyTotalCoverage = company.getTotalCoverage();
        long availableLimit = patient.getAvailableLimit();

        if (companyTotalCoverage > availableLimit) {
            throw new PolicyLimitExceededException(
                    patient.getId(),
                    patient.getNik(),
                    availableLimit,
                    companyTotalCoverage);
        }

        String policyId = generatePolicyId(patient.getName(), company.getName());
        String admin = "Kurnia";

        Policy policy = Policy.builder()
                .id(policyId)
                .patient(patient)
                .company(company)
                .status(0)
                .expiryDate(dto.getExpiryDate())
                .totalCoverage(companyTotalCoverage)
                .totalCovered(0L)
                .createdBy(admin)
                .updatedBy(admin)
                .build();

        synchronizePolicyStatus(policy);
        return policyRepository.save(policy);
    }

    @Override
    @Transactional
    public Policy createPolicyWithNewPatient(CreatePolicyWithPatientDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()
                || dto.getNik() == null || dto.getNik().isBlank()
                || dto.getEmail() == null || dto.getEmail().isBlank()
                || dto.getGender() == null
                || dto.getBirthDate() == null
                || dto.getPClass() == null
                || dto.getExpiryDate() == null
                || dto.getCompanyId() == null) {
            throw new IllegalArgumentException("Seluruh field bersifat wajib.");
        }

        String admin = "Kurnia";
        Patient newPatient = Patient.builder()
                .name(dto.getName().trim())
                .nik(dto.getNik().trim())
                .email(dto.getEmail().trim())
                .gender(dto.getGender())
                .birthDate(dto.getBirthDate())
                .pClass(dto.getPClass())
                .createdBy(admin)
                .updatedBy(admin)
                .build();

        Patient savedPatient = patientService.createPatient(newPatient);
        Company company = companyService.getActiveCompanyById(dto.getCompanyId());

        long companyTotalCoverage = company.getTotalCoverage();
        long availableLimit = savedPatient.getAvailableLimit();

        if (companyTotalCoverage > availableLimit) {
            // Transactional rollback akan membatalkan penyimpanan Patient baru secara
            // otomatis
            throw new PolicyLimitExceededException(
                    savedPatient.getId(),
                    savedPatient.getNik(),
                    availableLimit,
                    companyTotalCoverage);
        }

        String policyId = generatePolicyId(savedPatient.getName(), company.getName());

        Policy policy = Policy.builder()
                .id(policyId)
                .patient(savedPatient)
                .company(company)
                .status(0)
                .expiryDate(dto.getExpiryDate())
                .totalCoverage(companyTotalCoverage)
                .totalCovered(0L)
                .createdBy(admin)
                .updatedBy(admin)
                .build();

        synchronizePolicyStatus(policy);
        return policyRepository.save(policy);
    }

    @Override
    @Transactional
    public Policy updatePolicy(UpdatePolicyDTO dto) {
        if (dto.getId() == null || dto.getExpiryDate() == null) {
            throw new IllegalArgumentException("Expiry Date wajib diisi.");
        }

        Policy policy = getPolicyById(dto.getId());

        if (policy.getStatus() == 4) {
            throw new IllegalArgumentException("Policy yang sudah dibatalkan (Cancelled) tidak dapat diubah.");
        }
        if (policy.getStatus() == 2) {
            throw new IllegalArgumentException("Policy yang sudah Fully Claimed tidak dapat diubah.");
        }

        policy.setExpiryDate(dto.getExpiryDate());
        policy.setUpdatedBy("Kurnia");
        synchronizePolicyStatus(policy);
        return policyRepository.save(policy);
    }

    @Override
    @Transactional
    public Policy cancelPolicy(String id) {
        Policy policy = getPolicyById(id);

        if (policy.getStatus() != 0) {
            throw new IllegalArgumentException("Policy hanya dapat dibatalkan apabila masih berstatus Created.");
        }

        policy.setStatus(4);
        policy.setUpdatedBy("Kurnia");
        return policyRepository.save(policy);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyStatResponseDTO getPolicyStatistics(String period, int year) {
        List<Policy> policiesInYear = policyRepository.findAll().stream()
                .filter(p -> p.getCreatedAt() != null && p.getCreatedAt().getYear() == year)
                .toList();

        boolean isQuarter = "Quarter".equalsIgnoreCase(period);
        List<String> labels = new ArrayList<>();
        List<Long> counts = new ArrayList<>();

        if (isQuarter) {
            labels = List.of("Q1", "Q2", "Q3", "Q4");
            long[] quarterBuckets = new long[4];
            for (Policy p : policiesInYear) {
                int month = p.getCreatedAt().getMonthValue();
                int qIndex = (month - 1) / 3;
                quarterBuckets[qIndex]++;
            }
            for (long count : quarterBuckets) {
                counts.add(count);
            }
        } else {
            labels = List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sept", "Oct", "Nov", "Dec");
            long[] monthBuckets = new long[12];
            for (Policy p : policiesInYear) {
                int month = p.getCreatedAt().getMonthValue();
                monthBuckets[month - 1]++;
            }
            for (long count : monthBuckets) {
                counts.add(count);
            }
        }

        return PolicyStatResponseDTO.builder()
                .period(isQuarter ? "Quarter" : "Monthly")
                .year(year)
                .labels(labels)
                .data(counts)
                .build();
    }

    private void synchronizePolicyStatus(Policy policy) {
        if (policy.getStatus() == null || policy.getStatus() == 4) {
            return;
        }

        long totalCoverage = policy.getTotalCoverage() != null ? policy.getTotalCoverage() : 0L;
        long totalCovered = policy.getTotalCovered() != null ? policy.getTotalCovered() : 0L;
        int currentStatus = policy.getStatus();
        int computedStatus;

        if (totalCoverage > 0 && totalCovered >= totalCoverage) {
            computedStatus = 2; // Fully Claimed (tidak dapat berubah menjadi Expired)
        } else if (policy.getExpiryDate() != null && LocalDate.now().isAfter(policy.getExpiryDate())) {
            computedStatus = 3; // Expired
        } else if (totalCovered > 0) {
            computedStatus = 1; // Partially Claimed
        } else {
            computedStatus = 0; // Created
        }

        if (currentStatus != computedStatus) {
            policy.setStatus(computedStatus);
            policyRepository.save(policy);
        }
    }

    private String generatePolicyId(String patientName, String companyName) {
        String cleanPatient = patientName.trim().replaceAll("\\s+", " ");
        String[] parts = cleanPatient.split(" ");
        String patientCode;
        if (parts.length >= 2) {
            String firstInitial = parts[0].substring(0, 1);
            String lastInitial = parts[1].substring(0, 1);
            patientCode = (firstInitial + lastInitial).toUpperCase(Locale.ROOT);
        } else {
            String padded = (parts[0] + "XX").substring(0, 2);
            patientCode = padded.toUpperCase(Locale.ROOT);
        }

        String cleanCompany = companyName.trim().replaceAll("\\s+", "");
        String companyCode = (cleanCompany + "XXX").substring(0, 3).toUpperCase(Locale.ROOT);

        long sequence = policyRepository.count() + 1;
        String candidateId = String.format("POL%s%s%04d", patientCode, companyCode, sequence);

        while (policyRepository.existsById(candidateId)) {
            sequence++;
            candidateId = String.format("POL%s%s%04d", patientCode, companyCode, sequence);
        }

        return candidateId;
    }
}