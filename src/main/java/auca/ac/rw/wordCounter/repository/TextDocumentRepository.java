package auca.ac.rw.wordCounter.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import auca.ac.rw.wordCounter.domain.TextDocument;

@Repository
public interface TextDocumentRepository extends JpaRepository<TextDocument, UUID> {
    
    List<TextDocument> findByUser_Email(String email);
    
    List<TextDocument> findByUser_Name(String name);
    
    List<TextDocument> findByUser_EmailOrUser_Name(String email, String name);
    
    Page<TextDocument> findAll(Pageable pageable);
}
