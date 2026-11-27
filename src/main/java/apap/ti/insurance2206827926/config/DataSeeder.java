package apap.ti.insurance2206827926.config;

import apap.ti.insurance2206827926.model.Company;
import apap.ti.insurance2206827926.model.Coverage;
import apap.ti.insurance2206827926.model.Patient;
import apap.ti.insurance2206827926.model.Policy;
import apap.ti.insurance2206827926.repository.CompanyRepository;
import apap.ti.insurance2206827926.repository.CoverageRepository;
import apap.ti.insurance2206827926.repository.PatientRepository;
import apap.ti.insurance2206827926.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CoverageRepository coverageRepository;
    private final CompanyRepository companyRepository;
    private final PatientRepository patientRepository;
    private final PolicyRepository policyRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (coverageRepository.count() > 0) {
            return;
        }

        String admin = "Kurnia";

        // 1. Seed Fixed Coverages (Total 10 jenis treatment = Rp99.500.000,00)
        Coverage radiology = coverageRepository.save(Coverage.builder()
                .name("Radiology").coverageAmount(15_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage bloodTest = coverageRepository.save(Coverage.builder()
                .name("Blood Test").coverageAmount(10_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage hospitalization = coverageRepository.save(Coverage.builder()
                .name("Hospitalization").coverageAmount(30_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage prescription = coverageRepository.save(Coverage.builder()
                .name("Prescription Medication").coverageAmount(5_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage emergency = coverageRepository.save(Coverage.builder()
                .name("Emergency Service").coverageAmount(10_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage dental = coverageRepository.save(Coverage.builder()
                .name("Dental Care").coverageAmount(3_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage eyeCare = coverageRepository.save(Coverage.builder()
                .name("Eye Care").coverageAmount(2_500_000L).createdBy(admin).updatedBy(admin).build());
        Coverage mentalHealth = coverageRepository.save(Coverage.builder()
                .name("Mental Health").coverageAmount(7_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage maternity = coverageRepository.save(Coverage.builder()
                .name("Maternity Care").coverageAmount(12_000_000L).createdBy(admin).updatedBy(admin).build());
        Coverage physiotherapy = coverageRepository.save(Coverage.builder()
                .name("Physiotherapy").coverageAmount(5_000_000L).createdBy(admin).updatedBy(admin).build());

        // 2. Seed Companies
        Company amanTrust = companyRepository.save(Company.builder()
                .name("AmanTrust Assurance")
                .contact("+622198765432")
                .email("assurance@aman.trust.com")
                .address("Jl. Sukamaju, Biruan, Jakarta Selatan")
                .listCoverage(List.of(radiology, bloodTest, hospitalization, prescription, emergency,
                        dental, eyeCare, mentalHealth, maternity, physiotherapy))
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        Company protektiva = companyRepository.save(Company.builder()
                .name("Protektiva Insurance")
                .contact("+622155443322")
                .email("cs@protektiva.co.id")
                .address("Jl. Sudirman Kav. 21, Jakarta Pusat")
                .listCoverage(List.of(hospitalization, prescription, emergency))
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        Company optimaShield = companyRepository.save(Company.builder()
                .name("OptimaShield Assurance")
                .contact("+622177889900")
                .email("info@optimashield.id")
                .address("Jl. Gatot Subroto No. 88, Jakarta Selatan")
                .listCoverage(List.of(bloodTest))
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        Company abCompany = companyRepository.save(Company.builder()
                .name("ABCompany")
                .contact("+622133445566")
                .email("contact@abcompany.id")
                .address("Jl. Margonda Raya No. 100, Depok")
                .listCoverage(List.of(radiology))
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        // 3. Seed Sample Patients
        Patient upin = patientRepository.save(Patient.builder()
                .nik("32759384729481272")
                .name("Upin Ibin")
                .gender(0)
                .birthDate(LocalDate.of(2021, 1, 15))
                .email("upin.ibin@apapmedika.id")
                .pClass(1)
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        Patient amok = patientRepository.save(Patient.builder()
                .nik("32759384729481273")
                .name("Amok Dalang")
                .gender(0)
                .birthDate(LocalDate.of(1985, 6, 10))
                .email("amok.dalang@apapmedika.id")
                .pClass(2)
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        Patient nurhasanah = patientRepository.save(Patient.builder()
                .nik("32759384729481274")
                .name("Nurhasanah")
                .gender(1)
                .birthDate(LocalDate.of(1998, 9, 22))
                .email("nurhasanah@apapmedika.id")
                .pClass(3)
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        Faker faker = new Faker(new Locale("id", "ID"));
        for (int i = 0; i < 3; i++) {
            patientRepository.save(Patient.builder()
                    .nik("3275938472948128" + i)
                    .name(faker.name().fullName())
                    .gender(i % 2)
                    .birthDate(LocalDate.of(1990 + i, 3 + i, 10 + i))
                    .email("patient" + i + "@apapmedika.id")
                    .pClass((i % 3) + 1)
                    .createdBy(admin)
                    .updatedBy(admin)
                    .build());
        }

        // 4. Seed Sample Policies
        policyRepository.save(Policy.builder()
                .id("POLUIAMA0001")
                .patient(upin)
                .company(amanTrust)
                .status(0)
                .expiryDate(LocalDate.of(2045, 12, 12))
                .totalCoverage(amanTrust.getTotalCoverage())
                .totalCovered(0L)
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        policyRepository.save(Policy.builder()
                .id("POLADOPT0002")
                .patient(amok)
                .company(optimaShield)
                .status(0)
                .expiryDate(LocalDate.of(2028, 5, 20))
                .totalCoverage(optimaShield.getTotalCoverage())
                .totalCovered(0L)
                .createdBy(admin)
                .updatedBy(admin)
                .build());

        policyRepository.save(Policy.builder()
                .id("POLNUABC0003")
                .patient(nurhasanah)
                .company(abCompany)
                .status(0)
                .expiryDate(LocalDate.of(2027, 8, 15))
                .totalCoverage(abCompany.getTotalCoverage())
                .totalCovered(0L)
                .createdBy(admin)
                .updatedBy(admin)
                .build());
    }
}