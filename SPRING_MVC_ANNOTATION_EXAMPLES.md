# Spring MVC Annotation Examples

These examples are for reference only. They do not add or change any application endpoints.

## `@RequestHeader`

Reads a value from an HTTP request header. `required = false` makes the header optional.

```java
@GetMapping("/profile")
public String getProfile(
        @RequestHeader(value = "X-Request-Id", required = false) String requestId) {
    return "Request ID: " + requestId;
}
```

Example request:

```http
GET /profile HTTP/1.1
Host: localhost:8080
X-Request-Id: abc-123
```

## `@ModelAttribute`

Binds query parameters or form fields to an object.

```java
public class SearchRequest {
    private String keyword;
    private Integer page;

    // getters and setters
}

@GetMapping("/search")
public List<String> search(@ModelAttribute SearchRequest request) {
    return List.of(
            "keyword=" + request.getKeyword(),
            "page=" + request.getPage());
}
```

Example request:

```http
GET /search?keyword=timesheet&page=0
```

For a single value, the attribute name can be specified explicitly:

```java
@PostMapping("/settings")
public String saveSettings(@ModelAttribute("settings") SettingsForm form) {
    return "saved";
}
```

## `@CookieValue`

Reads a value from a browser cookie.

```java
@GetMapping("/preferences")
public String getPreferences(
        @CookieValue(value = "theme", defaultValue = "light") String theme) {
    return "Theme: " + theme;
}
```

Example request:

```http
GET /preferences HTTP/1.1
Host: localhost:8080
Cookie: theme=dark
```

## `@RequestPart`

Reads one part of a `multipart/form-data` request, commonly a file and a JSON field.

```java
@PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public String uploadDocument(
        @RequestPart("file") MultipartFile file,
        @RequestPart("metadata") DocumentMetadata metadata) {
    return "Uploaded " + file.getOriginalFilename()
            + " for " + metadata.getTitle();
}
```

Example request with cURL:

```bash
curl -X POST http://localhost:8080/documents \
  -F 'file=@timesheet.xlsx' \
  -F 'metadata={"title":"December timesheet"};type=application/json'
```

## `ResponseEntity<T>`

Wraps a response body together with an HTTP status and optional headers. `T` is the body type.

```java
@GetMapping("/reports/{id}")
public ResponseEntity<ReportResponse> getReport(@PathVariable Long id) {
    ReportResponse report = reportService.findById(id);

    if (report == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(report);
}
```

Other common response examples:

```java
ResponseEntity<Void> created = ResponseEntity.status(HttpStatus.CREATED).build();

ResponseEntity<String> accepted = ResponseEntity
        .status(HttpStatus.ACCEPTED)
        .body("Report generation started");

ResponseEntity<List<ReportResponse>> reports = ResponseEntity.ok(reportList);
```
