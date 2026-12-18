package konukhov.laba1.repository;

import konukhov.laba1.model.FoundItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoundItemRepository extends JpaRepository<FoundItem, Long> {
    List<FoundItem> findByStatus(String status);
    List<FoundItem> findByStatusAndCategory(String status, String category);
}
