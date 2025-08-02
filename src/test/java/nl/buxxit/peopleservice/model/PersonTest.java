package nl.buxxit.peopleservice.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    @Test
    void shouldSetPartnerBidirectionally() {
        Person person1 = new Person(1L);
        Person person2 = new Person(2L);

        person1.setPartner(person2);

        assertEquals(person2, person1.getPartner());
        assertEquals(person1, person2.getPartner());
    }

    @Test
    void shouldReplaceExistingPartner() {
        Person person1 = new Person(1L);
        Person person2 = new Person(2L);
        Person person3 = new Person(3L);

        person1.setPartner(person2);

        person1.setPartner(person3);

        assertEquals(person3, person1.getPartner());
        assertEquals(person1, person3.getPartner());
        assertNull(person2.getPartner());
    }

    @Test
    void shouldClearPartnerWhenSetToNull() {
        Person person1 = new Person(1L);
        Person person2 = new Person(2L);
        person1.setPartner(person2);

        person1.setPartner(null);

        assertNull(person1.getPartner());
        assertNull(person2.getPartner());
    }

    @Test
    void shouldAddParentChildRelationshipBidirectionally() {
        Person parent = new Person(1L);
        Person child = new Person(2L);

        parent.addChild(child);

        assertTrue(parent.getChildren().contains(child));
        assertTrue(child.getParents().contains(parent));
    }

    @Test
    void shouldAddChildParentRelationshipBidirectionally() {
        Person parent = new Person(1L);
        Person child = new Person(2L);

        child.addParent(parent);

        assertTrue(parent.getChildren().contains(child));
        assertTrue(child.getParents().contains(parent));
    }

    @Test
    void shouldNotAddDuplicateParentChildRelationships() {
        Person parent = new Person(1L);
        Person child = new Person(2L);

        parent.addChild(child);
        parent.addChild(child);

        assertEquals(1, parent.getChildren().size());
        assertEquals(1, child.getParents().size());
    }

    @Test
    void shouldRemoveParentChildRelationshipBidirectionally() {
        Person parent = new Person(1L);
        Person child = new Person(2L);
        parent.addChild(child);

        parent.removeChild(child);

        assertFalse(parent.getChildren().contains(child));
        assertFalse(child.getParents().contains(parent));
    }

    @Test
    void shouldClearAllRelationships() {
        // Given
        Person person = new Person(1L);
        Person partner = new Person(2L);
        Person parent = new Person(3L);
        Person child = new Person(4L);

        person.setPartner(partner);
        person.addParent(parent);
        person.addChild(child);

        person.clearAllRelationships();

        assertNull(person.getPartner());
        assertTrue(person.getParents().isEmpty());
        assertTrue(person.getChildren().isEmpty());

        assertNull(partner.getPartner());
        assertFalse(parent.getChildren().contains(person));
        assertFalse(child.getParents().contains(person));
    }

    @Test
    void shouldReturnCorrectChildrenCount() {
        Person person = new Person(1L);
        Person child1 = new Person(2L);
        Person child2 = new Person(3L);

        assertEquals(0, person.getChildrenCount());

        person.addChild(child1);
        assertEquals(1, person.getChildrenCount());

        person.addChild(child2);
        assertEquals(2, person.getChildrenCount());
    }

    @Test
    void shouldReturnCorrectPartnerStatus() {
        Person person = new Person(1L);
        Person partner = new Person(2L);

        assertFalse(person.hasPartner());

        person.setPartner(partner);
        assertTrue(person.hasPartner());

        person.setPartner(null);
        assertFalse(person.hasPartner());
    }
}