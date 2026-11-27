package apap.ti.insurance2206827926.repository;

import apap.ti.insurance2206827926.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, String> {
    List<Policy> findAllByOrderByIdAsc();
}