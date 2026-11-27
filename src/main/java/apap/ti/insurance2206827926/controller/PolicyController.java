package apap.ti.insurance2206827926.controller;

import apap.ti.insurance2206827926.dto.CreatePolicyRegisteredDTO;
import apap.ti.insurance2206827926.dto.CreatePolicyWithPatientDTO;
import apap.ti.insurance2206827926.dto.UpdatePolicyDTO;
import apap.ti.insurance2206827926.exception.PolicyLimitExceededException;
import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.model.Patient;
import apap.ti.insurance2206827926.model.Policy;
import apap.ti.insurance2206827926.service.CompanyService;
import apap.ti.insurance2206827926.service.PatientService;
import apap.ti.insurance2206827926.service.PolicyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/policy")
public class PolicyController {

    private final PolicyService policyService;
    private final PatientService patientService;
    private final CompanyService companyService;

    @Autowired
    public PolicyController(
            PolicyService policyService,
            PatientService patientService,
            CompanyService companyService) {
        this.policyService = policyService;
        this.patientService = patientService;
        this.companyService = companyService;
    }

    @GetMapping("/all")
    public String viewAllPolicy(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "minCoverage", required = false) Long minCoverage,
            @RequestParam(value = "maxCoverage", required = false) Long maxCoverage,
            Model model) {
        List<Policy> listPolicy = policyService.getFilteredPolicies(status, minCoverage, maxCoverage);

        model.addAttribute("activePage", "policy");
        model.addAttribute("listPolicy", listPolicy);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("minCoverage", minCoverage);
        model.addAttribute("maxCoverage", maxCoverage);
        return "policy/viewall-policy";
    }

    @GetMapping("/{id}")
    public String detailPolicy(@PathVariable("id") String id, Model model) {
        Policy policy = policyService.getPolicyById(id);
        model.addAttribute("activePage", "policy");
        model.addAttribute("policy", policy);
        return "policy/detail-policy";
    }

    @GetMapping("/create/search-patient")
    public String searchPatientForm(Model model) {
        model.addAttribute("activePage", "policy");
        return "policy/search-patient";
    }

    @PostMapping("/create/search-patient")
    public String searchPatientSubmit(@RequestParam("nik") String nik, Model model) {
        if (nik == null || nik.isBlank()) {
            model.addAttribute("activePage", "policy");
            model.addAttribute("errorMessage", "NIK wajib diisi.");
            return "policy/search-patient";
        }

        String trimmedNik = nik.trim();
        Optional<Patient> patientOpt = patientService.findPatientByNik(trimmedNik);
        if (patientOpt.isPresent()) {
            return "redirect:/policy/create/" + trimmedNik;
        }
        return "redirect:/policy/create-with-patient?nik=" + trimmedNik;
    }

    @GetMapping("/create/{nik}")
    public String formCreatePolicyRegistered(@PathVariable("nik") String nik, Model model) {
        Patient patient = patientService.getPatientByNik(nik);
        List<Company> listCompany = companyService.getAllActiveCompanies();

        model.addAttribute("activePage", "policy");
        model.addAttribute("patient", patient);
        model.addAttribute("listCompany", listCompany);
        model.addAttribute("policyDTO", new CreatePolicyRegisteredDTO());
        return "policy/form-create-policy-registered";
    }

    @PostMapping("/create/{nik}")
    public String submitCreatePolicyRegistered(
            @PathVariable("nik") String nik,
            @ModelAttribute("policyDTO") CreatePolicyRegisteredDTO policyDTO,
            Model model) {
        model.addAttribute("activePage", "policy");
        try {
            Policy created = policyService.createPolicyForRegisteredPatient(nik, policyDTO);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Berhasil membuat Policy baru dengan ID " + created.getId() + ".");
            model.addAttribute("backUrl", "/policy/all");
            return "policy/response-policy";
        } catch (PolicyLimitExceededException e) {
            model.addAttribute("patientExists", true);
            model.addAttribute("patientId", e.getPatientId());
            model.addAttribute("patientNik", e.getPatientNik());
            model.addAttribute("availableLimit", e.getAvailableLimit());
            model.addAttribute("companyTotalCoverage", e.getCompanyTotalCoverage());
            model.addAttribute("retryUrl", "/policy/create/" + nik);
            return "policy/limit-exceeded";
        } catch (IllegalArgumentException e) {
            Patient patient = patientService.getPatientByNik(nik);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("patient", patient);
            model.addAttribute("listCompany", companyService.getAllActiveCompanies());
            return "policy/form-create-policy-registered";
        }
    }

    @GetMapping("/create-with-patient")
    public String formCreatePolicyWithPatient(
            @RequestParam(value = "nik", required = false) String nik,
            Model model) {
        CreatePolicyWithPatientDTO dto = new CreatePolicyWithPatientDTO();
        if (nik != null && !nik.isBlank()) {
            dto.setNik(nik.trim());
        }

        model.addAttribute("activePage", "policy");
        model.addAttribute("policyDTO", dto);
        model.addAttribute("listCompany", companyService.getAllActiveCompanies());
        return "policy/form-create-policy-new-patient";
    }

    @PostMapping("/create-with-patient")
    public String submitCreatePolicyWithPatient(
            @ModelAttribute("policyDTO") CreatePolicyWithPatientDTO policyDTO,
            Model model) {
        model.addAttribute("activePage", "policy");
        try {
            Policy created = policyService.createPolicyWithNewPatient(policyDTO);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Berhasil mendaftarkan Patient dan membuat Policy " + created.getId() + ".");
            model.addAttribute("backUrl", "/policy/all");
            return "policy/response-policy";
        } catch (PolicyLimitExceededException e) {
            model.addAttribute("patientExists", false);
            model.addAttribute("patientNik", e.getPatientNik());
            model.addAttribute("availableLimit", e.getAvailableLimit());
            model.addAttribute("companyTotalCoverage", e.getCompanyTotalCoverage());
            model.addAttribute("retryUrl", "/policy/create-with-patient?nik=" + e.getPatientNik());
            return "policy/limit-exceeded";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("listCompany", companyService.getAllActiveCompanies());
            return "policy/form-create-policy-new-patient";
        }
    }

    @GetMapping("/{id}/update")
    public String formUpdatePolicy(@PathVariable("id") String id, Model model) {
        Policy policy = policyService.getPolicyById(id);
        UpdatePolicyDTO policyDTO = UpdatePolicyDTO.builder()
                .id(policy.getId())
                .expiryDate(policy.getExpiryDate())
                .build();

        model.addAttribute("activePage", "policy");
        model.addAttribute("policy", policy);
        model.addAttribute("policyDTO", policyDTO);
        return "policy/form-update-policy";
    }

    @PostMapping("/update")
    public String submitUpdatePolicy(@ModelAttribute("policyDTO") UpdatePolicyDTO policyDTO, Model model) {
        model.addAttribute("activePage", "policy");
        try {
            Policy updated = policyService.updatePolicy(policyDTO);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Expiry Date Policy " + updated.getId() + " berhasil diperbarui.");
            model.addAttribute("backUrl", "/policy/" + updated.getId());
            return "policy/response-policy";
        } catch (IllegalArgumentException e) {
            Policy policy = policyService.getPolicyById(policyDTO.getId());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("policy", policy);
            return "policy/form-update-policy";
        }
    }

    @GetMapping("/{id}/cancel")
    public String cancelPolicy(@PathVariable("id") String id, Model model) {
        model.addAttribute("activePage", "policy");
        try {
            Policy cancelled = policyService.cancelPolicy(id);
            model.addAttribute("isError", false);
            model.addAttribute("message", "Policy " + cancelled.getId() + " berhasil dibatalkan (Cancelled).");
            model.addAttribute("backUrl", "/policy/" + cancelled.getId());
        } catch (IllegalArgumentException e) {
            model.addAttribute("isError", true);
            model.addAttribute("message", e.getMessage());
            model.addAttribute("backUrl", "/policy/" + id);
        }
        return "policy/response-policy";
    }

    @GetMapping("/stat")
    public String policyStatisticsPage(Model model) {
        int currentYear = LocalDate.now().getYear();
        model.addAttribute("activePage", "policy");
        model.addAttribute("currentYear", currentYear);
        return "policy/stat-policy";
    }
}