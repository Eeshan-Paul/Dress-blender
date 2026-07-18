package com.tryon.component;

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

/**
 * Component — GoogleDriveComponent
 *
 * Wraps all Google Drive API calls.
 * Renamed from {@code GoogleDriveService} to align with ACBDA naming.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleDriveComponent {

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
                .setApplicationName("DressBlenderApp")
                .build();
    }

    public String createAppFolder(String email, String folderName) throws Exception {
        Drive drive = getDriveClient(email);
        File folderMetadata = new File()
                .setName(folderName)
                .setMimeType("application/vnd.google-apps.folder");
        return drive.files().create(folderMetadata).setFields("id").execute().getId();
    }

    public String uploadFile(String email, byte[] fileBytes, String filename,
            String mimeType, String folderId) throws Exception {
        Drive drive = getDriveClient(email);
        File fileMetadata = new File().setName(filename);
        if (folderId != null) {
            fileMetadata.setParents(Collections.singletonList(folderId));
        }
        InputStreamContent mediaContent = new InputStreamContent(mimeType, new ByteArrayInputStream(fileBytes));
        return drive.files().create(fileMetadata, mediaContent)
                .setFields("id")
                .execute()
                .getId();
    }

    public String makePublic(String email, String fileId) throws Exception {
        Drive drive = getDriveClient(email);
        Permission permission = new Permission().setType("anyone").setRole("reader");
        drive.permissions().create(fileId, permission).execute();
        return "https://drive.google.com/uc?export=download&id=" + fileId;
    }

    public byte[] downloadFile(String email, String fileId) throws Exception {
        Drive drive = getDriveClient(email);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        drive.files().get(fileId).executeMediaAndDownloadTo(baos);
        return baos.toByteArray();
    }

    /** Null-safe download, returns {@code null} on failure. */
    public byte[] downloadFileSafe(String email, String fileId) {
        try {
            return downloadFile(email, fileId);
        } catch (Exception e) {
            log.error("Failed to download file {} from Drive", fileId, e);
            return null;
        }
    }
}
