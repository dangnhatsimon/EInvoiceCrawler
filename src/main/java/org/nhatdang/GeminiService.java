package org.nhatdang;

import com.google.genai.Client;
import com.google.genai.types.Blob;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.google.genai.types.GenerateContentResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

public class GeminiService {
    private final Client client;
    private static final Logger logger = LogManager.getLogger(GeminiService.class);

    public GeminiService(String apiKey) {
        this.client = Client.builder().apiKey(apiKey).build();
    }

    public Part TextBuilder(String textPrompt) throws IOException {
        try {
            logger.info("Build text part for prompt of length: {}", textPrompt != null ? textPrompt.length() : 0);
            return Part.builder().text(textPrompt).build();
        } catch (Exception e) {
            logger.error("Error building text part", e);
            throw new IOException("Failed to build text part", e);
        }

    }

    public Part BytesBuilder(byte[] bytesPrompt, String mimeType) throws IOException {
        try {
            logger.info("Build bytes part for data of length: {}", bytesPrompt != null ? bytesPrompt.length : 0);
            return Part.builder()
                    .inlineData(Blob.builder()
                            .mimeType(mimeType)
                            .data(bytesPrompt)
                            .build())
                    .build();
        } catch (Exception e) {
            logger.error("Error building bytes part", e);
            throw new IOException("Failed to build bytes part", e);
        }

    }

    public String GetResult(String model, List<Part> parts) {
        try
        {
            Content content = Content.builder()
                    .parts(parts)
                    .role("user")
                    .build();
            GenerateContentResponse response = this.client.models.generateContent(
                    model,
                    content,
                    null
            );
            if (response.text() != null && !response.text().isEmpty()) {
                return response.text();
            } else {
                logger.warn("Model returned an empty or null text response.");
                return null;
            }
        } catch (Exception e) {
            // Catch the exception and return a readable error message
            logger.error("Error while generating the content", e);
            throw new RuntimeException("Failed to generate content from Gemini API", e);
        }
    }
}
