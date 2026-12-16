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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import validi_track_expiration_monitoring.domain.ComplianceOfficer;
import validi_track_expiration_monitoring.domain.Holder;
import validi_track_expiration_monitoring.service.ComplianceOfficerService;
import validi_track_expiration_monitoring.service.HolderService;

@RestController
@RequestMapping("/api/holders")
public class HolderController {
    private static final String NOT_FOUND_MESSAGE = "The holder with that id does not exist";
    private final HolderService holderService;
    private final ComplianceOfficerService complianceOfficerService;

    public HolderController(
            HolderService holderService,
            ComplianceOfficerService complianceOfficerService) {
        this.holderService = holderService;
        this.complianceOfficerService = complianceOfficerService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> save(@RequestBody Holder holder) {
        holderService.save(holder);
        return ResponseEntity.status(HttpStatus.CREATED).body("Holder saved successfully");
    }

    @GetMapping("/all")
    public List<Holder> findAll() {
        return holderService.findAll();
    }

    @GetMapping("/by-organisation")
    public List<Holder> findByOrganisation(@RequestParam String organisation) {
        return holderService.findByOrganisation(organisation);
    }

    @GetMapping("/of-compliance-officer/{complianceOfficerId}")
    public ResponseEntity<?> findByComplianceOfficerId(@PathVariable UUID complianceOfficerId) {
        Optional<ComplianceOfficer> officerOpt = complianceOfficerService.findById(complianceOfficerId);
        if (officerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("The compliance officer with that id does not exist");
        }
        return ResponseEntity.ok(complianceOfficerService.findHoldersByComplianceOfficerId(complianceOfficerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<Holder> holderOpt = holderService.findById(id);
        if (holderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        return ResponseEntity.ok(holderOpt.get());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Holder holder) {
        Optional<Holder> holderOpt = holderService.findById(id);
        if (holderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        holder.setId(id);
        return ResponseEntity.ok(holderService.update(holder));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        Optional<Holder> holderOpt = holderService.findById(id);
        if (holderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        holderService.delete(id);
        return ResponseEntity.ok("Holder deleted successfully");
    }
}