package nl.buxxit.peopleservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "people")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Person {
    @Id
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "partner_id")
    private Person partner;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "person_parent",
            joinColumns = @JoinColumn(name = "child_id"),
            inverseJoinColumns = @JoinColumn(name = "parent_id")
    )
    private Set<Person> parents = new HashSet<>();

    @ManyToMany(mappedBy = "parents", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Person> children = new HashSet<>();

    public Person(Long id) {
        this.id = id;
    }

    public boolean hasPartner() {
        return partner != null;
    }

    public int getChildrenCount() {
        return children.size();
    }

    public void setPartner(Person newPartner) {
        if (this.partner != null && this.partner != newPartner) {
            Person oldPartner = this.partner;
            this.partner = null;
            oldPartner.partner = null;
        }

        if (newPartner != null) {
            this.partner = newPartner;
            newPartner.partner = this;
        }
    }

    public void addParent(Person parent) {
        if (parent == null || parents.contains(parent)) return;
        if (parents.size() >= 2) {
            throw new IllegalStateException("A person can have at most two parents");
        }
        parents.add(parent);
        parent.children.add(this);
    }

    public void removeParent(Person parent) {
        if (parents.remove(parent)) {
            parent.children.remove(this);
        }
    }

    public void addChild(Person child) {
        if (child == null || children.contains(child)) return;
        children.add(child);
        child.parents.add(this);
    }

    public void removeChild(Person child) {
        if (children.remove(child)) {
            child.parents.remove(this);
        }
    }

    public void clearAllRelationships() {
        if (this.partner != null) {
            Person oldPartner = this.partner;
            this.partner = null;
            oldPartner.partner = null;
        }

        Set<Person> parentsToRemove = new HashSet<>(this.parents);
        for (Person parent : parentsToRemove) {
            removeParent(parent);
        }

        Set<Person> childrenToRemove = new HashSet<>(this.children);
        for (Person child : childrenToRemove) {
            removeChild(child);
        }
    }
}
