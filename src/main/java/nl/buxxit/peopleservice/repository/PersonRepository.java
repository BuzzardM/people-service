package nl.buxxit.peopleservice.repository;

import nl.buxxit.peopleservice.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
}
