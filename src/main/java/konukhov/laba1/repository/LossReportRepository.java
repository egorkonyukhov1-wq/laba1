package konukhov.laba1.repository;

import konukhov.laba1.model.LossReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LossReportRepository extends JpaRepository<LossReport, Long> {
    boolean existsByUserId(Long userId);
    List<LossReport> findByCategoryAndStatus(String category, String status);
}
