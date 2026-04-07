package cy.ac.ucy.cs.epl425.HRS.repository;

import cy.ac.ucy.cs.epl425.HRS.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {


    @Query("""
           SELECT r FROM Reservation r
           WHERE (:startDate IS NULL OR r.startDate >= :startDate)
             AND (:endDate   IS NULL OR r.endDate   <= :endDate)
             AND (:valid     IS NULL OR r.valid       = :valid)
           """)
    List<Reservation> findByFilters(
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate,
            @Param("valid")     Boolean   valid
    );
}
