package com.example.chat.handler;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    // 현재 연결된 세션들을 저장하는 맵
    private final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 연결이 성공하면 세션을 맵에 저장
        sessions.put(session.getId(), session);
        System.out.println("새로운 연결: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String senderId = session.getId();
        String payload = message.getPayload();
        System.out.println("메시지 수신: " + payload + " from " + senderId);

        // 모든 연결된 세션에 메시지 전송 (브로드캐스트)
        // 1:1 채팅을 구현하려면 payload에서 수신자 정보를 추출하여 해당 세션에만 전송
        for (WebSocketSession s : sessions.values()) {
            if (s.isOpen()) {
                s.sendMessage(new TextMessage(senderId + ": " + payload));
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 연결이 종료되면 세션 맵에서 제거
        sessions.remove(session.getId());
        System.out.println("연결 종료: " + session.getId());
    }
}