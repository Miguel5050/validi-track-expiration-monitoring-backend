package validi_track_expiration_monitoring.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import validi_track_expiration_monitoring.domain.Item;
import validi_track_expiration_monitoring.domain.ValidityStatus;
import validi_track_expiration_monitoring.service.ItemService;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private static final String NOT_FOUND_MESSAGE = "The item with that id does not exist";
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> save(@RequestBody Item item) {
        String message = itemService.saveItem(item);
        if (message.equals("Item date cannot be in the past")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
        }
        if (message.equals("Compliance officer already has an item expiring on that date")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @GetMapping("/all")
    public List<Item> findAll() {
        return itemService.findAll();
    }

    @GetMapping("/by-status")
    public List<Item> findByStatus(@RequestParam ValidityStatus status) {
        return itemService.findByStatus(status);
    }

    @GetMapping("/between")
    public List<Item> findBetween(@RequestParam String start, @RequestParam String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return itemService.findByExpiryDateBetween(startDate, endDate);
    }

    @GetMapping("/stats/by-status")
    public List<Object[]> statsByStatus() {
        return itemService.getStatsByStatus();
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelDay(
            @RequestParam UUID complianceOfficerId,
            @RequestParam String date) {
        LocalDate targetDate = LocalDate.parse(date);
        String message = itemService.cancelDay(complianceOfficerId, targetDate);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<Item> itemOpt = itemService.findById(id);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        return ResponseEntity.ok(itemOpt.get());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable UUID id,
            @RequestParam ValidityStatus status) {
        String message = itemService.updateStatus(id, status);
        if (message.equals(NOT_FOUND_MESSAGE)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        }
        if (message.startsWith("Cannot change status from ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
        }
        return ResponseEntity.ok(message);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Item item) {
        Optional<Item> itemOpt = itemService.findById(id);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        Item existing = itemOpt.get();
        item.setId(id);
        item.setStatus(existing.getStatus());
        return ResponseEntity.ok(itemService.update(item));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        Optional<Item> itemOpt = itemService.findById(id);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        if (itemService.hasRenewalRecords(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("That item has renewal records, delete them first");
        }
        itemService.delete(id);
        return ResponseEntity.ok("Item deleted successfully");
    }
}