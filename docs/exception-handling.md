# Spring Boot 실습 프로젝트의 예외 처리

`BusinessException`의 `message`는 서비스에서 발생한 실패를 설명한다. `ErrorObject`의 `message`는 클라이언트에게 전달할 문구다. 현재는 `DefaultExceptionAdvice`가 예외의 문구를 그대로 응답에 담는다.

## 1. 학생 조회 실패가 HTTP 응답이 되는 과정

`GET /api/students/42` 요청에서 ID가 `42`인 학생이 없다면, `StudentService.getStudentById()`가 `BusinessException`을 던진다. `ErrorCode.RESOURCE_NOT_FOUND`의 템플릿 `%s not found with %s: %s`에 `student`, `id`, `42`를 넣어 예외 메시지를 만든다. [StudentController.java](../src/main/java/com/inspirecamp7/myspringbootproject4/controller/StudentController.java#L24), [StudentService.java](../src/main/java/com/inspirecamp7/myspringbootproject4/service/StudentService.java#L44), [ErrorCode.java](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/ErrorCode.java#L11)

```mermaid
sequenceDiagram
    actor Client as 클라이언트
    participant MVC as Spring MVC
    participant Controller as StudentController
    participant Service as StudentService
    participant Advice as DefaultExceptionAdvice
    Client->>MVC: GET /api/students/42
    MVC->>Controller: getStudentById(42)
    Controller->>Service: getStudentById(42)
    Service-->>Controller: BusinessException 발생
    Controller-->>MVC: 예외 전파
    MVC->>Advice: BusinessException 핸들러 호출
    Advice-->>MVC: ResponseEntity에 HTTP 404와 ErrorObject 담기
    MVC-->>Client: HTTP 404와 JSON 본문
```

Spring MVC는 발생한 예외 타입과 일치하는 `@ExceptionHandler(BusinessException.class)`를 선택한다. Advice의 `errorObject.setMessage(ex.getMessage())`가 두 객체를 연결한다. `ResponseEntity`에 지정한 상태는 실제 HTTP 상태 코드가 되고, `ErrorObject.statusCode`는 JSON 본문의 숫자 필드가 된다. 아래는 본문 예시다. [현재 업무 예외 핸들러](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/advice/DefaultExceptionAdvice.java#L25), [Spring MVC 예외 핸들러](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-exceptionhandler.html), [Spring MVC ResponseEntity](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann-methods/responseentity.html)

```json
{
  "statusCode": 404,
  "message": "student not found with id: 42",
  "timestamp": "2026-12-03 09:30:00 목 오전"
}
```

## 2. `BusinessException.java` 9번 줄의 `serialVersionUID`

`BusinessException`의 상속 계층은 `BusinessException` → `RuntimeException` → `Exception` → `Throwable`이다. `Throwable`이 `Serializable`을 구현하므로 이 예외도 Java 객체 스트림으로 저장하고 복원할 수 있다. `private static final long serialVersionUID = 1L;`은 해당 클래스의 **객체 스트림 호환성**을 확인하는 데 쓰는 값이다. [BusinessException.java 9번 줄](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/BusinessException.java#L9), [Java 17 Throwable](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html), [Java 17 Serializable](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/Serializable.html)

```mermaid
flowchart TD
    Write["ObjectOutputStream이 클래스 정보와 UID 1L을 기록"]
    Check{"ObjectInputStream이 스트림의 UID와<br/>현재 클래스의 UID를 비교"}
    Read["객체 복원 계속"]
    Error["InvalidClassException"]
    Write --> Check
    Check -->|일치| Read
    Check -->|불일치| Error
```

`1L`은 이 클래스에서 직접 지정한 `long` 값이다. 예를 들어 `1L`로 저장한 예외를 `2L`로 선언한 클래스에서 읽으면 `InvalidClassException`이 발생한다. 값을 생략하면 Java가 클래스 구조를 바탕으로 계산하며, 클래스 변경으로 계산값이 달라질 수 있다. `1L`을 계속 사용해도 저장 필드나 클래스 구조의 호환성은 별도로 확인해야 한다. [Java 17 Serializable](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/Serializable.html), [Java 객체 직렬화 명세의 버전 호환성](https://docs.oracle.com/en/java/javase/17/docs/specs/serialization/version.html)

위 HTTP 요청에서는 Spring MVC가 예외 객체를 핸들러에 넘긴다. 이때 JSON으로 직렬화하는 대상은 핸들러가 만든 응답용 `ErrorObject`다.

## 3. 이름이 같은 두 `message`의 역할

| 위치 | 값을 넣는 곳 | 값을 읽는 곳 |
| --- | --- | --- |
| [BusinessException.java 10번 줄](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/BusinessException.java#L10) | 예외 생성자가 직접 받은 문자열이나 `ErrorCode`로 만든 상세 문구를 저장한다. | Advice가 `ex.getMessage()`로 읽어 응답을 만들고 로그에도 사용한다. |
| [ErrorObject.java 13번 줄](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/advice/ErrorObject.java#L13) | Advice가 `setMessage(...)`로 클라이언트에게 보낼 문구를 넣는다. | Spring MVC의 JSON 변환기가 `getMessage()`로 읽어 본문의 `message`를 만든다. |

`BusinessException`에서 `super(message)` 호출을 생략하므로 상위 `Throwable`의 기본 메시지는 `null`이다. 그래도 `ex.getMessage()`가 문구를 돌려주는 이유는 Lombok의 `@Getter`가 `BusinessException`에 `getMessage()`를 생성해 상위 메서드를 재정의하기 때문이다. 이 메서드는 10번 줄의 필드를 읽는다. `ErrorObject`는 별개의 응답 객체이며, `@Data`가 이 객체의 `message`에 대한 게터와 세터를 생성한다. [Java 17 Throwable](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html), [Lombok @Getter](https://projectlombok.org/features/GetterSetter), [Lombok @Data](https://projectlombok.org/features/Data)

이 경계를 활용하면 서버와 클라이언트에 다른 문구를 전달할 수 있다. 예를 들어 현재 500 핸들러는 `e.getMessage()`를 본문에 그대로 넣는다. 내부 실패의 상세 메시지와 스택 트레이스는 서버 로그에 남기고, 응답에는 `서버에서 오류가 발생했습니다.`처럼 공개할 문구를 정할 수 있다. [현재 500 핸들러](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/advice/DefaultExceptionAdvice.java#L59)

## 4. 책임을 나누는 개선 순서

### 1단계. 예외 메시지를 `super(message)`에 맡기기

10번 줄의 필드를 제거하고 메시지를 상위 생성자에 넘기면, `ex.getMessage()`는 Java의 기본 예외 메시지를 읽는다. 아래 예시는 기존 세 가지 생성 방식을 제공하며, 문자열만 받은 경우 기본 HTTP 상태로 `417`을 사용한다.

```java
@Getter
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final HttpStatus httpStatus;

    public BusinessException(String message) {
        this(message, HttpStatus.EXPECTATION_FAILED);
    }

    public BusinessException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public BusinessException(ErrorCode errorCode, Object... args) {
        this(errorCode.formatMessage(args), errorCode.getHttpStatus());
    }
}
```

과거에 저장한 Java 객체 스트림을 이 예시의 클래스로 읽으면 `serialVersionUID`가 같아도 `getMessage()`가 `null`이 될 수 있다. 기존 문자열은 `BusinessException`의 필드에 들어 있고, 예시 코드는 `Throwable`의 메시지를 읽기 때문이다.

### 2단계. HTTP 응답으로 변환하는 일을 Advice에 두기

`ErrorCode`와 `BusinessException`에 있는 `HttpStatus`를 웹 계층의 `DefaultExceptionAdvice`로 옮길 수 있다. 그러면 서비스 테스트는 어떤 업무 오류가 발생했는지 코드로 확인하고, MVC 테스트는 그 코드가 어떤 HTTP 응답이 되는지 확인할 수 있다.

| 구성 요소 | 맡길 책임 |
| --- | --- |
| `StudentService`, `UserService` | 누락이나 중복 같은 업무 실패를 감지하고 해당 `ErrorCode`로 예외를 던진다. |
| `ErrorCode` | 실패 유형과 상세 메시지 템플릿을 정의한다. |
| `BusinessException` | `ErrorCode`를 보관하고 상세 메시지를 `super(...)`로 전달한다. |
| `DefaultExceptionAdvice` | 오류 코드에서 HTTP 상태와 공개 문구를 정하고 로그와 응답을 만든다. |
| `ErrorObject` | 응답의 상태 코드, 공개 메시지, 생성 시각을 담는다. |

```mermaid
flowchart TD
    Service["서비스가 업무 실패 감지"] -->|오류 코드로 예외를 던짐| Exception["BusinessException<br/>오류 코드와 상세 메시지"]
    Exception --> Advice["DefaultExceptionAdvice<br/>HTTP 상태와 공개 문구 결정"]
    Advice --> Log["서버 로그<br/>상세 메시지와 스택 트레이스"]
    Advice --> Body["ErrorObject<br/>상태 코드, 공개 메시지, 생성 시각"]
    Body -->|Spring MVC가 JSON으로 변환| Client["클라이언트"]
```

Advice는 `toHttpStatus(ex.getErrorCode())`로 상태를 구해 `ResponseEntity`에 지정할 수 있다. 아래는 현재 `ErrorCode`의 상태 매핑을 옮긴 예시다. 오류 코드를 추가할 때는 `switch`에서 대응할 상태를 정한다.

```java
private HttpStatus toHttpStatus(ErrorCode code) {
    return switch (code) {
        case RESOURCE_NOT_FOUND -> HttpStatus.NOT_FOUND;
        case RESOURCE_DUPLICATE, RESOURCE_ALREADY_EXISTS,
                STUDENT_NUMBER_DUPLICATE, ISBN_DUPLICATE -> HttpStatus.CONFLICT;
    };
}
```

이 단계에서는 `UserService`의 `(String, HttpStatus)` 호출도 오류 코드 기반으로 옮겨야 한다. 사용자 조회 실패 전용 코드를 추가한다면 그 코드의 `404` 매핑과 기존 응답 문구를 함께 확인한다. Advice의 `handleResourceNotFoundException`은 중복 오류도 다루므로 `handleBusinessException`이 처리 범위를 더 잘 드러낸다. [UserService.java의 조회 실패](../src/main/java/com/inspirecamp7/myspringbootproject4/service/UserService.java#L32), [현재 업무 예외 핸들러](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/advice/DefaultExceptionAdvice.java#L25)

`ErrorObject.getTimestamp()`는 현재 호출할 때마다 시각을 계산한다. Advice가 응답을 만들 때 시각을 한 번 정해 생성자로 전달하면 `ErrorObject`는 받은 값을 보관하는 역할을 맡는다. [현재 응답 시각 계산](../src/main/java/com/inspirecamp7/myspringbootproject4/exception/advice/ErrorObject.java#L16)

개선안을 적용할 때는 학생 조회 실패의 `404`, 학번 중복의 `409`, 사용자 조회 실패의 `404`를 HTTP 상태와 JSON 본문에서 각각 확인하면 된다.
