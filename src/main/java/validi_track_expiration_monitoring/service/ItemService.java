package validi_track_expiration_monitoring.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import validi_track_expiration_monitoring.domain.Item;
import validi_track_expiration_monitoring.domain.ValidityStatus;
import validi_track_expiration_monitoring.repository.ItemRepository;
import validi_track_expiration_monitoring.repository.RenewalRecordRepository;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final RenewalRecordRepository renewalRecordRepository;

    public ItemService(ItemRepository itemRepository, RenewalRecordRepository renewalRecordRepository) {
        this.itemRepository = itemRepository;
        this.renewalRecordRepository = renewalRecordRepository;
    }

    public String saveItem(Item item) {
        if (item.getExpiryDate() != null && item.getExpiryDate().isBefore(LocalDate.now())) {
            return "Item date cannot be in the past";
        }

        if (item.getComplianceOfficer() != null && item.getComplianceOfficer().getId() != null
                && item.getExpiryDate() != null) {
            boolean duplicateExists = itemRepository.existsByComplianceOfficerIdAndExpiryDateAndStatusNot(
                    item.getComplianceOfficer().getId(),
                    item.getExpiryDate(),
                    ValidityStatus.EXPIRED);
            if (duplicateExists) {
                return "Compliance officer already has an item expiring on that date";
            }
        }

        item.setStatus(ValidityStatus.VALID);
        itemRepository.save(item);
        return "Item saved successfully";
    }

    public List<Item> findAll() {
        return itemRepository.findAll();
    }

    public Optional<Item> findById(UUID id) {
        return itemRepository.findById(id);
    }

    public List<Item> findByStatus(ValidityStatus status) {
        return itemRepository.findByStatusOrderByExpiryDateAsc(status);
    }

    public List<Item> findByExpiryDateBetween(LocalDate start, LocalDate end) {
        return itemRepository.findByExpiryDateBetweenOrderByExpiryDateAsc(start, end);
    }

    @Transactional
    public String updateStatus(UUID id, ValidityStatus newStatus) {
        Optional<Item> itemOpt = itemRepository.findById(id);
        if (itemOpt.isEmpty()) {
            return "The item with that id does not exist";
        }

        Item item = itemOpt.get();
        ValidityStatus current = item.getStatus();

        boolean allowed = false;
        if (current == ValidityStatus.VALID) {
            if (newStatus == ValidityStatus.EXPIRING_SOON || newStatus == ValidityStatus.EXPIRED) {
                allowed = true;
            }
        } else if (current == ValidityStatus.EXPIRING_SOON) {
            if (newStatus == ValidityStatus.RENEWED || newStatus == ValidityStatus.EXPIRED) {
                allowed = true;
            }
        }

        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }

        item.setStatus(newStatus);
        itemRepository.save(item);
        return "Item status updated successfully";
    }

    public List<Object[]> getStatsByStatus() {
        return itemRepository.countItemsGroupedByStatus();
    }

    @Transactional
    public String cancelDay(UUID complianceOfficerId, LocalDate date) {
        int updatedCount = itemRepository.expireItemsForOfficerOnDate(complianceOfficerId, date);
        return updatedCount + " items cancelled";
    }

    public Item update(Item item) {
        return itemRepository.save(item);
    }

    public boolean hasRenewalRecords(UUID itemId) {
        return renewalRecordRepository.existsByItemId(itemId);
    }

    public void delete(UUID id) {
        itemRepository.deleteById(id);
    }
}