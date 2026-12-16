package validi_track_expiration_monitoring.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import validi_track_expiration_monitoring.domain.Item;
import validi_track_expiration_monitoring.domain.RenewalRecord;
import validi_track_expiration_monitoring.domain.ValidityStatus;
import validi_track_expiration_monitoring.repository.ItemRepository;
import validi_track_expiration_monitoring.repository.RenewalRecordRepository;

@Service
public class RenewalRecordService {
    private final RenewalRecordRepository renewalRecordRepository;
    private final ItemRepository itemRepository;

    public RenewalRecordService(
            RenewalRecordRepository renewalRecordRepository,
            ItemRepository itemRepository) {
        this.renewalRecordRepository = renewalRecordRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public String saveRenewalRecord(UUID itemId, RenewalRecord renewalRecord) {
        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (itemOpt.isEmpty()) {
            return "The item with that id does not exist";
        }

        Item item = itemOpt.get();
        if (item.getStatus() != ValidityStatus.RENEWED) {
            return "Renewal records are only for RENEWED items";
        }

        renewalRecord.setItem(item);
        renewalRecord.setRenewedDate(LocalDate.now());
        renewalRecordRepository.save(renewalRecord);
        return "Renewal record saved successfully";
    }

    public List<RenewalRecord> findByHolderCode(String holderCode) {
        return renewalRecordRepository.findByItemHolderHolderCodeOrderByRenewedDateDesc(holderCode);
    }

    public Optional<RenewalRecord> findById(UUID id) {
        return renewalRecordRepository.findById(id);
    }

    public void delete(UUID id) {
        renewalRecordRepository.deleteById(id);
    }
}