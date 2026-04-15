package cy.ac.ucy.cs.epl425.HRS.service;

import cy.ac.ucy.cs.epl425.HRS.model.Person;
import cy.ac.ucy.cs.epl425.HRS.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class PersonDetailsService implements UserDetailsService {

  @Autowired private PersonRepository personRepository;

  /**
   * Loads a user's specific record during the Spring Security authentication process. Retrieves the
   * Person entity by username and constructs a Spring Security UserDetails object containing their
   * credentials and roles.
   *
   * @param username The username identifying the person whose details are to be retrieved.
   * @return A UserDetails object populated with the user's username, password, and assigned roles.
   * @throws UsernameNotFoundException If no person is found in the database matching the provided
   *     username.
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Person person =
        personRepository
            .findByUsername(username)
            .orElseThrow(
                () -> new UsernameNotFoundException("Person not found with username: " + username));
    return User.builder()
        .username(person.getUsername())
        .password(person.getPassword())
        .roles(person.getRole().getName())
        .build();
  }
}
