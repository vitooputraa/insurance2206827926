package apap.ti.insurance2206827926.controller;

import apap.ti.insurance2206827926.dto.CreateCompanyDTO;
import apap.ti.insurance2206827926.dto.UpdateCompanyDTO;
import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.model.Coverage;
import apap.ti.insurance2206827926.service.CompanyService;
import apap.ti.insurance2206827926.service.CoverageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final CoverageService coverageService;

    @GetMapping("/all")
    public String viewAllCompany(Model model) {
        model.addAttribute("activePage", "company");
        model.addAttribute("listCompany", companyService.getAllActiveCompanies());
        return "company/viewall-company";
    }

    @GetMapping("/{id}")
    public String detailCompany(@PathVariable("id") UUID id, Model model) {
        Company company = companyService.getActiveCompanyById(id);
        boolean hasPolicy = company.getListPolicy() != null && !company.getListPolicy().isEmpty();

        model.addAttribute("activePage", "company");
        model.addAttribute("company", company);
        model.addAttribute("hasPolicy", hasPolicy);
        return "company/detail-company";
    }

    @GetMapping("/add")
    public String formAddCompany(Model model) {
        List<Coverage> allCoverages = coverageService.getAllCoverages();
        CreateCompanyDTO companyDTO = new CreateCompanyDTO();
        if (!allCoverages.isEmpty()) {
            companyDTO.getListCoverageId().add(allCoverages.get(0).getId());
        }

        model.addAttribute("activePage", "company");
        model.addAttribute("companyDTO", companyDTO);
        model.addAttribute("allCoverages", allCoverages);
        return "company/form-add-company";
    }

    @PostMapping("/add")
    public String submitAddCompany(@ModelAttribute("companyDTO") CreateCompanyDTO companyDTO, Model model) {
        model.addAttribute("activePage", "company");
        try {
            Company created = companyService.createCompany(companyDTO);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Berhasil menambahkan Company " + created.getName() + ".");
            model.addAttribute("backUrl", "/company/all");
            return "company/response-company";
        } catch (IllegalArgumentException e) {
            if (companyDTO.getListCoverageId() == null) {
                companyDTO.setListCoverageId(new ArrayList<>());
            }
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("allCoverages", coverageService.getAllCoverages());
            return "company/form-add-company";
        }
    }

    @GetMapping("/{id}/update")
    public String formUpdateCompany(@PathVariable("id") UUID id, Model model) {
        Company company = companyService.getActiveCompanyById(id);
        boolean hasPolicy = company.getListPolicy() != null && !company.getListPolicy().isEmpty();

        List<Long> selectedIds = company.getListCoverage().stream()
                .map(Coverage::getId)
                .collect(Collectors.toCollection(ArrayList::new));

        UpdateCompanyDTO companyDTO = UpdateCompanyDTO.builder()
                .id(company.getId())
                .name(company.getName())
                .email(company.getEmail())
                .contact(company.getContact())
                .address(company.getAddress())
                .listCoverageId(selectedIds)
                .build();

        model.addAttribute("activePage", "company");
        model.addAttribute("companyDTO", companyDTO);
        model.addAttribute("hasPolicy", hasPolicy);
        model.addAttribute("allCoverages", coverageService.getAllCoverages());
        return "company/form-update-company";
    }

    @PostMapping("/update")
    public String submitUpdateCompany(@ModelAttribute("companyDTO") UpdateCompanyDTO companyDTO, Model model) {
        model.addAttribute("activePage", "company");
        try {
            Company updated = companyService.updateCompany(companyDTO);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Data Company " + updated.getName() + " berhasil diubah.");
            model.addAttribute("backUrl", "/company/" + updated.getId());
            return "company/response-company";
        } catch (IllegalArgumentException e) {
            Company existing = companyService.getActiveCompanyById(companyDTO.getId());
            boolean hasPolicy = existing.getListPolicy() != null && !existing.getListPolicy().isEmpty();
            if (companyDTO.getListCoverageId() == null) {
                companyDTO.setListCoverageId(new ArrayList<>());
            }
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("hasPolicy", hasPolicy);
            model.addAttribute("allCoverages", coverageService.getAllCoverages());
            return "company/form-update-company";
        }
    }

    @GetMapping("/{id}/delete")
    public String deleteCompany(@PathVariable("id") UUID id, Model model) {
        model.addAttribute("activePage", "company");
        try {
            Company deleted = companyService.softDeleteCompany(id);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Berhasil menghapus data Company " + deleted.getName() + ".");
            model.addAttribute("backUrl", "/company/all");
        } catch (IllegalArgumentException e) {
            model.addAttribute("isError", true);
            model.addAttribute("message", e.getMessage());
            model.addAttribute("backUrl", "/company/" + id);
        }
        return "company/response-company";
    }
}