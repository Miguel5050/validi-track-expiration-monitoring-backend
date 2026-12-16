package validi_track_expiration_monitoring.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import validi_track_expiration_monitoring.domain.Branch;
import validi_track_expiration_monitoring.domain.ComplianceOfficer;

public interface ComplianceOfficerRepository extends JpaRepository<ComplianceOfficer, UUID> {
    @Query("SELECT DISTINCT c FROM ComplianceOfficer c JOIN c.documentTypes d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ComplianceOfficer> findByDocumentTypeName(@Param("name") String name);

    boolean existsByBranch(Branch branch);
}