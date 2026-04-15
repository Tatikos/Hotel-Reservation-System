package cy.ac.ucy.cs.epl425.HRS.controller;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import cy.ac.ucy.cs.epl425.HRS.model.Reservation;
import cy.ac.ucy.cs.epl425.HRS.repository.PersonRepository;
import cy.ac.ucy.cs.epl425.HRS.repository.ReservationRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

  private static final Logger log = LoggerFactory.getLogger(ReservationController.class);

  @Autowired private ReservationRepository reservationRepository;

  @Autowired private PersonRepository personRepository;

  /**
   * Checks if the currently authenticated user has the "ROLE_MANAGER" authority.
   *
   * @param auth The authentication object containing the user's granted authorities.
   * @return true if the user has the manager role, false otherwise.
   */
  private boolean isManager(Authentication auth) {
    return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
  }

  /**
   * Retrieves the Person entity associated with the currently authenticated user based on their
   * username.
   *
   * @param auth The authentication object containing the current user's details.
   * @return An Optional containing the current Person if found, or an empty Optional otherwise.
   */
  private Optional<Person> currentPerson(Authentication auth) {
    return personRepository.findByUsername(auth.getName());
  }

  /**
   * Validates that the provided start and end dates are not null and that the start date does not
   * occur after the end date.
   *
   * @param startDate The starting date of the range.
   * @param endDate The ending date of the range.
   * @return true if the date range is valid, false otherwise.
   */
  private boolean isValidDateRange(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) return false;
    return !startDate.isAfter(endDate);
  }

  /**
   * Retrieves a list of reservations, optionally filtered by start date, end date, and validity
   * status.
   *
   * @param startDate An optional date to filter reservations starting on or after this date.
   * @param endDate An optional date to filter reservations ending on or before this date.
   * @param valid An optional boolean to filter reservations by their validity status.
   * @return A ResponseEntity containing the list of filtered reservations (HTTP 200 OK), or HTTP
   *     204 No Content if the list is empty. Returns HTTP 500 on error.
   */
  @GetMapping
  public ResponseEntity<List<Reservation>> getAllReservations(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate endDate,
      @RequestParam(required = false) Boolean valid) {
    try {
      List<Reservation> list = reservationRepository.findByFilters(startDate, endDate, valid);
      return list.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(list);

    } catch (Exception e) {
      log.error("GET /api/reservations failed", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Retrieves a specific reservation by its ID. Enforces authorization, ensuring standard users can
   * only access their own reservations while managers can access any.
   *
   * @param id The unique identifier of the reservation to retrieve.
   * @param auth The authentication details of the current user, used to verify authorization.
   * @return A ResponseEntity containing the reservation (HTTP 200), HTTP 403 Forbidden if access is
   *     denied, or HTTP 404 Not Found if the reservation doesn't exist.
   */
  @GetMapping("/{id}")
  public ResponseEntity<Reservation> getReservationById(
      @PathVariable Integer id, Authentication auth) {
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

  /**
   * Creates and saves a new reservation for a specific person. Validates the date range and ensures
   * standard users can only create reservations for themselves.
   *
   * @param pid The ID of the person for whom the reservation is being created.
   * @param reservation The Reservation object containing the details to be saved.
   * @param auth The authentication details of the current user, used to verify authorization.
   * @return A ResponseEntity containing the newly created reservation (HTTP 201 Created). Returns
   *     HTTP 400 for invalid dates, HTTP 403 if unauthorized, or HTTP 404 if the person or request
   *     body is missing.
   */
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
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(reservationRepository.save(reservation));

    } catch (Exception e) {
      log.error("POST /api/reservations/persons/{} failed", pid, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Updates the details of an existing reservation. Validates the new date range and ensures
   * standard users can only modify their own reservations.
   *
   * @param id The ID of the reservation to be updated.
   * @param update The Reservation object containing the updated fields (start date, end date, valid
   *     status).
   * @param auth The authentication details of the current user, used to verify authorization.
   * @return A ResponseEntity containing the updated reservation (HTTP 200). Returns HTTP 400 for
   *     invalid dates, HTTP 403 if unauthorized, or HTTP 404 if the reservation is missing.
   */
  @PutMapping("/{id}")
  public ResponseEntity<Reservation> updateReservation(
      @PathVariable Integer id,
      @RequestBody(required = false) Reservation update,
      Authentication auth) {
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

  /**
   * Deletes all reservations stored in the database.
   *
   * @return A ResponseEntity with an HTTP 204 No Content status upon successful deletion, or HTTP
   *     500 on error.
   */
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

  /**
   * Deletes a specific reservation from the database based on its ID.
   *
   * @param id The unique identifier of the reservation to delete.
   * @return A ResponseEntity with an HTTP 204 No Content status upon successful deletion, or HTTP
   *     500 on error.
   */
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
