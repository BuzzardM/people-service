package nl.buxxit.peopleservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.buxxit.peopleservice.dto.PersonReferenceDto;
import nl.buxxit.peopleservice.dto.PersonRequestDto;
import nl.buxxit.peopleservice.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PersonControllerIntegrationTest {
    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void shouldReturn444_WhenNoPersonMatchesPattern() throws Exception {
        PersonRequestDto request = createMinimalPersonRequest(1L, "John");

        mockMvc.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is(444));
    }

    @Test
    void shouldReturn200WithJsonResponse_WhenPatternIsMatched() throws Exception {
        createMatchingFamilyViaApi();

        mockMvc.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                createFinalChildRequest())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[1].id").exists())
                .andExpect(jsonPath("$[1].name").exists());
    }

    @Test
    void shouldHandleInvalidJson() throws Exception {
        String invalidJson = "{\"name\": \"John\"}"; // Missing required id field

        mockMvc.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleMalformedJson() throws Exception {
        String malformedJson = "{\"name\": \"John\", \"id\": }"; // Syntax error

        mockMvc.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleMissingContentType() throws Exception {
        PersonRequestDto request = createMinimalPersonRequest(1L, "John");

        mockMvc.perform(post("/api/v1/people")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldHandleEmptyRequestBody() throws Exception {
        mockMvc.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    // Helper methods for minimal test setup, it creates just enough data to test the web layer. business logic is tested in service tests
    private void createMatchingFamilyViaApi() throws Exception {
        PersonRequestDto parent1 = createPersonWithPartnerAndChildren(1L, "Parent1", 2L,
                List.of(3L, 4L, 5L));
        PersonRequestDto parent2 = createPersonWithPartnerAndChildren(2L, "Parent2", 1L,
                List.of(3L, 4L, 5L));

        postPerson(parent1);
        postPerson(parent2);
        postPerson(createChildRequest(3L, "Child1", 5, 1L, 2L));
        postPerson(createChildRequest(4L, "Child2", 10, 1L, 2L));
    }

    private PersonRequestDto createFinalChildRequest() {
        return createChildRequest(5L, "Child3", 15, 1L, 2L);
    }

    private void postPerson(PersonRequestDto person) throws Exception {
        mockMvc.perform(post("/api/v1/people")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(person)));
    }

    private PersonRequestDto createMinimalPersonRequest(Long id, String name) {
        PersonRequestDto dto = new PersonRequestDto();
        dto.setId(id);
        dto.setName(name);
        return dto;
    }

    private PersonRequestDto createPersonWithPartnerAndChildren(Long id, String name, Long partnerId,
                                                                List<Long> childrenIds) {
        PersonRequestDto dto = new PersonRequestDto();
        dto.setId(id);
        dto.setName(name);
        dto.setPartner(new PersonReferenceDto(partnerId));
        dto.setChildren(childrenIds.stream()
                .map(PersonReferenceDto::new)
                .toList());
        return dto;
    }

    private PersonRequestDto createChildRequest(Long id, String name, int ageYears,
                                                Long parent1Id, Long parent2Id) {
        PersonRequestDto dto = new PersonRequestDto();
        dto.setId(id);
        dto.setName(name);
        dto.setBirthDate(LocalDate.now().minusYears(ageYears));
        dto.setParent1(new PersonReferenceDto(parent1Id));
        dto.setParent2(new PersonReferenceDto(parent2Id));
        return dto;
    }
}