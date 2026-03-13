package auca.ac.rw.wordCounter.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import auca.ac.rw.wordCounter.domain.WordFrequency;

@Repository
public interface WordFrequencyRepository extends JpaRepository<WordFrequency, UUID> {
    
}
