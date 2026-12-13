package ru.afterwork;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdventureRepository extends JpaRepository<Adventure, Long> {
    List<Adventure> findByCompletedFalseOrderByIdAsc();
}
