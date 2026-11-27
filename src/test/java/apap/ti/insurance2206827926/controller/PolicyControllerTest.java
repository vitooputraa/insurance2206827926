package apap.ti.insurance2206827926.controller;

import apap.ti.insurance2206827926.model.Policy;
import apap.ti.insurance2206827926.service.CompanyService;
import apap.ti.insurance2206827926.service.PatientService;
import apap.ti.insurance2206827926.service.PolicyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyControllerTest {

    @Mock
    private PolicyService policyService;

    @Mock
    private PatientService patientService;

    @Mock
    private CompanyService companyService;

    @InjectMocks
    private PolicyController policyController;

    @Test
    void testViewAllPolicy_WithFilters_PopulatesFilteredPoliciesInModel() {
        Policy filteredPolicy = Policy.builder()
                .id("POLUIAMA0001")
                .status(0)
                .totalCoverage(99_500_000L)
                .build();

        List<Policy> expectedList = List.of(filteredPolicy);
        when(policyService.getFilteredPolicies(0, 50_000_000L, 100_000_000L))
                .thenReturn(expectedList);

        Model model = new ConcurrentModel();
        String viewName = policyController.viewAllPolicy(0, 50_000_000L, 100_000_000L, model);

        assertEquals("policy/viewall-policy", viewName);
        assertEquals(expectedList, model.getAttribute("listPolicy"));
        assertEquals(0, model.getAttribute("selectedStatus"));
        assertEquals(50_000_000L, model.getAttribute("minCoverage"));
        assertEquals(100_000_000L, model.getAttribute("maxCoverage"));
        verify(policyService).getFilteredPolicies(0, 50_000_000L, 100_000_000L);
    }
}