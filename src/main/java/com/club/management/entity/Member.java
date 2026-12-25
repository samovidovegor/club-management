package com.club.management.entity;


import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "middle_name", length = 100)
    private String middleName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Member() {
    }

    public Member(String firstName, String lastName, String middleName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.status = MemberStatus.ACTIVE;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }


    public Long getId() {
        return id;
    }

    public void updateName(
            String firstName,
            String lastName,
            String middleName
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.updatedAt = Instant.now();
    }

    public void block() {
        if (status != MemberStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only acrive members can be blocked"
            );
        }
        this.status = MemberStatus.BLOCKED;
        this.updatedAt = Instant.now();
    }

    public void unblock() {
        if (status != MemberStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Only blocked members can be unblocked"
            );
        }
        this.status = MemberStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    public void delete() {
        if (status == MemberStatus.DELETED) {
            throw new IllegalStateException(
                    "Member is already deleted"
            );
        }
        this.status = MemberStatus.DELETED;
        this.deletedAt = this.updatedAt;
        this.updatedAt = Instant.now();
    }

}
