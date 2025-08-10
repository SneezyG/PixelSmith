package com.example.imageprocessor.controller;

import com.example.imageprocessor.service.ImageProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/jobs")
public class ImageProcessingController {

    private final ImageProcessingService imageProcessingService;

    @Autowired
    public ImageProcessingController(ImageProcessingService imageProcessingService) {
        this.imageProcessingService = imageProcessingService;
    }

    /**
     * Submit a new image processing job with a list of image URLs.
     * Request example JSON:
     * {
     *    "imageUrls": ["http://example.com/image1.jpg", "http://example.com/image2.jpg"]
     * }
     * Response: {"jobId": "some-uuid-string"}
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> submitJob(@RequestBody Map<String, List<String>> request) {
        List<String> imageUrls = request.get("imageUrls");
        if (imageUrls == null || imageUrls.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "imageUrls list must not be empty"));
        }

        String jobId = imageProcessingService.submitJob(imageUrls);
        return ResponseEntity.ok(Map.of("jobId", jobId));
    }

    /**
     * Get job status by job ID.
     * Response example: {"status": "IN_PROGRESS"}
     */
    @GetMapping("/{jobId}")
    public ResponseEntity<Map<String, String>> getJobStatus(@PathVariable String jobId) {
        String status = imageProcessingService.getJobStatus(jobId);
        if (status.equals("NOT_FOUND")) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("status", status));
    }
}
