package konukhov.laba1.controller;

import konukhov.laba1.model.HandoverRecord;
import konukhov.laba1.model.ItemClaim;
import konukhov.laba1.model.LossReport;
import konukhov.laba1.service.BureauService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/business")
public class BureauController {

    private final BureauService service;

    public BureauController(BureauService service) {
        this.service = service;
    }

    // Подать заявку: POST /api/business/claims?foundItemId=2&lossReportId=2
    // Тело запроса (необязательно): {"evidence": "описание доказательств"}
    @PostMapping("/claims")
    public ResponseEntity<ItemClaim> registerClaim(@RequestParam Long foundItemId,
                                                   @RequestParam Long lossReportId,
                                                   @RequestBody(required = false) Map<String, String> body) {
        ItemClaim claim = service.registerClaim(foundItemId, lossReportId,
                body != null ? body.get("evidence") : null);
        return ResponseEntity.status(HttpStatus.CREATED).body(claim);
    }

    // Одобрить заявку и выдать вещь: POST /api/business/claims/2/approve-and-handover?receiverName=Петров
    @PostMapping("/claims/{id}/approve-and-handover")
    public ResponseEntity<HandoverRecord> approveAndHandOver(@PathVariable Long id,
                                                             @RequestParam String receiverName) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.approveAndHandOver(id, receiverName));
    }

    // Отклонить заявку: POST /api/business/claims/2/reject
    @PostMapping("/claims/{id}/reject")
    public ResponseEntity<ItemClaim> rejectClaim(@PathVariable Long id) {
        return ResponseEntity.ok(service.rejectClaim(id));
    }

    // Сопоставить вещи и отчёты об утере: GET /api/business/matches
    @GetMapping("/matches")
    public ResponseEntity<Map<Long, List<Long>>> matches() {
        return ResponseEntity.ok(service.matchReportsToItems());
    }

    // Закрыть отчёт об утере после выдачи: POST /api/business/claims/2/close-report
    @PostMapping("/claims/{id}/close-report")
    public ResponseEntity<LossReport> closeReport(@PathVariable Long id) {
        return ResponseEntity.ok(service.closeReportAfterHandOver(id));
    }
}
