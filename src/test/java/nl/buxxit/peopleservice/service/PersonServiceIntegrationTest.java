package nl.buxxit.peopleservice.service;

import nl.buxxit.peopleservice.dto.PersonReferenceDto;
import nl.buxxit.peopleservice.dto.PersonRequestDto;
import nl.buxxit.peopleservice.dto.PersonResponseDto;
import nl.buxxit.peopleservice.model.Person;
import nl.buxxit.peopleservice.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional
class PersonServiceIntegrationTest {
    @Autowired
    private PersonService personService;

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();
    }

    @Test
    void shouldCreateNewPerson() {
        PersonRequestDto dto = createPersonRequest(1L, "John Doe", LocalDate.of(1980, 1, 1));

        personService.createOrUpdatePerson(dto);

        Person savedPerson = personRepository.findById(1L).orElse(null);
        assertNotNull(savedPerson);
        assertEquals("John Doe", savedPerson.getName());
        assertEquals(LocalDate.of(1980, 1, 1), savedPerson.getBirthDate());
    }

    @Test
    void shouldUpdateExistingPerson() {
        PersonRequestDto initialDto = createPersonRequest(1L, "John", LocalDate.of(1980, 1, 1));
        personService.createOrUpdatePerson(initialDto);

        PersonRequestDto updateDto = createPersonRequest(1L, "John Updated", LocalDate.of(1985, 1, 1));
        personService.createOrUpdatePerson(updateDto);

        Person updatedPerson = personRepository.findById(1L).orElse(null);
        assertNotNull(updatedPerson);
        assertEquals("John Updated", updatedPerson.getName());
        assertEquals(LocalDate.of(1985, 1, 1), updatedPerson.getBirthDate());
        assertEquals(1, personRepository.count());
    }

    @Test
    void shouldCreatePersonWithPartner() {
        PersonRequestDto dto = createPersonRequest(1L, "John", null);
        dto.setPartner(new PersonReferenceDto(2L));

        personService.createOrUpdatePerson(dto);

        Person john = personRepository.findById(1L).orElse(null);
        Person partner = personRepository.findById(2L).orElse(null);

        assertNotNull(john);
        assertNotNull(partner);
        assertEquals(partner, john.getPartner());
        assertEquals(john, partner.getPartner());
    }

    @Test
    void shouldCreatePersonWithChildren() {
        PersonRequestDto dto = createPersonRequest(1L, "Parent", null);
        dto.setChildren(List.of(
                new PersonReferenceDto(2L),
                new PersonReferenceDto(3L)
        ));

        personService.createOrUpdatePerson(dto);

        Person parent = personRepository.findById(1L).orElse(null);
        Person child1 = personRepository.findById(2L).orElse(null);
        Person child2 = personRepository.findById(3L).orElse(null);

        assertNotNull(parent);
        assertNotNull(child1);
        assertNotNull(child2);

        assertEquals(2, parent.getChildren().size());
        assertTrue(parent.getChildren().contains(child1));
        assertTrue(parent.getChildren().contains(child2));
        assertTrue(child1.getParents().contains(parent));
        assertTrue(child2.getParents().contains(parent));
    }

    @Test
    void shouldClearOldRelationshipsWhenUpdating() {
        PersonRequestDto initialDto = createPersonRequest(1L, "John", null);
        initialDto.setPartner(new PersonReferenceDto(2L));
        initialDto.setChildren(List.of(new PersonReferenceDto(3L)));
        personService.createOrUpdatePerson(initialDto);

        PersonRequestDto updateDto = createPersonRequest(1L, "John", null);
        updateDto.setPartner(new PersonReferenceDto(4L));
        updateDto.setChildren(List.of(new PersonReferenceDto(5L)));
        personService.createOrUpdatePerson(updateDto);

        Person john = personRepository.findById(1L).orElse(null);
        Person oldPartner = personRepository.findById(2L).orElse(null);
        Person oldChild = personRepository.findById(3L).orElse(null);
        Person newPartner = personRepository.findById(4L).orElse(null);
        Person newChild = personRepository.findById(5L).orElse(null);

        assertNotNull(john);

        assertEquals(newPartner, john.getPartner());
        assertEquals(john, newPartner.getPartner());
        assertTrue(john.getChildren().contains(newChild));
        assertTrue(newChild.getParents().contains(john));

        assertNull(oldPartner.getPartner());
        assertFalse(oldChild.getParents().contains(john));
    }

    @Test
    void shouldFindMatchingPeople() {
        createMatchingFamily();

        List<PersonResponseDto> matchingPeople = personService.findAllMatchingPeople();

        assertEquals(2, matchingPeople.size());

        PersonResponseDto parent = matchingPeople.stream()
                .filter(p -> p.getId().equals(1L))
                .findFirst()
                .orElseThrow();
        PersonResponseDto partner = matchingPeople.stream()
                .filter(p -> p.getId().equals(2L))
                .findFirst()
                .orElseThrow();

        // Verify parent
        assertEquals("Parent", parent.getName());
        assertNotNull(parent.getPartner());
        assertEquals(2L, parent.getPartner().getId());
        assertEquals(3, parent.getChildren().size());

        // Verify partner
        assertEquals("Partner", partner.getName());
        assertNotNull(partner.getPartner());
        assertEquals(1L, partner.getPartner().getId());
        assertEquals(3, partner.getChildren().size());
    }

    @Test
    void shouldReturnEmptyList_WhenNoPersonMatchesPattern() {
        PersonRequestDto dto = createPersonRequest(1L, "Single Person", null);
        personService.createOrUpdatePerson(dto);

        List<PersonResponseDto> matchingPeople = personService.findAllMatchingPeople();

        assertTrue(matchingPeople.isEmpty());
    }

    @Test
    void shouldHandleMultipleMatchingPeople() {
        createMatchingFamily(); // Creates person with ID 1 and 2

        createSecondMatchingFamily(); // Creates person with ID 10 and 11


        List<PersonResponseDto> matchingPeople = personService.findAllMatchingPeople();

        assertEquals(4, matchingPeople.size());
        assertTrue(matchingPeople.stream().anyMatch(p -> p.getId().equals(1L)));
        assertTrue(matchingPeople.stream().anyMatch(p -> p.getId().equals(2L)));
        assertTrue(matchingPeople.stream().anyMatch(p -> p.getId().equals(10L)));
        assertTrue(matchingPeople.stream().anyMatch(p -> p.getId().equals(11L)));
    }

    private void createMatchingFamily() {
        PersonRequestDto parent = new PersonRequestDto();
        parent.setId(1L);
        parent.setName("Parent");
        parent.setPartner(new PersonReferenceDto(2L));
        parent.setChildren(List.of(new PersonReferenceDto(3L), new PersonReferenceDto(4L), new PersonReferenceDto(5L)));
        personService.createOrUpdatePerson(parent);

        // Create partner with same children
        PersonRequestDto partner = new PersonRequestDto();
        partner.setId(2L);
        partner.setName("Partner");
        partner.setPartner(new PersonReferenceDto(1L));
        partner.setChildren(List.of(new PersonReferenceDto(3L), new PersonReferenceDto(4L), new PersonReferenceDto(5L)));
        personService.createOrUpdatePerson(partner);

        // Create children with both parents
        PersonRequestDto child1 = new PersonRequestDto();
        child1.setId(3L);
        child1.setName("Child1");
        child1.setBirthDate(LocalDate.now().minusYears(5));
        child1.setParent1(new PersonReferenceDto(1L));
        child1.setParent2(new PersonReferenceDto(2L));
        personService.createOrUpdatePerson(child1);

        PersonRequestDto child2 = new PersonRequestDto();
        child2.setId(4L);
        child2.setName("Child2");
        child2.setBirthDate(LocalDate.now().minusYears(20));
        child2.setParent1(new PersonReferenceDto(1L));
        child2.setParent2(new PersonReferenceDto(2L));
        personService.createOrUpdatePerson(child2);

        PersonRequestDto child3 = new PersonRequestDto();
        child3.setId(5L);
        child3.setName("Child3");
        child3.setBirthDate(LocalDate.now().minusYears(25));
        child3.setParent1(new PersonReferenceDto(1L));
        child3.setParent2(new PersonReferenceDto(2L));
        personService.createOrUpdatePerson(child3);
    }

    private void createSecondMatchingFamily() {
        PersonRequestDto parent = new PersonRequestDto();
        parent.setId(10L);
        parent.setName("Parent2");
        parent.setPartner(new PersonReferenceDto(11L));
        parent.setChildren(List.of(new PersonReferenceDto(12L), new PersonReferenceDto(13L), new PersonReferenceDto(14L)));
        personService.createOrUpdatePerson(parent);

        PersonRequestDto partner = new PersonRequestDto();
        partner.setId(11L);
        partner.setName("Partner2");
        partner.setPartner(new PersonReferenceDto(10L));
        partner.setChildren(List.of(new PersonReferenceDto(12L), new PersonReferenceDto(13L), new PersonReferenceDto(14L)));
        personService.createOrUpdatePerson(partner);

        PersonRequestDto child1 = new PersonRequestDto();
        child1.setId(12L);
        child1.setName("Child4");
        child1.setBirthDate(LocalDate.now().minusYears(10));
        child1.setParent1(new PersonReferenceDto(10L));
        child1.setParent2(new PersonReferenceDto(11L));
        personService.createOrUpdatePerson(child1);

        PersonRequestDto child2 = new PersonRequestDto();
        child2.setId(13L);
        child2.setName("Child5");
        child2.setBirthDate(LocalDate.now().minusYears(22));
        child2.setParent1(new PersonReferenceDto(10L));
        child2.setParent2(new PersonReferenceDto(11L));
        personService.createOrUpdatePerson(child2);

        PersonRequestDto child3 = new PersonRequestDto();
        child3.setId(14L);
        child3.setName("Child6");
        child3.setBirthDate(LocalDate.now().minusYears(27));
        child3.setParent1(new PersonReferenceDto(10L));
        child3.setParent2(new PersonReferenceDto(11L));
        personService.createOrUpdatePerson(child3);
    }

    private PersonRequestDto createPersonRequest(Long id, String name, LocalDate birthDate) {
        PersonRequestDto dto = new PersonRequestDto();
        dto.setId(id);
        dto.setName(name);
        dto.setBirthDate(birthDate);
        return dto;
    }
}