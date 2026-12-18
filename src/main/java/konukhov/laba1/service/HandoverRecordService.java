package konukhov.laba1.service;

import konukhov.laba1.model.FoundItem;
import konukhov.laba1.model.HandoverRecord;
import konukhov.laba1.model.ItemClaim;
import konukhov.laba1.repository.FoundItemRepository;
import konukhov.laba1.repository.HandoverRecordRepository;
import konukhov.laba1.repository.ItemClaimRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class HandoverRecordService {
    private final HandoverRecordRepository repository;
    private final ItemClaimRepository itemClaimRepository;
    private final FoundItemRepository foundItemRepository;

    public HandoverRecordService(HandoverRecordRepository repository,
                                 ItemClaimRepository itemClaimRepository,
                                 FoundItemRepository foundItemRepository) {
        this.repository = repository;
        this.itemClaimRepository = itemClaimRepository;
        this.foundItemRepository = foundItemRepository;
    }

    public List<HandoverRecord> getAll() { return repository.findAll(); }
    public Optional<HandoverRecord> getById(Long id) { return repository.findById(id); }

    public HandoverRecord create(HandoverRecord record) {
        if (record.getClaimId() == null ||
                !itemClaimRepository.existsById(record.getClaimId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "claim not found");
        }
        ItemClaim claim = itemClaimRepository.findById(record.getClaimId()).orElseThrow();
        if (!"APPROVED".equals(claim.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "claim is not approved");
        }
        if (repository.existsByClaimId(record.getClaimId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "handover record already exists");
        }
        record.setDate(Instant.now().toString());
        record.setConfirmed(false);
        HandoverRecord saved = repository.save(record);

        foundItemRepository.findById(claim.getFoundItemId())
                .ifPresent(item -> {
                    item.setStatus("HANDED_OVER");
                    foundItemRepository.save(item);
                });
        return saved;
    }

    public Optional<HandoverRecord> update(Long id, HandoverRecord updated) {
        return repository.findById(id).map(existing -> {
            if (updated.getConfirmed() != null) existing.setConfirmed(updated.getConfirmed());
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }
}
