챗봇 프로젝트 README.md
Simple 1:1 WebSocket Chat Application
이 프로젝트는 Spring Boot와 WebSocket을 사용하여 간단한 1:1 실시간 채팅 기능을 구현합니다. 로그인 및 인증 기능 없이, 순수하게 메시지 통신 로직에 집중합니다.

🚀 기술 스택
백엔드: Java 17+, Spring Boot 3.2.x

실시간 통신: WebSocket

빌드 도구: gradle

프론트엔드: HTML, JavaScript (웹소켓 클라이언트)

🔧 빌드 및 실행 방법
1. 프로젝트 다운로드
   Bash

git clone [프로젝트_레포지토리_URL]
cd [프로젝트_디렉토리]
2. 의존성 추가
   pom.xml 파일에 아래 의존성을 추가하여 웹소켓 기능을 활성화합니다.

XML

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-websocket</artifactId>
    </dependency>
</dependencies>
3. 프로젝트 구조
아래와 같은 디렉토리 구조로 파일을 생성합니다.

src
├── main
│   ├── java
│   │   └── com
│   │       └── example
│   │           └── chat
│   │               ├── config
│   │               │   └── WebSocketConfig.java
│   │               └── handler
│   │                   └── ChatWebSocketHandler.java
│   └── resources
│       └── static
│           └── index.html
4. 핵심 코드 작성
   src/main/java/com/example/chat/config/WebSocketConfig.java
   Java

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.example.chat.handler.ChatWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new ChatWebSocketHandler(), "/chat")
                .setAllowedOrigins("*"); // 모든 도메인에서 접속 허용
    }
}
src/main/java/com/example/chat/handler/ChatWebSocketHandler.java
Java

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
src/main/resources/static/index.html
HTML

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>Simple 1:1 Chat</title>
</head>
<body>
    <h2>WebSocket 채팅 테스트</h2>
    <div id="messages"></div>
    <input type="text" id="messageInput" placeholder="메시지 입력">
    <button onclick="sendMessage()">보내기</button>

    <script>
        // WebSocket 서버 주소 (기본 포트 8080)
        const ws = new WebSocket("ws://localhost:8080/chat");
        const messagesDiv = document.getElementById('messages');
        const messageInput = document.getElementById('messageInput');

        ws.onopen = () => {
            console.log("웹소켓 연결 성공!");
            messagesDiv.innerHTML += '<p style="color: green;"><b>연결 성공! 채팅을 시작하세요.</b></p>';
        };

        ws.onmessage = (event) => {
            messagesDiv.innerHTML += '<p>' + event.data + '</p>';
        };

        ws.onclose = () => {
            messagesDiv.innerHTML += '<p style="color: red;"><b>연결 종료.</b></p>';
        };

        function sendMessage() {
            if (messageInput.value) {
                ws.send(messageInput.value);
                messageInput.value = '';
            }
        }

        // Enter 키를 눌렀을 때 메시지 전송
        messageInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                sendMessage();
            }
        });
    </script>
</body>
</html>
5. 애플리케이션 실행
Spring Boot 애플리케이션을 실행합니다. IDE에서 직접 실행하거나, 터미널에서 아래 명령어를 사용합니다.

Bash

mvn spring-boot:run
💡 사용 방법
애플리케이션을 실행합니다.

브라우저에서 http://localhost:8080에 접속합니다.

두 개의 탭 또는 다른 브라우저 창을 열어 채팅을 테스트합니다. 한쪽에서 메시지를 보내면 다른 쪽에서 즉시 수신되는 것을 확인할 수 있습니다.

📌 1:1 채팅 로직 확장하기
현재 코드는 모든 클라이언트에게 메시지를 보내는 브로드캐스트 방식입니다. 진정한 1:1 채팅을 구현하려면, 메시지 페이로드에 수신자 정보를 포함시키고, ChatWebSocketHandler에서 해당 수신자의 WebSocketSession을 찾아 메시지를 전송하도록 로직을 수정해야 합니다. 예를 들어, 메시지를 JSON 형식으로 보내고 파싱하는 방법이 있습니다.






