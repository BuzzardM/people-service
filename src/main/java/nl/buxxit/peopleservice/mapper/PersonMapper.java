package nl.buxxit.peopleservice.mapper;

import nl.buxxit.peopleservice.dto.PersonBasicDto;
import nl.buxxit.peopleservice.dto.PersonResponseDto;
import nl.buxxit.peopleservice.model.Person;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PersonMapper {
    public PersonResponseDto toResponseDto(Person person) {
        return new PersonResponseDto(
                person.getId(),
                person.getName(),
                person.getBirthDate(),
                person.getPartner() != null ? toBasicDto(person.getPartner()) : null,
                person.getParents().stream().map(this::toBasicDto).collect(Collectors.toSet()),
                person.getChildren().stream().map(this::toBasicDto).collect(Collectors.toSet())
        );
    }

    private PersonBasicDto toBasicDto(Person person) {
        return new PersonBasicDto(
                person.getId(),
                person.getName(),
                person.getBirthDate()
        );
    }
}
