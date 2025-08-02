package nl.buxxit.peopleservice.repository;

import nl.buxxit.peopleservice.model.DeletedPerson;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeletedPersonRepository extends JpaRepository<DeletedPerson, Long> {
}
