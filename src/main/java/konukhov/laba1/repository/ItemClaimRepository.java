package konukhov.laba1.repository;

import konukhov.laba1.model.ItemClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemClaimRepository extends JpaRepository<ItemClaim, Long> {
    boolean existsByLossReportId(Long lossReportId);
    boolean existsByFoundItemId(Long foundItemId);
    List<ItemClaim> findByFoundItemId(Long foundItemId);
    List<ItemClaim> findByStatus(String status);
}
