package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.model.DeviceToken;
import com.KAMKEAPP.model.Notification;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.DeviceTokenRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NotificationControllerTest {

    private MockMvc mockMvc;
    private NotificationRepository notificationRepository;
    private UserRepository userRepository;
    private DeviceTokenRepository deviceTokenRepository;

    @BeforeEach
    void setUp() throws Exception {
        notificationRepository = mock(NotificationRepository.class);
        userRepository = mock(UserRepository.class);
        deviceTokenRepository = mock(DeviceTokenRepository.class);

        NotificationController controller = new NotificationController();
        injectField(controller, "notificationRepository", notificationRepository);
        injectField(controller, "userRepository", userRepository);
        injectField(controller, "deviceTokenRepository", deviceTokenRepository);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    @DisplayName("GET /api/notifications returns user's notifications")
    void testGetMyNotifications() throws Exception {
        User user = new User();
        user.setId(10L);
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));

        Notification n = new Notification();
        n.setId(1L);
        n.setUserId(10L);
        n.setTitle("Welcome");
        n.setMessage("Welcome to Kamke App");
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(10L))
                .thenReturn(Collections.singletonList(n));

        mockMvc.perform(get("/api/notifications").param("userId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].title").value("Welcome"));
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read marks notification as read")
    void testPatchMarkAsRead() throws Exception {
        Notification n = new Notification();
        n.setId(5L);
        n.setRead(false);
        when(notificationRepository.findById(5L)).thenReturn(Optional.of(n));

        mockMvc.perform(patch("/api/notifications/5/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Notification marked as read"));

        verify(notificationRepository).save(n);
        org.junit.jupiter.api.Assertions.assertTrue(n.isRead());
    }

    @Test
    @DisplayName("POST /api/device-token registers new token successfully")
    void testRegisterDeviceToken() throws Exception {
        when(deviceTokenRepository.findByToken("fcm_tok_123")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/device-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":10,\"token\":\"fcm_tok_123\",\"deviceType\":\"ANDROID\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Device token registered successfully"));

        verify(deviceTokenRepository).save(any(DeviceToken.class));
    }
}
