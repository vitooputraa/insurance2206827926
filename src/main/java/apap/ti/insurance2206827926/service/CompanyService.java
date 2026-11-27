package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.dto.CreateCompanyDTO;
import apap.ti.insurance2206827926.dto.UpdateCompanyDTO;
import apap.ti.insurance2206827926.model.Company;

import java.util.List;
import java.util.UUID;

public interface CompanyService {
    List<Company> getAllActiveCompanies();

    Company getActiveCompanyById(UUID id);

    long countActiveCompanies();

    Company createCompany(CreateCompanyDTO dto);

    Company updateCompany(UpdateCompanyDTO dto);

    Company softDeleteCompany(UUID id);
}