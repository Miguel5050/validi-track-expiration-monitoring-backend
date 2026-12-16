package validi_track_expiration_monitoring.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import validi_track_expiration_monitoring.domain.Branch;

public interface BranchRepository extends JpaRepository<Branch, UUID> {
    @Query("SELECT b FROM Branch b WHERE NOT EXISTS (SELECT c FROM ComplianceOfficer c WHERE c.branch = b) ORDER BY b.branchNumber ASC")
     List<Branch> findFreeBranches();
      
      Optional<Branch> findByBranchNumber(int branchNumber);
}
