package apap.ti.insurance2206827926.controller;

import apap.ti.insurance2206827926.repository.PatientRepository;
import apap.ti.insurance2206827926.repository.PolicyRepository;
import apap.ti.insurance2206827926.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PolicyRepository policyRepository;
    private final CompanyService companyService;
    private final PatientRepository patientRepository;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("activePage", "home");
        model.addAttribute("policyCount", policyRepository.count());
        model.addAttribute("companyCount", companyService.countActiveCompanies());
        model.addAttribute("patientCount", patientRepository.count());
        return "home";
    }
}