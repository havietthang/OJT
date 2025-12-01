package com.lms.testorder.repository;

import com.lms.testorder.entity.Reagent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReagentRepository extends JpaRepository<Reagent, String> {
}
