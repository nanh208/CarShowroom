package com.ares.repository;

import com.ares.model.LookbookCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LookbookCollectionRepository extends JpaRepository<LookbookCollection, Long> {
    List<LookbookCollection> findByActiveTrueOrderByIdDesc();
    Optional<LookbookCollection> findBySlug(String slug);
}
