package validi_track_expiration_monitoring.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import validi_track_expiration_monitoring.domain.RenewalRecord;

public interface RenewalRecordRepository extends JpaRepository<RenewalRecord, UUID> {
    List<RenewalRecord> findByItemHolderHolderCodeOrderByRenewedDateDesc(String holderCode);

    boolean existsByItemId(UUID itemId);
}