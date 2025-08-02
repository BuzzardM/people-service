package nl.buxxit.peopleservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@AllArgsConstructor
@Getter
public class PersonBasicDto {
    private Long id;
    private String name;
    private LocalDate birthDate;
}
