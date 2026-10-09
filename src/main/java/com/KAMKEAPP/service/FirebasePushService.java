package com.KAMKEAPP.service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MulticastMessage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FirebasePushService {
    private static final String APP_NAME = "kamke-push";

    private final String projectId;
    private final String credentialsPath;
    private FirebaseMessaging firebaseMessaging;

    public FirebasePushService(
            @Value("${firebase.project-id:}") String projectId,
            @Value("${firebase.credentials-path:}") String credentialsPath) {
        this.projectId = projectId;
        this.credentialsPath = credentialsPath;
    }

    public BatchResponse send(List<String> tokens, String title, String body) throws FirebaseMessagingException {
        MulticastMessage message = MulticastMessage.builder()
                .addAllTokens(tokens)
                .setNotification(com.google.firebase.messaging.Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .build();
        return getMessaging().sendEachForMulticast(message);
    }

    private FirebaseMessaging getMessaging() {
        if (this.firebaseMessaging != null) {
            return this.firebaseMessaging;
        }
        synchronized (this) {
            if (this.firebaseMessaging != null) {
                return this.firebaseMessaging;
            }
            if (this.credentialsPath == null || this.credentialsPath.trim().isEmpty()) {
                throw new IllegalStateException("Firebase push is not configured: set FIREBASE_CREDENTIALS_PATH.");
            }
            try (InputStream credentials = Files.newInputStream(Paths.get(this.credentialsPath))) {
                FirebaseApp app;
                try {
                    app = FirebaseApp.getInstance(APP_NAME);
                } catch (IllegalStateException notInitialized) {
                    FirebaseOptions.Builder options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(credentials));
                    if (this.projectId != null && !this.projectId.trim().isEmpty()) {
                        options.setProjectId(this.projectId);
                    }
                    app = FirebaseApp.initializeApp(options.build(), APP_NAME);
                }
                this.firebaseMessaging = FirebaseMessaging.getInstance(app);
                return this.firebaseMessaging;
            } catch (IOException e) {
                throw new IllegalStateException("Could not load Firebase credentials from FIREBASE_CREDENTIALS_PATH.", e);
            }
        }
    }
}
