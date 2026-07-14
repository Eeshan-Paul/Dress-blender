package com.tryon.service;

import com.google.api.client.auth.oauth2.BearerToken;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.Permission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleDriveService {

    private final OAuth2AuthorizedClientService authorizedClientService;

    private Drive getDriveClient(String email) throws Exception {
        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient("google", email);
        if (client == null || client.getAccessToken() == null) {
            throw new RuntimeException("Google Drive access token not found for user: " + email);
        }

        OAuth2AccessToken accessToken = client.getAccessToken();
        Credential credential = new Credential(BearerToken.authorizationHeaderAccessMethod())
                .setAccessToken(accessToken.getTokenValue());

        return new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("VirtualTryOnApp")
                .build();
    }

    public String createAppFolder(String email, String folderName) throws Exception {
        Drive drive = getDriveClient(email);
        File folderMetadata = new File()
                .setName(folderName)
                .setMimeType("application/vnd.google-apps.folder");

        File folder = drive.files().create(folderMetadata)
                .setFields("id")
                .execute();
        
        return folder.getId();
    }

    public String uploadFile(String email, byte[] fileBytes, String filename, String mimeType, String folderId) throws Exception {
        Drive drive = getDriveClient(email);

        File fileMetadata = new File();
        fileMetadata.setName(filename);
        if (folderId != null) {
            fileMetadata.setParents(Collections.singletonList(folderId));
        }

        InputStreamContent mediaContent = new InputStreamContent(
                mimeType,
                new ByteArrayInputStream(fileBytes)
        );

        File uploadedFile = drive.files().create(fileMetadata, mediaContent)
                .setFields("id, webViewLink, webContentLink")
                .execute();

        return uploadedFile.getId();
    }

    public String makePublic(String email, String fileId) throws Exception {
        Drive drive = getDriveClient(email);
        Permission permission = new Permission()
                .setType("anyone")
                .setRole("reader");
        drive.permissions().create(fileId, permission).execute();
        
        return "https://drive.google.com/uc?export=download&id=" + fileId;
    }

    public byte[] downloadFile(String email, String fileId) throws Exception {
        Drive drive = getDriveClient(email);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        drive.files().get(fileId).executeMediaAndDownloadTo(baos);
        return baos.toByteArray();
    }
    
    // Admin/Service account version if needed, but here we assume user's drive
    public byte[] downloadFileById(String email, String fileId) {
         try {
             return downloadFile(email, fileId);
         } catch (Exception e) {
             log.error("Failed to download file from drive: " + fileId, e);
             return null;
         }
    }
}
