package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.TypeOfProfession;

@Repository
public interface TypeOfProfessionRepository extends JpaRepository<TypeOfProfession, Long> {
}

