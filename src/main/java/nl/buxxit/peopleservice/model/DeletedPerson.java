package nl.buxxit.peopleservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "deleted_people")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DeletedPerson {
    @Id
    private Long id;
}