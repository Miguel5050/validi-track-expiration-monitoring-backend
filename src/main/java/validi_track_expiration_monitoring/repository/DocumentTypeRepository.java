package validi_track_expiration_monitoring.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import validi_track_expiration_monitoring.domain.DocumentType;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, UUID> {
  @Query("SELECT d FROM DocumentType d WHERE d.complianceOfficers IS EMPTY")
   List<DocumentType> findUnusedDocumentTypes(); 
}
