package validi_track_expiration_monitoring.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "renewal_record")
public class RenewalRecord {
    @Id
    @GeneratedValue
    private UUID id;

    private String renewedBy;
    private String remarks;
    private int validityMonths;
    private LocalDate renewedDate;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    public RenewalRecord() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getRenewedBy() {
        return renewedBy;
    }

    public void setRenewedBy(String renewedBy) {
        this.renewedBy = renewedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public int getValidityMonths() {
        return validityMonths;
    }

    public void setValidityMonths(int validityMonths) {
        this.validityMonths = validityMonths;
    }

    public LocalDate getRenewedDate() {
        return renewedDate;
    }

    public void setRenewedDate(LocalDate renewedDate) {
        this.renewedDate = renewedDate;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }
}