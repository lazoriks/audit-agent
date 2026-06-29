package com.lazoriks.auditagent.vector;

import com.lazoriks.auditagent.data.AuditDataStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

/**
 * Seeds the historical claims into pgvector at startup so duplicate detection
 * has something to match against in a fresh environment.
 */
@Component
public class SeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedRunner.class);
    private final AuditDataStore store;
    private final ClaimIndexer indexer;

    public SeedRunner(AuditDataStore store, ClaimIndexer indexer) {
        this.store = store;
        this.indexer = indexer;
    }

    @Override
    public void run(ApplicationArguments args) {
        store.historicalClaims().forEach(indexer::index);
        log.info("Seeded {} historical claims into the vector store.", store.historicalClaims().size());
    }
}
