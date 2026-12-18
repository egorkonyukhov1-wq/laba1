package konukhov.laba1.service;

import konukhov.laba1.model.FoundItem;
import konukhov.laba1.model.HandoverRecord;
import konukhov.laba1.model.ItemClaim;
import konukhov.laba1.model.LossReport;
import konukhov.laba1.repository.FoundItemRepository;
import konukhov.laba1.repository.HandoverRecordRepository;
import konukhov.laba1.repository.ItemClaimRepository;
import konukhov.laba1.repository.LossReportRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BureauService {

    private final FoundItemRepository foundItemRepository;
    private final ItemClaimRepository itemClaimRepository;
    private final HandoverRecordRepository handoverRecordRepository;
    private final LossReportRepository lossReportRepository;

    public BureauService(FoundItemRepository foundItemRepository,
                         ItemClaimRepository itemClaimRepository,
                         HandoverRecordRepository handoverRecordRepository,
                         LossReportRepository lossReportRepository) {
        this.foundItemRepository = foundItemRepository;
        this.itemClaimRepository = itemClaimRepository;
        this.handoverRecordRepository = handoverRecordRepository;
        this.lossReportRepository = lossReportRepository;
    }

    // Операция 1. Подать заявку на найденную вещь.
    // Затрагивает 2 сущности: FoundItem + ItemClaim (+ LossReport для проверки).
    // Правила: вещь должна лежать в хранилище (FOUND), отчёт об утере должен быть
    // открыт (OPEN), категории вещи и отчёта должны совпадать.
    @Transactional
    public ItemClaim registerClaim(Long foundItemId, Long lossReportId, String evidence) {
        FoundItem item = foundItemRepository.findById(foundItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "item not found"));
        LossReport report = lossReportRepository.findById(lossReportId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "loss report not found"));

        if (!"FOUND".equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "item is not available: status = " + item.getStatus());
        }
        if (!"OPEN".equals(report.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "loss report is closed");
        }
        if (!item.getCategory().equals(report.getCategory())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "item category does not match loss report category");
        }

        ItemClaim claim = new ItemClaim();
        claim.setFoundItemId(foundItemId);
        claim.setLossReportId(lossReportId);
        claim.setEvidence(evidence);
        claim.setStatus("SUBMITTED");
        return itemClaimRepository.save(claim);
    }

    // Операция 2. Одобрить заявку и сразу выдать вещь.
    // Затрагивает 3 сущности за одну транзакцию: ItemClaim + FoundItem + HandoverRecord.
    // Правила: заявка должна быть в статусе SUBMITTED, вещь — в хранилище (FOUND).
    // Если что-то упадёт на середине — транзакция откатится целиком.
    @Transactional
    public HandoverRecord approveAndHandOver(Long claimId, String receiverName) {
        ItemClaim claim = itemClaimRepository.findById(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "claim not found"));
        if (!"SUBMITTED".equals(claim.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "claim already processed: status = " + claim.getStatus());
        }
        FoundItem item = foundItemRepository.findById(claim.getFoundItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "item not found"));
        if (!"FOUND".equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "item is not available: status = " + item.getStatus());
        }

        claim.setStatus("APPROVED");
        itemClaimRepository.save(claim);

        item.setStatus("HANDED_OVER");
        foundItemRepository.save(item);

        HandoverRecord record = new HandoverRecord();
        record.setClaimId(claimId);
        record.setDate(Instant.now().toString());
        record.setConfirmed(false);
        return handoverRecordRepository.save(record);
    }

    // Операция 3. Отклонить заявку.
    // Правило: отклонить можно только заявку, которая ещё не обработана (SUBMITTED).
    @Transactional
    public ItemClaim rejectClaim(Long claimId) {
        ItemClaim claim = itemClaimRepository.findById(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "claim not found"));
        if (!"SUBMITTED".equals(claim.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "claim already processed: status = " + claim.getStatus());
        }
        claim.setStatus("REJECTED");
        return itemClaimRepository.save(claim);
    }

    // Операция 4. Сопоставить вещи в хранилище с открытыми отчётами об утере
    // по совпадению категории. Затрагивает 2 сущности: FoundItem + LossReport.
    // Результат зависит от текущего состояния данных: учитываются только
    // вещи в статусе FOUND и отчёты в статусе OPEN.
    @Transactional(readOnly = true)
    public Map<Long, List<Long>> matchReportsToItems() {
        Map<Long, List<Long>> matches = new HashMap<>();
        for (FoundItem item : foundItemRepository.findByStatus("FOUND")) {
            List<Long> reportIds = lossReportRepository
                    .findByCategoryAndStatus(item.getCategory(), "OPEN")
                    .stream()
                    .map(LossReport::getId)
                    .toList();
            if (!reportIds.isEmpty()) {
                matches.put(item.getId(), reportIds);
            }
        }
        return matches;
    }

    // Операция 5. Закрыть отчёт об утере после выдачи вещи по заявке.
    // Затрагивает 3 сущности: ItemClaim + HandoverRecord + LossReport.
    // Правила: заявка должна быть одобрена, по ней должен существовать акт выдачи,
    // отчёт ещё не должен быть закрыт.
    @Transactional
    public LossReport closeReportAfterHandOver(Long claimId) {
        ItemClaim claim = itemClaimRepository.findById(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "claim not found"));
        if (!"APPROVED".equals(claim.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "claim is not approved");
        }
        if (!handoverRecordRepository.existsByClaimId(claimId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "item has not been handed over yet");
        }
        LossReport report = lossReportRepository.findById(claim.getLossReportId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "loss report not found"));
        if ("CLOSED".equals(report.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "loss report already closed");
        }
        report.setStatus("CLOSED");
        return lossReportRepository.save(report);
    }
}
