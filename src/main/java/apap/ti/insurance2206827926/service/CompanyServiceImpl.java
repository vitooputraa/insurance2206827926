package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.dto.CreateCompanyDTO;
import apap.ti.insurance2206827926.dto.UpdateCompanyDTO;
import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.model.Coverage;
import apap.ti.insurance2206827926.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CoverageService coverageService;

    @Override
    public List<Company> getAllActiveCompanies() {
        return companyRepository.findAllByDeletedAtIsNull();
    }

    @Override
    public Company getActiveCompanyById(UUID id) {
        return companyRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Company dengan ID " + id + " tidak ditemukan."));
    }

    @Override
    public long countActiveCompanies() {
        return companyRepository.countByDeletedAtIsNull();
    }

    @Override
    @Transactional
    public Company createCompany(CreateCompanyDTO dto) {
        validateCompanyFields(dto.getName(), dto.getEmail(), dto.getContact(), dto.getAddress());

        List<Coverage> coverages = coverageService.getCoveragesByIds(dto.getListCoverageId());
        if (coverages.isEmpty()) {
            throw new IllegalArgumentException("Minimal terdapat 1 Coverage yang di-cover perusahaan.");
        }

        String admin = "Kurnia";
        Company company = Company.builder()
                .name(dto.getName().trim())
                .email(dto.getEmail().trim())
                .contact(dto.getContact().trim())
                .address(dto.getAddress().trim())
                .listCoverage(coverages)
                .createdBy(admin)
                .updatedBy(admin)
                .build();

        return companyRepository.save(company);
    }

    @Override
    @Transactional
    public Company updateCompany(UpdateCompanyDTO dto) {
        Company existing = getActiveCompanyById(dto.getId());
        validateCompanyFields(dto.getName(), dto.getEmail(), dto.getContact(), dto.getAddress());

        boolean hasPolicy = existing.getListPolicy() != null && !existing.getListPolicy().isEmpty();

        if (hasPolicy) {
            if (dto.getListCoverageId() != null && !dto.getListCoverageId().isEmpty()) {
                Set<Long> existingIds = existing.getListCoverage().stream()
                        .map(Coverage::getId)
                        .collect(Collectors.toSet());
                Set<Long> submittedIds = dto.getListCoverageId().stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                if (!existingIds.equals(submittedIds)) {
                    throw new IllegalArgumentException(
                            "Data coverage company tidak dapat diubah karena sudah terdapat Policy yang berkaitan.");
                }
            }
        } else {
            List<Coverage> updatedCoverages = coverageService.getCoveragesByIds(dto.getListCoverageId());
            if (updatedCoverages.isEmpty()) {
                throw new IllegalArgumentException("Minimal terdapat 1 Coverage yang di-cover perusahaan.");
            }
            existing.setListCoverage(updatedCoverages);
        }

        existing.setName(dto.getName().trim());
        existing.setEmail(dto.getEmail().trim());
        existing.setContact(dto.getContact().trim());
        existing.setAddress(dto.getAddress().trim());
        existing.setUpdatedBy("Kurnia");

        return companyRepository.save(existing);
    }

    @Override
    @Transactional
    public Company softDeleteCompany(UUID id) {
        Company company = getActiveCompanyById(id);

        if (company.getListPolicy() != null && !company.getListPolicy().isEmpty()) {
            throw new IllegalArgumentException(
                    "Data Company tidak dapat dihapus karena masih terdapat Policy yang berkaitan dengan company tersebut.");
        }

        company.setDeletedAt(LocalDateTime.now());
        company.setUpdatedBy("Kurnia");
        return companyRepository.save(company);
    }

    private void validateCompanyFields(String name, String email, String contact, String address) {
        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || contact == null || contact.isBlank()
                || address == null || address.isBlank()) {
            throw new IllegalArgumentException("Seluruh field data Company bersifat wajib.");
        }
    }
}