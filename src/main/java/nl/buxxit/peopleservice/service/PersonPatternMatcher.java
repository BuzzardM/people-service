package nl.buxxit.peopleservice.service;

import nl.buxxit.peopleservice.model.Person;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;

@Component
public class PersonPatternMatcher {
    private static final int ADULT_AGE = 18;
    private static final int REQUIRED_CHILDREN_COUNT = 3;

    public boolean matchesPattern(Person person) {
        return hasPartner(person) &&
                hasExactlyRequiredChildrenCount(person) &&
                allChildrenShareSameOtherParent(person) &&
                hasAtLeastOneMinorChild(person);
    }

    private boolean hasPartner(Person person) {
        return person.hasPartner();
    }

    private boolean hasExactlyRequiredChildrenCount(Person person) {
        return person.getChildrenCount() == REQUIRED_CHILDREN_COUNT;
    }

    private boolean allChildrenShareSameOtherParent(Person person) {
        return person.getChildren().stream()
                .allMatch(child -> child.getParents().contains(person.getPartner()));
    }

    private boolean hasAtLeastOneMinorChild(Person person) {
        return person.getChildren().stream()
                .anyMatch(this::isMinor);
    }

    private boolean isMinor(Person child) {
        return child.getBirthDate() != null &&
                Period.between(child.getBirthDate(), LocalDate.now()).getYears() < ADULT_AGE;
    }
}
