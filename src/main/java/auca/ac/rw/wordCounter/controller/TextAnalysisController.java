package auca.ac.rw.wordCounter.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import auca.ac.rw.wordCounter.domain.TextDocument;
import auca.ac.rw.wordCounter.service.TextAnalysisService;

@RestController
@RequestMapping("/api/analysis")
public class TextAnalysisController {
    
    @Autowired
    private TextAnalysisService textAnalysisService;

    @PostMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> analyzeText(
            @RequestParam String userId,
            @RequestParam String title,
            @RequestParam String content) {
        
        String response = textAnalysisService.analyzeText(userId, title, content);
        
        if (response.equals("Text analyzed successfully.")) {
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(value = "/documents/byUser", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDocumentsByUser(@RequestParam String identifier) {
        List<TextDocument> documents = textAnalysisService.getDocumentsByUserIdentifier(identifier);
        
        if (documents != null && !documents.isEmpty()) {
            return new ResponseEntity<>(documents, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("No documents found for this user.", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(value = "/documents", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "submittedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Page<TextDocument> documents = textAnalysisService.getAllDocuments(page, size, sortBy, direction);
        return new ResponseEntity<>(documents, HttpStatus.OK);
    }
}
