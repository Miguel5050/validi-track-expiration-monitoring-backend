package validi_track_expiration_monitoring.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import validi_track_expiration_monitoring.domain.RenewalRecord;
import validi_track_expiration_monitoring.service.RenewalRecordService;

@RestController
@RequestMapping("/api/renewal-records")
public class RenewalRecordController {
    private static final String NOT_FOUND_MESSAGE = "The renewal record with that id does not exist";
    private final RenewalRecordService renewalRecordService;

    public RenewalRecordController(RenewalRecordService renewalRecordService) {
        this.renewalRecordService = renewalRecordService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> save(
            @RequestParam UUID itemId,
            @RequestBody RenewalRecord renewalRecord) {
        String message = renewalRecordService.saveRenewalRecord(itemId, renewalRecord);
        if (message.equals("The item with that id does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        }
        if (message.equals("Renewal records are only for RENEWED items")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @GetMapping("/holder/{holderCode}")
    public List<RenewalRecord> findByHolderCode(@PathVariable String holderCode) {
        return renewalRecordService.findByHolderCode(holderCode);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        Optional<RenewalRecord> recordOpt = renewalRecordService.findById(id);
        if (recordOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        renewalRecordService.delete(id);
        return ResponseEntity.ok("Renewal record deleted successfully");
    }
}