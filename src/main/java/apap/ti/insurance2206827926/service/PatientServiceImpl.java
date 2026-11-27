package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.model.Patient;
import apap.ti.insurance2206827926.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    public Optional<Patient> findPatientByNik(String nik) {
        if (nik == null || nik.isBlank()) {
            return Optional.empty();
        }
        return patientRepository.findByNik(nik.trim());
    }

    @Override
    public Patient getPatientByNik(String nik) {
        return findPatientByNik(nik)
                .orElseThrow(() -> new IllegalArgumentException("Patient dengan NIK " + nik + " tidak ditemukan."));
    }

    @Override
    public Patient getPatientById(UUID id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient dengan ID " + id + " tidak ditemukan."));
    }

    @Override
    @Transactional
    public Patient createPatient(Patient patient) {
        if (patientRepository.existsByNik(patient.getNik())) {
            throw new IllegalArgumentException("NIK " + patient.getNik() + " sudah terdaftar.");
        }
        return patientRepository.save(patient);
    }

    @Override
    @Transactional
    public Patient upgradePatientClass(UUID patientId, Integer targetClass) {
        Patient patient = getPatientById(patientId);

        if (patient.getPClass() == 1) {
            throw new IllegalArgumentException("Pasien sudah berada di Class tertinggi (Class 1).");
        }
        if (targetClass == null || targetClass < 1 || targetClass > 3) {
            throw new IllegalArgumentException("Pilihan Class tidak valid.");
        }
        if (targetClass >= patient.getPClass()) {
            throw new IllegalArgumentException(
                    "Class tujuan harus lebih tinggi daripada Class saat ini (tidak boleh sama atau downgrade).");
        }

        patient.setPClass(targetClass);
        patient.setUpdatedBy("Kurnia");
        return patientRepository.save(patient);
    }
}