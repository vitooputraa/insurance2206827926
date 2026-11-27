package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.dto.CreatePolicyRegisteredDTO;
import apap.ti.insurance2206827926.dto.CreatePolicyWithPatientDTO;
import apap.ti.insurance2206827926.dto.PolicyStatResponseDTO;
import apap.ti.insurance2206827926.dto.UpdatePolicyDTO;
import apap.ti.insurance2206827926.model.Policy;

import java.util.List;

public interface PolicyService {
    List<Policy> getAllPolicies();

    List<Policy> getFilteredPolicies(Integer status, Long minCoverage, Long maxCoverage);

    Policy getPolicyById(String id);

    Policy createPolicyForRegisteredPatient(String nik, CreatePolicyRegisteredDTO dto);

    Policy createPolicyWithNewPatient(CreatePolicyWithPatientDTO dto);

    Policy updatePolicy(UpdatePolicyDTO dto);

    Policy cancelPolicy(String id);

    PolicyStatResponseDTO getPolicyStatistics(String period, int year);
}