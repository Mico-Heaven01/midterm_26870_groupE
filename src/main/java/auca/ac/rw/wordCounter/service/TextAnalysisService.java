package auca.ac.rw.wordCounter.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import auca.ac.rw.wordCounter.domain.AnalysisResult;
import auca.ac.rw.wordCounter.domain.TextDocument;
import auca.ac.rw.wordCounter.domain.User;
import auca.ac.rw.wordCounter.domain.Word;
import auca.ac.rw.wordCounter.domain.WordFrequency;
import auca.ac.rw.wordCounter.repository.AnalysisResultRepository;
import auca.ac.rw.wordCounter.repository.TextDocumentRepository;
import auca.ac.rw.wordCounter.repository.UserRepository;
import auca.ac.rw.wordCounter.repository.WordFrequencyRepository;
import auca.ac.rw.wordCounter.repository.WordRepository;
import jakarta.transaction.Transactional;

@Service
public class TextAnalysisService {
    
    @Autowired
    private TextDocumentRepository textDocumentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AnalysisResultRepository analysisResultRepository;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private WordFrequencyRepository wordFrequencyRepository;

    @Transactional
    public String analyzeText(String userId, String title, String content) {
        
        User user = userRepository.findById(UUID.fromString(userId)).orElse(null);
        if (user == null) {
            return "User not found.";
        }

        TextDocument textDocument = new TextDocument();
        textDocument.setTitle(title);
        textDocument.setContent(content);
        textDocument.setUser(user);
        textDocument.setSubmittedAt(LocalDateTime.now());
        textDocumentRepository.save(textDocument);

        AnalysisResult analysisResult = new AnalysisResult();
        analysisResult.setTextDocument(textDocument);
        analysisResult.setWordCount(countWords(content));
        analysisResult.setCharacterCount(content.length());
        analysisResult.setSentenceCount(countSentences(content));
        analysisResult.setParagraphCount(countParagraphs(content));
        analysisResult.setAnalysisDate(LocalDateTime.now());
        analysisResultRepository.save(analysisResult);

        Map<String, Integer> wordFrequencyMap = calculateWordFrequency(content);
        for (Map.Entry<String, Integer> entry : wordFrequencyMap.entrySet()) {
            String wordText = entry.getKey();
            Integer count = entry.getValue();

            Word word = wordRepository.findByWordText(wordText).orElse(null);
            if (word == null) {
                word = new Word();
                word.setWordText(wordText);
                wordRepository.save(word);
            }

            WordFrequency wordFrequency = new WordFrequency();
            wordFrequency.setTextDocument(textDocument);
            wordFrequency.setWord(word);
            wordFrequency.setFrequencyCount(count);
            wordFrequencyRepository.save(wordFrequency);
        }

        return "Text analyzed successfully.";
    }

    private Integer countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    private Integer countSentences(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return text.split("[.!?]+").length;
    }

    private Integer countParagraphs(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return text.split("\\n\\n+").length;
    }

    private Map<String, Integer> calculateWordFrequency(String text) {
        Map<String, Integer> frequencyMap = new HashMap<>();
        if (text == null || text.trim().isEmpty()) {
            return frequencyMap;
        }

        // Use Locale.ROOT for locale-independent processing
        String[] words = text.toLowerCase(Locale.ROOT).replaceAll("[^a-zA-Z\\s]", "").split("\\s+");
        for (String word : words) {
            if (!word.isEmpty()) {
                frequencyMap.put(word, frequencyMap.getOrDefault(word, 0) + 1);
            }
        }
        return frequencyMap;
    }

    public List<TextDocument> getDocumentsByUserIdentifier(String identifier) {
        return textDocumentRepository.findByUser_EmailOrUser_Name(identifier, identifier);
    }

    public Page<TextDocument> getAllDocuments(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return textDocumentRepository.findAll(pageable);
    }
}
