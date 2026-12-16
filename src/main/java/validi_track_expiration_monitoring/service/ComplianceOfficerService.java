package validi_track_expiration_monitoring.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import validi_track_expiration_monitoring.domain.Branch;
import validi_track_expiration_monitoring.domain.ComplianceOfficer;
import validi_track_expiration_monitoring.domain.DocumentType;
import validi_track_expiration_monitoring.domain.Holder;
import validi_track_expiration_monitoring.repository.BranchRepository;
import validi_track_expiration_monitoring.repository.ComplianceOfficerRepository;
import validi_track_expiration_monitoring.repository.DocumentTypeRepository;
import validi_track_expiration_monitoring.repository.ItemRepository;

@Service
public class ComplianceOfficerService {
    private final ComplianceOfficerRepository complianceOfficerRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final BranchRepository branchRepository;
    private final ItemRepository itemRepository;

    public ComplianceOfficerService(
            ComplianceOfficerRepository complianceOfficerRepository,
            DocumentTypeRepository documentTypeRepository,
            BranchRepository branchRepository,
            ItemRepository itemRepository) {
        this.complianceOfficerRepository = complianceOfficerRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.branchRepository = branchRepository;
        this.itemRepository = itemRepository;
    }

    public ComplianceOfficer save(ComplianceOfficer complianceOfficer) {
        return complianceOfficerRepository.save(complianceOfficer);
    }

    public List<ComplianceOfficer> findAll() {
        return complianceOfficerRepository.findAll();
    }

    public Optional<ComplianceOfficer> findById(UUID id) {
        return complianceOfficerRepository.findById(id);
    }

    public List<ComplianceOfficer> findByDocumentTypeName(String name) {
        return complianceOfficerRepository.findByDocumentTypeName(name);
    }

    public List<Holder> findHoldersByComplianceOfficerId(UUID complianceOfficerId) {
        return itemRepository.findDistinctHoldersByComplianceOfficerId(complianceOfficerId);
    }

    @Transactional
    public String addDocumentType(UUID complianceOfficerId, UUID documentTypeId) {
        Optional<ComplianceOfficer> officerOpt = complianceOfficerRepository.findById(complianceOfficerId);
        if (officerOpt.isEmpty()) {
            return "The compliance officer with that id does not exist";
        }

        Optional<DocumentType> docTypeOpt = documentTypeRepository.findById(documentTypeId);
        if (docTypeOpt.isEmpty()) {
            return "That document type does not exist";
        }

        ComplianceOfficer officer = officerOpt.get();
        DocumentType docType = docTypeOpt.get();

        if (officer.getDocumentTypes().contains(docType)) {
            return "The compliance officer already has that document type";
        }

        officer.getDocumentTypes().add(docType);
        complianceOfficerRepository.save(officer);
        return "Document type added to the compliance officer";
    }

    @Transactional
    public String changeBranch(UUID complianceOfficerId, int branchNumber) {
        Optional<ComplianceOfficer> officerOpt = complianceOfficerRepository.findById(complianceOfficerId);
        if (officerOpt.isEmpty()) {
            return "The compliance officer with that id does not exist";
        }

        Optional<Branch> branchOpt = branchRepository.findByBranchNumber(branchNumber);
        if (branchOpt.isEmpty()) {
            return "The branch with that branchNumber does not exist";
        }

        Branch newBranch = branchOpt.get();
        ComplianceOfficer officer = officerOpt.get();

        if (officer.getBranch() != null && officer.getBranch().getId().equals(newBranch.getId())) {
            return "That branch is taken by another compliance officer";
        }

        if (complianceOfficerRepository.existsByBranch(newBranch)) {
            return "That branch is taken by another compliance officer";
        }

        officer.setBranch(newBranch);
        complianceOfficerRepository.save(officer);
        return "Branch changed successfully";
    }

    public ComplianceOfficer update(ComplianceOfficer complianceOfficer) {
        return complianceOfficerRepository.save(complianceOfficer);
    }

    public void delete(UUID id) {
        complianceOfficerRepository.deleteById(id);
    }
}