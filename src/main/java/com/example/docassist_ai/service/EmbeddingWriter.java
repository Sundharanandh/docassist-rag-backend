package com.example.docassist_ai.service;

import com.google.genai.errors.ApiException;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class EmbeddingWriter {

    private final VectorStore vectorStore;

    private final Semaphore semaphore = new Semaphore(1);

    private final AtomicLong resumeAt = new AtomicLong(0);

    private static final int BATCH_SIZE = 5;

    private static final long COOLDOWN = 60_000;

    public EmbeddingWriter(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void add(List<Document> chunks) {

        if (!semaphore.tryAcquire()) {
            throw new UploadBusyException();
        }

        try {

            // Check whether cooldown is active
            if (System.currentTimeMillis() < resumeAt.get()) {
                throw new UploadBusyException();
            }

            // Process chunks in batches
            for (int i = 0; i < chunks.size(); i += BATCH_SIZE) {

                int end = Math.min(i + BATCH_SIZE, chunks.size());

                List<Document> batch = chunks.subList(i, end);

                vectorStore.add(batch);
            }

        } catch (RuntimeException ex) {

            Throwable cause = ex;

            while (cause != null) {

                if (cause instanceof ApiException apiException && apiException.code() == 429) {

                    resumeAt.set(System.currentTimeMillis() + COOLDOWN);

                    throw apiException;
                }

                cause = cause.getCause();
            }

            throw ex;

        } finally {

            semaphore.release();
        }
    }

    public static class UploadBusyException extends RuntimeException {

        public UploadBusyException() {
            super("Upload temporarily unavailable");
        }
    }
}