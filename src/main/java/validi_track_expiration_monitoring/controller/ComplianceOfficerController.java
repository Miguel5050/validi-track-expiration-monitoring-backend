package validi_track_expiration_monitoring.controller;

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
import validi_track_expiration_monitoring.domain.ComplianceOfficer;
import validi_track_expiration_monitoring.service.ComplianceOfficerService;

@RestController
@RequestMapping("/api/compliance-officers")
public class ComplianceOfficerController {
    private static final String NOT_FOUND_MESSAGE = "The compliance officer with that id does not exist";
    private final ComplianceOfficerService complianceOfficerService;

    public ComplianceOfficerController(ComplianceOfficerService complianceOfficerService) {
        this.complianceOfficerService = complianceOfficerService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> save(@RequestBody ComplianceOfficer complianceOfficer) {
        complianceOfficerService.save(complianceOfficer);
        return ResponseEntity.status(HttpStatus.CREATED).body("Compliance officer saved successfully");
    }

    @GetMapping("/all")
    public List<ComplianceOfficer> findAll() {
        return complianceOfficerService.findAll();
    }

    @GetMapping("/by-document-type")
    public List<ComplianceOfficer> findByDocumentType(@RequestParam String name) {
        return complianceOfficerService.findByDocumentTypeName(name);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<ComplianceOfficer> officerOpt = complianceOfficerService.findById(id);
        if (officerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        return ResponseEntity.ok(officerOpt.get());
    }

    @PutMapping("/{complianceOfficerId}/document-types/{documentTypeId}")
    public ResponseEntity<String> addDocumentType(
            @PathVariable UUID complianceOfficerId,
            @PathVariable UUID documentTypeId) {
        String message = complianceOfficerService.addDocumentType(complianceOfficerId, documentTypeId);
        if (message.equals("The compliance officer with that id does not exist")
                || message.equals("That document type does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        }
        if (message.equals("The compliance officer already has that document type")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
        return ResponseEntity.ok(message);
    }

    @PatchMapping("/{complianceOfficerId}/branch")
    public ResponseEntity<String> changeBranch(
            @PathVariable UUID complianceOfficerId,
            @RequestParam int branchNumber) {
        String message = complianceOfficerService.changeBranch(complianceOfficerId, branchNumber);
        if (message.equals("The compliance officer with that id does not exist")
                || message.equals("The branch with that branchNumber does not exist")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        }
        if (message.equals("That branch is taken by another compliance officer")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }
        return ResponseEntity.ok(message);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody ComplianceOfficer complianceOfficer) {
        Optional<ComplianceOfficer> officerOpt = complianceOfficerService.findById(id);
        if (officerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        complianceOfficer.setId(id);
        return ResponseEntity.ok(complianceOfficerService.update(complianceOfficer));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        Optional<ComplianceOfficer> officerOpt = complianceOfficerService.findById(id);
        if (officerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(NOT_FOUND_MESSAGE);
        }
        complianceOfficerService.delete(id);
        return ResponseEntity.ok("Compliance officer deleted successfully");
    }
}