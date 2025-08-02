package nl.buxxit.peopleservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import nl.buxxit.peopleservice.dto.PersonReferenceDto;
import nl.buxxit.peopleservice.dto.PersonRequestDto;
import nl.buxxit.peopleservice.dto.PersonResponseDto;
import nl.buxxit.peopleservice.mapper.PersonMapper;
import nl.buxxit.peopleservice.model.Person;
import nl.buxxit.peopleservice.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonService {
    private final PersonRepository personRepository;
    private final PersonMapper personMapper;
    private final PersonPatternMatcher patternMatcher;

    public void createOrUpdatePerson(PersonRequestDto dto) {
        Person person = findOrCreatePerson(dto.getId());
        person.setName(dto.getName());
        person.setBirthDate(dto.getBirthDate());

        person.clearAllRelationships();
        setRelationships(person, dto);

        personRepository.save(person);
    }

    private Person findOrCreatePerson(Long id) {
        return personRepository.findById(id)
                .orElse(new Person(id));
    }

    private void setRelationships(Person person, PersonRequestDto dto) {
        if (dto.getPartner() != null) {
            Person partner = findOrCreatePerson(dto.getPartner().id());
            person.setPartner(partner);
        }

        if (dto.getParent1() != null) {
            Person parent1 = findOrCreatePerson(dto.getParent1().id());
            person.addParent(parent1);
        }
        if (dto.getParent2() != null) {
            Person parent2 = findOrCreatePerson(dto.getParent2().id());
            person.addParent(parent2);
        }

        if (dto.getChildren() != null) {
            for (PersonReferenceDto childRef : dto.getChildren()) {
                Person child = findOrCreatePerson(childRef.id());
                person.addChild(child);
            }
        }
    }

    public List<PersonResponseDto> findAllMatchingPeople() {
        List<Person> allPeople = personRepository.findAll();

        return allPeople.stream()
                .filter(patternMatcher::matchesPattern)
                .map(personMapper::toResponseDto)
                .toList();
    }
}
