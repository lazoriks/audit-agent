package com.lazoriks.auditagent.vector;

import com.lazoriks.auditagent.data.AuditDataStore;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the historical claims into pgvector at startup so duplicate detection
 * has something to match against in a fresh environment.
 *
 * Idempotent: skips a claim if its claimId already exists in the vector store,
 * so restarts do not create duplicate embeddings.
 */
@Component
public class SeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedRunner.class);
    private final AuditDataStore store;
    private final ClaimIndexer indexer;
    private final VectorStore vectorStore;

    public SeedRunner(AuditDataStore store, ClaimIndexer indexer, VectorStore vectorStore) {
        this.store = store;
        this.indexer = indexer;
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<ExpenseClaim> claims = store.historicalClaims();
        int seeded = 0;
        for (ExpenseClaim claim : claims) {
            // Check whether this claimId is already present to avoid duplicate embeddings on restart.
            boolean alreadyIndexed = !vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(claim.claimId())
                            .topK(1)
                            .filterExpression("claimId == '" + claim.claimId().replace("'", "''") + "'")
                            .build()
            ).isEmpty();

            if (!alreadyIndexed) {
                indexer.index(claim);
                seeded++;
            }
        }
        log.info("Seeded {}/{} historical claims into the vector store ({} already present).",
                seeded, claims.size(), claims.size() - seeded);
    }
}
