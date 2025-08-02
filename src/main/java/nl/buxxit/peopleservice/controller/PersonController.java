package nl.buxxit.peopleservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nl.buxxit.peopleservice.dto.PersonRequestDto;
import nl.buxxit.peopleservice.dto.PersonResponseDto;
import nl.buxxit.peopleservice.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/people")
@RequiredArgsConstructor
public class PersonController {
    private final PersonService personService;

    @PostMapping
    public ResponseEntity<List<PersonResponseDto>> createOrUpdatePerson(@Valid @RequestBody PersonRequestDto requestDto) {
        personService.createOrUpdatePerson(requestDto);
        List<PersonResponseDto> matchingPeople = personService.findAllMatchingPeople();

        if (matchingPeople.isEmpty()) {
            return ResponseEntity.status(444).build();
        }

        return ResponseEntity.ok(matchingPeople);
    }

    @DeleteMapping
    public ResponseEntity<Void> deletePeople(@RequestBody List<Long> idsToDelete) {
        personService.deletePeople(idsToDelete);
        return ResponseEntity.ok().build();
    }
}
