package apap.ti.insurance2206827926.service;

import apap.ti.insurance2206827926.model.Coverage;

import java.util.List;

public interface CoverageService {
    List<Coverage> getAllCoverages();

    Coverage getCoverageById(Long id);

    List<Coverage> getCoveragesByIds(List<Long> ids);
}