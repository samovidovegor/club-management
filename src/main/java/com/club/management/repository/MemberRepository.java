package com.club.management.repository;

import com.club.management.entity.Member;
import com.club.management.entity.MemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByStatus(MemberStatus status);

    List<Member> findByLastName(String lastName);

    List<Member> findByStatusNot(MemberStatus status);
}


