package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.model.Patient;

import java.util.Optional;
import java.util.UUID;

public interface PatientService {
    Optional<Patient> findPatientByNik(String nik);

    Patient getPatientByNik(String nik);

    Patient getPatientById(UUID id);

    Patient createPatient(Patient patient);

    Patient upgradePatientClass(UUID patientId, Integer targetClass);
}