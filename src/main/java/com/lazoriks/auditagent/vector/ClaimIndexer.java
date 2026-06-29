package com.lazoriks.auditagent.vector;

import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Phase 2 - semantic duplicate detection.
 * Each processed claim is embedded and stored in pgvector. A new claim is matched
 * against history by meaning (e.g. "Uber to airport" ~ "Taxi - airport transfer"),
 * which exact string matching would miss.
 */
@Component
public class ClaimIndexer {

    private final VectorStore vectorStore;

    public ClaimIndexer(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /** Store a claim so future claims can be compared against it. */
    public void index(ExpenseClaim claim) {
        Document doc = new Document(
                claim.claimId(),
                "%s | %s | %.2f %s".formatted(
                        claim.description(), claim.category(), claim.amount(), claim.currency()),
                Map.of(
                        "claimId", claim.claimId(),
                        "employeeId", claim.employeeId(),
                        "category", claim.category(),
                        "amount", claim.amount()
                ));
        vectorStore.add(List.of(doc));
    }

    /** Return claimIds of semantically similar prior claims by the same employee. */
    public List<String> findSimilar(ExpenseClaim claim, int topK, double threshold) {
        String query = "%s | %s | %.2f %s".formatted(
                claim.description(), claim.category(), claim.amount(), claim.currency());
        return vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(query)
                                .topK(topK)
                                .similarityThreshold(threshold)
                                .filterExpression("employeeId == '" + claim.employeeId().replace("'", "''") + "'")
                                .build())
                .stream()
                .map(d -> String.valueOf(d.getMetadata().get("claimId")))
                .filter(id -> !id.equals(claim.claimId()))   // don't match itself
                .toList();
    }
}
