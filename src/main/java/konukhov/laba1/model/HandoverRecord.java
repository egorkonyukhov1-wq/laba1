package konukhov.laba1.model;

import jakarta.persistence.*;

@Entity
@Table(name = "handover_records")
public class HandoverRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long claimId;

    // date — зарезервированное слово в PostgreSQL, поэтому столбец называем handover_date
    @Column(name = "handover_date")
    private String date;
    private Boolean confirmed;

    public HandoverRecord() {}
    public HandoverRecord(Long id, Long claimId, String date, Boolean confirmed) {
        this.id = id; this.claimId = claimId; this.date = date; this.confirmed = confirmed;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Boolean getConfirmed() { return confirmed; }
    public void setConfirmed(Boolean confirmed) { this.confirmed = confirmed; }
}
