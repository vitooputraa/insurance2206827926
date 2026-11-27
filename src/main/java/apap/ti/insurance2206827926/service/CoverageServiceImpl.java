package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.model.Coverage;
import apap.ti.insurance2206827926.repository.CoverageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CoverageServiceImpl implements CoverageService {

    private final CoverageRepository coverageRepository;

    @Override
    public List<Coverage> getAllCoverages() {
        return coverageRepository.findAll();
    }

    @Override
    public Coverage getCoverageById(Long id) {
        return coverageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Coverage dengan ID " + id + " tidak ditemukan."));
    }

    @Override
    public List<Coverage> getCoveragesByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> uniqueIds = ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<Coverage> coverages = new ArrayList<>();
        for (Long id : uniqueIds) {
            coverages.add(getCoverageById(id));
        }
        return coverages;
    }
}