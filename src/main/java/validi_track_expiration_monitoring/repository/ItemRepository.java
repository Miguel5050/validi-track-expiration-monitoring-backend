package validi_track_expiration_monitoring.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import validi_track_expiration_monitoring.domain.Holder;
import validi_track_expiration_monitoring.domain.Item;
import validi_track_expiration_monitoring.domain.ValidityStatus;

public interface ItemRepository extends JpaRepository<Item, UUID> {
    List<Item> findByStatusOrderByExpiryDateAsc(ValidityStatus status);

    List<Item> findByExpiryDateBetweenOrderByExpiryDateAsc(LocalDate start, LocalDate end);

    boolean existsByComplianceOfficerIdAndExpiryDateAndStatusNot(
            UUID complianceOfficerId, LocalDate expiryDate, ValidityStatus status);

    @Query("SELECT DISTINCT i.holder FROM Item i WHERE i.complianceOfficer.id = :complianceOfficerId")
    List<Holder> findDistinctHoldersByComplianceOfficerId(@Param("complianceOfficerId") UUID complianceOfficerId);

    @Query("SELECT i.status, COUNT(i) FROM Item i GROUP BY i.status")
    List<Object[]> countItemsGroupedByStatus();

    @Modifying
    @Query("UPDATE Item i SET i.status = validi_track_expiration_monitoring.domain.ValidityStatus.EXPIRED WHERE i.complianceOfficer.id = :complianceOfficerId AND i.expiryDate = :date AND i.status <> validi_track_expiration_monitoring.domain.ValidityStatus.RENEWED")
    int expireItemsForOfficerOnDate(@Param("complianceOfficerId") UUID complianceOfficerId, @Param("date") LocalDate date);

    long countByExpiryDate(LocalDate expiryDate);

    long countByStatus(ValidityStatus status);
}