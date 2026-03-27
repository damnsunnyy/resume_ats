package com.ats.ats.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

@Service
public class DriveService {

    private static final String FOLDER_ID = "1CUZ0zLfIG9hjZYdbah94SfyJV00lcaTX";
    
    private Drive driveService;

    public DriveService() {
        initDriveService();
    }

    private void initDriveService() {
        try {
            // Load service account from external JSON file (gitignored - create src/main/resources/google-credentials.json)
            InputStream serviceAccountStream = getClass().getResourceAsStream("/google-credentials.json");
            if (serviceAccountStream == null) {
                throw new IOException("google-credentials.json not found in src/main/resources/ (classpath). Create it with your Google service account JSON.");
            }
            
            GoogleCredential credential = GoogleCredential.fromStream(serviceAccountStream)
                    .createScoped(Collections.singleton(DriveScopes.DRIVE_FILE));

            driveService = new Drive.Builder(
                    new com.google.api.client.http.javanet.NetHttpTransport(),
                    JacksonFactory.getDefaultInstance(),
                    credential)
                    .setApplicationName("ATS Resume System")
                    .build();

        } catch (IOException e) {
            System.err.println("Error initializing Google Drive service: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String uploadFile(MultipartFile multipartFile) {
        try {
            if (driveService == null) {
                initDriveService();
            }
            
            if (driveService == null) {
                System.err.println("Drive service failed to initialize - check google-credentials.json");
                return "Error: Drive service not initialized - check service account credentials";
            }

            // Create temporary file from MultipartFile
            Path tempFile = Files.createTempFile("resume_", "_" + multipartFile.getOriginalFilename());
            Files.write(tempFile, multipartFile.getBytes());

            java.io.File fileToUpload = tempFile.toFile();

            // Set metadata
            File fileMetadata = new File();
            fileMetadata.setName(multipartFile.getOriginalFilename());
            fileMetadata.setParents(Collections.singletonList(FOLDER_ID));

            // Upload file
            InputStreamContent mediaContent = new InputStreamContent(
                    multipartFile.getContentType(),
                    new ByteArrayInputStream(multipartFile.getBytes())
            );

            File uploadedFile = driveService.files().create(fileMetadata, mediaContent)
                    .setFields("id, webViewLink")
                    .execute();

            // Clean up temp file
            Files.delete(tempFile);

            // Return the web view link
            String webLink = uploadedFile.getWebViewLink();
            System.out.println("File uploaded successfully! Link: " + webLink);
            return webLink;

        } catch (IOException e) {
            System.err.println("Error uploading file to Google Drive: " + e.getMessage());
            e.printStackTrace();
            return "Error uploading to Drive: " + e.getMessage();
        } catch (Exception e) {
            System.err.println("Unexpected error uploading file: " + e.getMessage());
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
}
