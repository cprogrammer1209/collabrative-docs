package com.collaborativeeditor.collaboration.service;

import com.collaborativeeditor.collaboration.dto.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CollaborationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String SESSION_KEY_PREFIX = "collaboration:session:";
    private static final String USER_PRESENCE_KEY_PREFIX = "collaboration:presence:";
    private static final String OPERATION_CHANNEL_PREFIX = "collaboration:ops:";

    public void processDocumentOperation(DocumentOperation operation) {
        log.info("Processing document operation for document: {} by user: {}", 
                operation.getDocumentId(), operation.getUserId());
        
        // Set timestamp
        operation.setTimestamp(System.currentTimeMillis());
        
        // Update session activity
        updateSessionActivity(operation.getDocumentId(), operation.getUserId());
        
        // Broadcast operation to all users in the document
        String destination = "/topic/document/" + operation.getDocumentId() + "/operations";
        messagingTemplate.convertAndSend(destination, operation);
        
        // Publish to Redis for horizontal scaling
        publishToRedis(OPERATION_CHANNEL_PREFIX + operation.getDocumentId(), operation);
        
        log.info("Document operation broadcasted for document: {}", operation.getDocumentId());
    }

    public void processCursorUpdate(CursorPositionUpdate cursorUpdate) {
        log.debug("Processing cursor update for document: {} by user: {}", 
                cursorUpdate.getDocumentId(), cursorUpdate.getUserId());
        
        // Set timestamp
        cursorUpdate.setTimestamp(System.currentTimeMillis());
        
        // Broadcast cursor position to all users except sender
        String destination = "/topic/document/" + cursorUpdate.getDocumentId() + "/cursors";
        messagingTemplate.convertAndSend(destination, cursorUpdate);
        
        // Update user presence
        updateUserPresence(cursorUpdate.getDocumentId(), cursorUpdate.getUserId(), 
                UserPresenceEvent.PresenceStatus.TYPING);
    }

    public void processUserJoin(Long documentId, Long userId, String username) {
        log.info("User {} joining document: {}", userId, documentId);
        
        // Add user to session
        addUserToSession(documentId, userId);
        
        // Create and broadcast presence event
        UserPresenceEvent presenceEvent = new UserPresenceEvent();
        presenceEvent.setDocumentId(documentId);
        presenceEvent.setUserId(userId);
        presenceEvent.setUsername(username);
        presenceEvent.setStatus(UserPresenceEvent.PresenceStatus.JOINED);
        presenceEvent.setColor(generateUserColor(userId));
        presenceEvent.setTimestamp(System.currentTimeMillis());
        
        String destination = "/topic/document/" + documentId + "/presence";
        messagingTemplate.convertAndSend(destination, presenceEvent);
        
        // Update user presence in Redis
        updateUserPresence(documentId, userId, UserPresenceEvent.PresenceStatus.JOINED);
        
        log.info("User {} successfully joined document: {}", userId, documentId);
    }

    public void processUserLeave(Long documentId, Long userId, String username) {
        log.info("User {} leaving document: {}", userId, documentId);
        
        // Remove user from session
        removeUserFromSession(documentId, userId);
        
        // Create and broadcast presence event
        UserPresenceEvent presenceEvent = new UserPresenceEvent();
        presenceEvent.setDocumentId(documentId);
        presenceEvent.setUserId(userId);
        presenceEvent.setUsername(username);
        presenceEvent.setStatus(UserPresenceEvent.PresenceStatus.LEFT);
        presenceEvent.setTimestamp(System.currentTimeMillis());
        
        String destination = "/topic/document/" + documentId + "/presence";
        messagingTemplate.convertAndSend(destination, presenceEvent);
        
        // Remove user presence from Redis
        removeUserPresence(documentId, userId);
        
        log.info("User {} successfully left document: {}", userId, documentId);
    }

    public CollaborationSession getSession(Long documentId) {
        String sessionKey = SESSION_KEY_PREFIX + documentId;
        CollaborationSession session = (CollaborationSession) redisTemplate.opsForValue().get(sessionKey);
        
        if (session == null) {
            session = new CollaborationSession();
            session.setDocumentId(documentId);
            session.setActiveUsers(new HashSet<>());
            session.setLastActivity(LocalDateTime.now());
            session.setCurrentVersion("1.0.0");
            session.setOperationCount(0);
        }
        
        return session;
    }

    public Set<Long> getActiveUsers(Long documentId) {
        CollaborationSession session = getSession(documentId);
        return session.getActiveUsers();
    }

    private void updateSessionActivity(Long documentId, Long userId) {
        String sessionKey = SESSION_KEY_PREFIX + documentId;
        CollaborationSession session = getSession(documentId);
        
        session.getActiveUsers().add(userId);
        session.setLastActivity(LocalDateTime.now());
        session.setOperationCount(session.getOperationCount() + 1);
        
        // Store session in Redis with expiration
        redisTemplate.opsForValue().set(sessionKey, session, 24, TimeUnit.HOURS);
    }

    private void addUserToSession(Long documentId, Long userId) {
        String sessionKey = SESSION_KEY_PREFIX + documentId;
        CollaborationSession session = getSession(documentId);
        
        session.getActiveUsers().add(userId);
        session.setLastActivity(LocalDateTime.now());
        
        redisTemplate.opsForValue().set(sessionKey, session, 24, TimeUnit.HOURS);
    }

    private void removeUserFromSession(Long documentId, Long userId) {
        String sessionKey = SESSION_KEY_PREFIX + documentId;
        CollaborationSession session = getSession(documentId);
        
        session.getActiveUsers().remove(userId);
        session.setLastActivity(LocalDateTime.now());
        
        if (session.getActiveUsers().isEmpty()) {
            // Remove session if no active users
            redisTemplate.delete(sessionKey);
        } else {
            redisTemplate.opsForValue().set(sessionKey, session, 24, TimeUnit.HOURS);
        }
    }

    private void updateUserPresence(Long documentId, Long userId, UserPresenceEvent.PresenceStatus status) {
        String presenceKey = USER_PRESENCE_KEY_PREFIX + documentId + ":" + userId;
        redisTemplate.opsForValue().set(presenceKey, status.name(), 5, TimeUnit.MINUTES);
    }

    private void removeUserPresence(Long documentId, Long userId) {
        String presenceKey = USER_PRESENCE_KEY_PREFIX + documentId + ":" + userId;
        redisTemplate.delete(presenceKey);
    }

    private void publishToRedis(String channel, Object message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            redisTemplate.convertAndSend(channel, jsonMessage);
        } catch (JsonProcessingException e) {
            log.error("Error serializing message for Redis: {}", e.getMessage());
        }
    }

    private String generateUserColor(Long userId) {
        // Generate a consistent color based on user ID
        String[] colors = {"#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F"};
        return colors[(int) (userId % colors.length)];
    }
}
