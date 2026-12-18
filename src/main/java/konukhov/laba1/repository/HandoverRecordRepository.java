package konukhov.laba1.repository;

import konukhov.laba1.model.HandoverRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HandoverRecordRepository extends JpaRepository<HandoverRecord, Long> {
    boolean existsByClaimId(Long claimId);
    List<HandoverRecord> findByClaimId(Long claimId);
}
