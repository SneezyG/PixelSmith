package com.example.imageprocessor.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;

@Service
public class ImageProcessingService {

    // Thread-safe map to track job status by jobId
    private final Map<String, String> jobStatus = new ConcurrentHashMap<>();

    // Thread pool with fixed 5 threads to process images concurrently
    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    /**
     * Submit a new job with a list of image URLs.
     * Returns a generated job ID.
     */
    public String submitJob(List<String> imageUrls) {
        String jobId = UUID.randomUUID().toString();
        jobStatus.put(jobId, "PENDING");

        // Submit job for asynchronous processing
        executor.submit(() -> {
            jobStatus.put(jobId, "IN_PROGRESS");
            try {
                // Process images in parallel using parallelStream
                imageUrls.parallelStream().forEach(this::processImage);

                jobStatus.put(jobId, "COMPLETED");
            } catch (Exception e) {
                jobStatus.put(jobId, "FAILED");
            }
        });

        return jobId;
    }

    /**
     * Simulate processing an image from URL.
     */
    private void processImage(String url) {
        try {
            System.out.println("Processing image: " + url + " on thread " + Thread.currentThread().getName());
            // Simulate time-consuming work
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Return current status of job.
     */
    public String getJobStatus(String jobId) {
        return jobStatus.getOrDefault(jobId, "NOT_FOUND");
    }
}
