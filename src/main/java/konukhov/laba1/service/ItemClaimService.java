package konukhov.laba1.service;

import konukhov.laba1.model.FoundItem;
import konukhov.laba1.model.ItemClaim;
import konukhov.laba1.repository.FoundItemRepository;
import konukhov.laba1.repository.HandoverRecordRepository;
import konukhov.laba1.repository.ItemClaimRepository;
import konukhov.laba1.repository.LossReportRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ItemClaimService {
    private final ItemClaimRepository repository;
    private final LossReportRepository lossReportRepository;
    private final FoundItemRepository foundItemRepository;
    private final HandoverRecordRepository handoverRecordRepository;

    public ItemClaimService(ItemClaimRepository repository,
                            LossReportRepository lossReportRepository,
                            FoundItemRepository foundItemRepository,
                            HandoverRecordRepository handoverRecordRepository) {
        this.repository = repository;
        this.lossReportRepository = lossReportRepository;
        this.foundItemRepository = foundItemRepository;
        this.handoverRecordRepository = handoverRecordRepository;
    }

    public List<ItemClaim> getAll() { return repository.findAll(); }
    public Optional<ItemClaim> getById(Long id) { return repository.findById(id); }

    public ItemClaim create(ItemClaim claim) {
        if (claim.getLossReportId() == null ||
                !lossReportRepository.existsById(claim.getLossReportId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "loss report not found");
        }
        if (claim.getFoundItemId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "found item not found");
        }
        FoundItem item = foundItemRepository.findById(claim.getFoundItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "found item not found"));
        if ("HANDED_OVER".equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "item already handed over");
        }
        boolean hasActive = repository.findByFoundItemId(claim.getFoundItemId()).stream()
                .anyMatch(c -> "SUBMITTED".equals(c.getStatus()) || "APPROVED".equals(c.getStatus()));
        if (hasActive) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "item already has an active claim");
        }
        claim.setStatus("SUBMITTED");
        return repository.save(claim);
    }

    public Optional<ItemClaim> update(Long id, ItemClaim updated) {
        return repository.findById(id).map(existing -> {
            if (updated.getEvidence() != null) existing.setEvidence(updated.getEvidence());
            if (updated.getStatus() != null) {
                existing.setStatus(updated.getStatus());
                if ("APPROVED".equals(updated.getStatus())) {
                    foundItemRepository.findById(existing.getFoundItemId())
                            .ifPresent(item -> {
                                item.setStatus("CLAIMED");
                                foundItemRepository.save(item);
                            });
                }
            }
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        ItemClaim claim = repository.findById(id).orElse(null);
        if (claim == null) return false;

        handoverRecordRepository.findByClaimId(id)
                .forEach(r -> handoverRecordRepository.deleteById(r.getId()));
        repository.deleteById(id);

        foundItemRepository.findById(claim.getFoundItemId())
                .filter(item -> "CLAIMED".equals(item.getStatus()))
                .ifPresent(item -> {
                    item.setStatus("FOUND");
                    foundItemRepository.save(item);
                });
        return true;
    }
}
