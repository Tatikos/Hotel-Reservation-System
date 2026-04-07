package cy.ac.ucy.cs.epl425.HRS.repository;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PersonRepository extends JpaRepository<Person, Integer> {


    Optional<Person> findByUsername(String username);

    List<Person> findByCityContainingIgnoreCase(String city);
}
