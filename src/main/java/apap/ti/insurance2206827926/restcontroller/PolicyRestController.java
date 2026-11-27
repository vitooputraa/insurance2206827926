package apap.ti.insurance2206827926.restcontroller;

import apap.ti.insurance2206827926.dto.PolicyStatResponseDTO;
import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.service.CompanyService;
import apap.ti.insurance2206827926.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PolicyRestController {

    private final PolicyService policyService;
    private final CompanyService companyService;

    @GetMapping("/policy/stat")
    public ResponseEntity<PolicyStatResponseDTO> getPolicyStat(
            @RequestParam(value = "period", defaultValue = "Monthly") String period,
            @RequestParam(value = "year", required = false) Integer year) {
        int targetYear = (year != null) ? year : LocalDate.now().getYear();
        return ResponseEntity.ok(policyService.getPolicyStatistics(period, targetYear));
    }

    @GetMapping("/company/{id}/coverages")
    public ResponseEntity<Map<String, Object>> getCompanyCoverages(
            @PathVariable("id") UUID id) {

        Company company = companyService.getActiveCompanyById(id);

        List<Map<String, Object>> coverages = company.getListCoverage()
                .stream()
                .map(cov -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", cov.getId());
                    item.put("name", cov.getName());
                    item.put("coverageAmount", cov.getCoverageAmount());
                    return item;
                })
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("companyId", company.getId());
        response.put("companyName", company.getName());
        response.put("totalCoverage", company.getTotalCoverage());
        response.put("coverages", coverages);

        return ResponseEntity.ok(response);
    }
}