package auca.ac.rw.wordCounter.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import auca.ac.rw.wordCounter.domain.Word;

@Repository
public interface WordRepository extends JpaRepository<Word, UUID> {
    
    Boolean existsByWordText(String wordText);
    
    Optional<Word> findByWordText(String wordText);
}
