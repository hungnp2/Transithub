# Tóm tắt công việc Codex đã thực hiện

## 1. Kiểm tra và liệt kê kỹ năng Codex

- Đã kiểm tra `skill-installer`; kỹ năng này đã có sẵn dưới dạng system skill nên không cần cài thêm.
- Đã lấy danh sách curated skills hiện có từ repository `openai/skills`.
- Danh sách curated skills lúc kiểm tra gồm các kỹ năng như `gh-fix-ci`, `playwright`, `security-best-practices`, `security-threat-model`, `sentry`, `screenshot`, `gh-address-comments`, và nhiều kỹ năng khác.

## 2. Cài các curated skills được yêu cầu

Đã cài các kỹ năng sau vào thư mục kỹ năng global của Codex:

- `gh-fix-ci`
- `playwright`
- `security-best-practices`
- `security-threat-model`
- `sentry`
- `screenshot`
- `gh-address-comments`

Sau đó đã chạy lệnh liệt kê kỹ năng và xác nhận các kỹ năng trên đã xuất hiện.

## 3. Khảo sát repository TransitHub

Đã kiểm tra cấu trúc repository, bao gồm:

- `backend/`: ứng dụng Java 21 + Spring Boot 3.2.x + Maven.
- `crawldata/`: crawler Python dùng Playwright, có các scraper theo nguồn.
- `docs/`: tài liệu milestone và hướng dẫn kiểm thử bằng `curl`.
- `frontend/`: thư mục hiện có nhưng chưa có source code.
- `docker-compose.yml`: cấu hình MySQL và Redis.
- Flyway migrations trong `backend/src/main/resources/db/migration/`.
- Test backend trong `backend/src/test/java/com/transithub/`.

Các điểm quan trọng đã phát hiện:

- Repository hiện dùng MySQL, không phải SQL Server.
- Backend dùng package root `com.transithub`.
- API hiện theo convention `/api/v1/...`.
- Controller dùng `ResponseEntity` và Springdoc annotations.
- Entity dùng JPA + Lombok.
- DTO hiện chủ yếu là Java records.
- Exception handling tập trung ở `GlobalExceptionHandler`.
- Crawler Python lấy route động từ backend qua `/api/v1/ingestion/active-routes`, có fallback static targets.
- Test hiện dùng JUnit 5, AssertJ, `@ActiveProfiles("test")`, `@DataJpaTest`, `@SpringBootTest`.

## 4. Tạo project-specific Codex skills

Đã tạo các kỹ năng riêng cho repository trong:

```text
.agents/skills/
```

Các kỹ năng đã tạo:

- `project-architecture`: hướng dẫn kiến trúc tổng thể, module ownership, dependency boundaries, giao tiếp backend/crawler, quy tắc thêm module/tính năng.
- `backend`: quy ước Java/Spring Boot, controller/service/repository/entity/DTO, validation, exception, REST API, logging, config, Maven dependency.
- `database`: quy ước MySQL/Flyway/JPA, migration rules, naming, constraints, indexes, timestamp, schema change workflow.
- `crawler`: kiến trúc crawler, source-specific scraper, route/source management, raw payload contract, normalization boundary, logging, retry/rate-limit guidance.
- `testing`: quy ước unit test, integration test, repository test, API test, crawler test, regression test.

Mỗi skill có:

- `SKILL.md`
- `agents/openai.yaml`

## 5. Kiểm tra sau khi tạo skill

Đã kiểm tra thủ công:

- Frontmatter YAML của các `SKILL.md` có đủ `name` và `description`.
- Tên skill khớp với tên thư mục.
- Không thêm password, API key, token, credential hay secret value vào các skill.
- Không thêm đường dẫn tuyệt đối theo máy vào các skill.

Ghi chú:

- Script validate chính thức `quick_validate.py` không chạy được vì môi trường Python thiếu package `PyYAML`.
- Đã dùng Ruby YAML parser để kiểm tra frontmatter thay thế.

## 6. Trạng thái Git

- Chưa commit.
- Chưa push.
- Các file project-specific skills đang là file mới, chưa tracked trong Git.
- Repository đã có nhiều thay đổi sẵn từ trước trong backend, migrations, crawler và docs; Codex không revert hay đụng vào các thay đổi đó ngoài việc thêm project skills và file tóm tắt này.

## 7. File mới được tạo trong bước tóm tắt này

```text
docs/codex_work_summary_vi.md
```

File này dùng để bạn xem nhanh lại toàn bộ các việc Codex đã làm trong phiên làm việc.
