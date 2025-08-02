package nl.buxxit.peopleservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import nl.buxxit.peopleservice.dto.PersonRequestDto;
import nl.buxxit.peopleservice.dto.PersonResponseDto;
import nl.buxxit.peopleservice.mapper.PersonMapper;
import nl.buxxit.peopleservice.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonService {
    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    public List<PersonResponseDto> createOrUpdateAndFindMatches(PersonRequestDto dto) {
        throw new RuntimeException("Not yet implemented");
    }
}
