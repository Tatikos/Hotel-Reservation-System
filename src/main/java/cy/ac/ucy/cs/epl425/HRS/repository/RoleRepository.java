package cy.ac.ucy.cs.epl425.HRS.repository;

import cy.ac.ucy.cs.epl425.HRS.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {}
