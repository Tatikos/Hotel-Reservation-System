package cy.ac.ucy.cs.epl425.HRS.controller;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import cy.ac.ucy.cs.epl425.HRS.model.Reservation;
import cy.ac.ucy.cs.epl425.HRS.repository.PersonRepository;
import cy.ac.ucy.cs.epl425.HRS.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private PersonRepository personRepository;


    private boolean isManager(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
    }

    private Optional<Person> currentPerson(Authentication auth) {
        return personRepository.findByUsername(auth.getName());
    }

    private boolean isValidDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return false;
        return !startDate.isAfter(endDate);
    }


    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

            @RequestParam(required = false) Boolean valid) {
        try {
            if (startDate != null && endDate == null) {
                endDate = LocalDate.now();
            }
            List<Reservation> list = reservationRepository.findByFilters(startDate, endDate, valid);
            return list.isEmpty()? ResponseEntity.noContent().build(): ResponseEntity.ok(list);

        } catch (Exception e) {
            log.error("GET /api/reservations failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(
            @PathVariable Integer id,
            Authentication auth) {
        try {
            Optional<Reservation> opt = reservationRepository.findById(id);
            if (opt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!isManager(auth)) {
                Optional<Person> me = currentPerson(auth);
                if (me.isEmpty() || !opt.get().getPerson().getId().equals(me.get().getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
            }

            return ResponseEntity.ok(opt.get());

        } catch (Exception e) {
            log.error("GET /api/reservations/{} failed", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }


    @PostMapping("/persons/{pid}")
    public ResponseEntity<Reservation> createReservation(
            @PathVariable Integer pid,
            @RequestBody(required = false) Reservation reservation,
            Authentication auth) {
        try {
            if (reservation == null) {
                return ResponseEntity.notFound().build();
            }

            if (!isValidDateRange(reservation.getStartDate(), reservation.getEndDate())) {
                return ResponseEntity.badRequest().build();
            }

            if (!isManager(auth)) {
                Optional<Person> me = currentPerson(auth);
                if (me.isEmpty() || !me.get().getId().equals(pid)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
            }

            Optional<Person> person = personRepository.findById(pid);
            if (person.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            reservation.setPerson(person.get());
            return ResponseEntity.status(HttpStatus.CREATED).body(reservationRepository.save(reservation));

        } catch (Exception e) {
            log.error("POST /api/reservations/persons/{} failed", pid, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(@PathVariable Integer id,@RequestBody(required = false) Reservation update,Authentication auth) {
        try {
            if (update == null) {
                return ResponseEntity.notFound().build();
            }

            if (!isValidDateRange(update.getStartDate(), update.getEndDate())) {
                return ResponseEntity.badRequest().build();
            }

            Optional<Reservation> existing = reservationRepository.findById(id);
            if (existing.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!isManager(auth)) {
                Optional<Person> me = currentPerson(auth);
                if (me.isEmpty() || !existing.get().getPerson().getId().equals(me.get().getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
            }

            Reservation reservation = existing.get();
            reservation.setStartDate(update.getStartDate());
            reservation.setEndDate(update.getEndDate());
            reservation.setValid(update.getValid());

            return ResponseEntity.ok(reservationRepository.save(reservation));

        } catch (Exception e) {
            log.error("PUT /api/reservations/{} failed", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }


    @DeleteMapping
    public ResponseEntity<Void> deleteAllReservations() {
        try {
            reservationRepository.deleteAll();
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("DELETE /api/reservations failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Integer id) {
        try {
            reservationRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("DELETE /api/reservations/{} failed", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
