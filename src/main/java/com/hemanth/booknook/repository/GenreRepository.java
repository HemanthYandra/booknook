package com.hemanth.booknook.repository;

import com.hemanth.booknook.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findByNameIgnoreCase(String name);

    List<Genre> findByNameInIgnoreCase(Set<String> names);
}