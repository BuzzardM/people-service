package nl.buxxit.peopleservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.Set;

@AllArgsConstructor
@Getter
public class PersonResponseDto {
    private Long id;
    private String name;
    private LocalDate birthDate;

    private PersonBasicDto partner;
    private Set<PersonBasicDto> parents;
    private Set<PersonBasicDto> children;
}
