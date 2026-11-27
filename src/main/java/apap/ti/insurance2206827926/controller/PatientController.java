package apap.ti.insurance2206827926.controller;

import apap.ti.insurance2206827926.dto.UpgradeClassDTO;
import apap.ti.insurance2206827926.model.Patient;
import apap.ti.insurance2206827926.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/{id}/upgrade-class")
    public String formUpgradeClass(@PathVariable("id") UUID id, Model model) {
        Patient patient = patientService.getPatientById(id);
        UpgradeClassDTO upgradeDTO = UpgradeClassDTO.builder()
                .patientId(patient.getId())
                .pClass(patient.getPClass() > 1 ? patient.getPClass() - 1 : 1)
                .build();

        model.addAttribute("activePage", "policy");
        model.addAttribute("patient", patient);
        model.addAttribute("upgradeDTO", upgradeDTO);
        return "patient/upgrade-class";
    }

    @PostMapping("/upgrade-class")
    public String submitUpgradeClass(@ModelAttribute("upgradeDTO") UpgradeClassDTO upgradeDTO, Model model) {
        model.addAttribute("activePage", "policy");
        try {
            Patient updated = patientService.upgradePatientClass(upgradeDTO.getPatientId(), upgradeDTO.getPClass());
            model.addAttribute("isError", false);
            model.addAttribute("message", "Berhasil meningkatkan Class Patient " + updated.getName() + " menjadi Class "
                    + updated.getPClass() + ".");
            model.addAttribute("backUrl", "/policy/create/" + updated.getNik());
            return "patient/response-patient";
        } catch (IllegalArgumentException e) {
            Patient patient = patientService.getPatientById(upgradeDTO.getPatientId());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("patient", patient);
            return "patient/upgrade-class";
        }
    }
}