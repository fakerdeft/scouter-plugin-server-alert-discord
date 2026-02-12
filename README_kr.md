[English](README.md) | [한국어](README_kr.md)

# Scouter Plugin Server Alert - Discord

[Scouter APM](https://github.com/scouter-project/scouter) 서버 플러그인으로, 알림을 Discord 웹훅을 통해 전송합니다.

[scouter-plugin-server-null](https://github.com/scouter-project/scouter-plugin-server-null)을 기반으로 제작되었습니다.

## 기능

- **서버 알림** - Scouter 서버 알림을 색상별 Discord Embed로 전송
  - CPU 사용률 (Warning / Fatal)
  - 메모리 사용률 (Warning / Fatal)
  - 디스크 사용률 (Warning / Fatal)
  - 에이전트 연결 / 해제 / 재연결
  - Scouter가 생성하는 기타 모든 알림
- **느린 API 감지** - XLog를 모니터링하여 API 응답 시간이 설정된 임계값을 초과하면 알림 전송

## 설치

1. 플러그인 빌드:
   ```bash
   ./gradlew build
   ```

2. 빌드된 JAR 파일을 Scouter 서버 플러그인 디렉토리에 복사:
   ```bash
   cp build/libs/scouter-plugin-server-alert-discord.jar /path/to/scouter-server/lib/
   ```

3. Scouter 서버의 `scouter.conf`에 다음 속성을 추가합니다:
   ```properties
   # (필수) Discord 웹훅 URL
   ext_plugin_discord_webhook_url=https://discord.com/api/webhooks/your-webhook-url

   # (선택) 타임스탬프 시간대 (기본값: UTC, 한국 시간: Asia/Seoul)
   ext_plugin_discord_timezone=UTC

   # (선택) XLog를 통한 느린 API 감지 활성화 (기본값: false)
   ext_plugin_discord_xlog_enabled=false

   # (선택) 느린 API 알림 응답 시간 임계값 (ms) (기본값: 2000)
   ext_plugin_discord_xlog_elapsed_threshold=2000
   ```

4. Scouter 서버를 재시작합니다.

## 알림 예시

### 서버 알림
Scouter가 서버 알림(CPU, Memory, GC 등)을 감지했을 때 발생합니다.

| 필드    | 설명                       |
|---------|----------------------------|
| Time    | 알림 발생 시각             |
| Level   | Info / Warn / Error / Fatal |
| Agent   | Scouter 에이전트 이름      |
| Title   | 알림 제목                  |
| Message | 알림 상세 메시지           |

### 느린 API 알림
API 응답 시간이 설정된 임계값을 초과했을 때 발생합니다.

| 필드    | 설명                       |
|---------|----------------------------|
| Time    | 감지 시각                  |
| Agent   | Scouter 에이전트 이름      |
| API     | HTTP 메서드 + 엔드포인트   |
| Elapsed | 응답 시간 (ms)             |

## 요구 사항

- Scouter Server 1.8.x+
- Java 8+

## 라이선스

이 프로젝트는 [Apache License 2.0](LICENSE)에 따라 라이선스가 부여됩니다.

[Scouter APM](https://github.com/scouter-project/scouter) 및 [scouter-plugin-server-null](https://github.com/scouter-project/scouter-plugin-server-null)을 기반으로 제작되었습니다.
