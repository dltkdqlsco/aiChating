2# 작업 내용 요약

이 문서는 Gemini CLI와의 상호작용을 통해 수행된 작업 내용을 요약합니다.

## 1. 프로젝트 초기 이해 및 설정

*   `README.md` 파일을 읽고 프로젝트의 초기 목표(Spring Boot WebSocket 1:1 채팅 애플리케이션) 및 기술 스택을 이해했습니다.
*   사용자의 요청에 따라 Maven 대신 Gradle 빌드 시스템을 사용하기로 결정했습니다. (`build.gradle` 파일은 이미 필요한 `spring-boot-starter-websocket` 의존성을 포함하고 있었습니다.)

## 2. 핵심 채팅 기능 구현

*   **`WebSocketConfig.java` 생성**: WebSocket 엔드포인트(`/chat`)를 설정하고 모든 도메인에서의 접속을 허용하도록 구성했습니다.
    *   경로: `src/main/java/com/example/chat/config/WebSocketConfig.java`
*   **`ChatWebSocketHandler.java` 생성**: WebSocket 연결, 메시지 처리, 연결 종료를 담당하는 핸들러를 구현했습니다. 초기 버전은 모든 연결된 세션에 메시지를 브로드캐스트했습니다.
    *   경로: `src/main/java/com/example/chat/handler/ChatWebSocketHandler.java`
*   **`index.html` 생성**: WebSocket 클라이언트 역할을 하는 간단한 HTML 페이지를 생성하여 메시지를 보내고 받을 수 있도록 했습니다.
    *   경로: `src/main/resources/static/index.html`

## 3. 애플리케이션 진입점 변경

*   기존 `Demo1Application.java` 파일을 `com.example.chat` 패키지로 이동하고 `ChatApplication.java`로 이름을 변경했습니다. 이는 Spring Boot의 컴포넌트 스캔이 새로 추가된 채팅 관련 클래스들을 올바르게 인식하도록 하기 위함입니다.
    *   새 경로: `src/main/java/com/example/chat/ChatApplication.java`
*   기존 `Demo1Application.java` 파일과 해당 디렉토리(`com/example/demo`)를 삭제했습니다.

## 4. UI 업그레이드 (Tailwind CSS 적용)

*   `index.html` 파일에 Tailwind CSS를 통합하여 카카오톡과 유사한 현대적인 채팅 인터페이스로 UI를 업그레이드했습니다.
*   메시지 표시 영역, 입력 필드, 전송 버튼 등에 Tailwind 클래스를 적용하고, 메시지 유형(내 메시지/상대방 메시지)에 따라 다른 스타일을 적용하도록 JavaScript 로직을 수정했습니다.
*   스크롤 시 자동으로 최신 메시지로 이동하는 기능을 추가했습니다.

## 5. 채팅방 기능 구현

*   **`ChatWebSocketHandler.java` 수정**:
    *   단일 세션 맵 대신 `ConcurrentHashMap<String, ConcurrentHashMap<String, WebSocketSession>>`을 사용하여 여러 채팅방을 관리하도록 로직을 변경했습니다.
    *   WebSocket 연결 시 URI 쿼리 파라미터에서 `roomId`를 추출하도록 했습니다.
    *   메시지 전송 시 JSON 페이로드에서 `roomId`와 `messageContent`를 파싱하여 해당 방의 세션에만 메시지를 전송하도록 했습니다.
*   **`rooms.html` 생성**: 사용자가 미리 정의된 채팅방을 선택하거나 사용자 지정 방 ID를 입력하여 채팅방에 입장할 수 있는 페이지를 생성했습니다.
    *   경로: `src/main/resources/static/rooms.html`
*   **`index.html` 수정**:
    *   URL 쿼리 파라미터에서 `roomId`를 읽어 WebSocket 연결 시 사용하도록 했습니다. `roomId`가 없으면 `rooms.html`로 리디렉션됩니다.
    *   채팅방 헤더에 현재 `roomId`를 표시하도록 했습니다.
    *   메시지 전송 시 `roomId`와 메시지 내용을 포함하는 JSON 객체를 WebSocket으로 보내도록 했습니다.
    *   `rooms.html`로 돌아가는 링크를 추가했습니다.

## 6. 오류 수정

*   **`ChatWebSocketHandler.java`의 `NullPointerException` 수정**: `handleTextMessage` 메서드에서 JSON 페이로드의 `roomId` 또는 `message` 필드가 존재하지 않을 때 `NullPointerException`이 발생하는 문제를 해결하기 위해, `asText()` 호출 전에 `JsonNode`가 `null`인지 확인하는 로직을 추가했습니다.
*   **`ChatWebSocketHandler.java`의 Java 문자열 리터럴 이스케이프 오류 수정**: JSON 형식의 오류 메시지 문자열 내부에 있는 큰따옴표(`