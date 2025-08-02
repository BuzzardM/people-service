package nl.buxxit.peopleservice.service;

import nl.buxxit.peopleservice.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PersonPatternMatcherTest {

    private PersonPatternMatcher patternMatcher;

    @BeforeEach
    void setUp() {
        patternMatcher = new PersonPatternMatcher();
    }

    @Test
    void shouldMatchPattern_WhenPersonHasPartnerThreeChildrenWithSameOtherParentAndOneMinor() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = createChild(3L, 5);
        Person child2 = createChild(4L, 20);
        Person child3 = createChild(5L, 25);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        partner.addChild(child1);
        partner.addChild(child2);
        partner.addChild(child3);

        assertTrue(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldNotMatchPattern_WhenPersonHasNoPartner() {
        Person person = new Person(1L);
        Person child1 = createChild(3L, 5);
        Person child2 = createChild(4L, 10);
        Person child3 = createChild(5L, 15);

        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        assertFalse(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldNotMatchPattern_WhenPersonHasLessThanThreeChildren() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = createChild(3L, 5);
        Person child2 = createChild(4L, 10);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        partner.addChild(child1);
        partner.addChild(child2);

        assertFalse(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldNotMatchPattern_WhenPersonHasMoreThanThreeChildren() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = createChild(3L, 5);
        Person child2 = createChild(4L, 10);
        Person child3 = createChild(5L, 15);
        Person child4 = createChild(6L, 12);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);
        person.addChild(child4);

        partner.addChild(child1);
        partner.addChild(child2);
        partner.addChild(child3);
        partner.addChild(child4);

        assertFalse(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldNotMatchPattern_WhenNotAllChildrenShareSameOtherParent() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person anotherPerson = new Person(7L);
        Person child1 = createChild(3L, 5);
        Person child2 = createChild(4L, 10);
        Person child3 = createChild(5L, 15);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        partner.addChild(child1);
        partner.addChild(child2);
        anotherPerson.addChild(child3);

        assertFalse(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldMatchPattern_WhenOneChildHasNoBirthDateButOthersAreMinors() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = new Person(3L);
        Person child2 = createChild(4L, 10);
        Person child3 = createChild(5L, 15);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        partner.addChild(child1);
        partner.addChild(child2);
        partner.addChild(child3);

        assertTrue(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldNotMatchPattern_WhenAllChildrenAreAdults() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = createChild(3L, 20);
        Person child2 = createChild(4L, 25);
        Person child3 = createChild(5L, 30);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        partner.addChild(child1);
        partner.addChild(child2);
        partner.addChild(child3);

        assertFalse(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldNotMatchPattern_WhenAllChildrenHaveNoBirthDate() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = new Person(3L);
        Person child2 = new Person(4L);
        Person child3 = new Person(5L);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        partner.addChild(child1);
        partner.addChild(child2);
        partner.addChild(child3);

        assertFalse(patternMatcher.matchesPattern(person));
    }

    @Test
    void shouldMatchPattern_WhenChildIsExactly18YearsOld() {
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person child1 = createChild(3L, 17);
        Person child2 = new Person(4L);
        child2.setBirthDate(LocalDate.now().minusYears(18));
        Person child3 = createChild(5L, 25);

        person.setPartner(partner);
        person.addChild(child1);
        person.addChild(child2);
        person.addChild(child3);

        partner.addChild(child1);
        partner.addChild(child2);
        partner.addChild(child3);

        assertTrue(patternMatcher.matchesPattern(person));
    }

    private Person createChild(Long id, int ageInYears) {
        Person child = new Person(id);
        child.setBirthDate(LocalDate.now().minusYears(ageInYears));
        return child;
    }
}