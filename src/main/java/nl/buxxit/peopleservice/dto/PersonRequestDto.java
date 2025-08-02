package nl.buxxit.peopleservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class PersonRequestDto {
    @NotNull
    private Long id;

    private String name;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    private PersonReferenceDto parent1;
    private PersonReferenceDto parent2;
    private PersonReferenceDto partner;
    private List<PersonReferenceDto> children;
}
