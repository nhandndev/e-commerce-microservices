# Shopcore — bắt đầu tại đây

Shopcore V1 là modular monolith với một Spring Boot Application. Dùng [bộ tài liệu remake](.lab/document/remake/INDEX.md), [roadmap](.lab/document/remake/ROADMAP.md) và [tiến độ](.lab/PROGRESS.md) để học từng Stage.

## Cấu trúc làm việc

```text
shopcore/
  AGENTS.md                     # Quy tắc cho agent và quy ước material
  PROMPTS.md                    # Mẫu yêu cầu giảng và review
  .originalProject/             # Upstream mới, đọc tham khảo
  .lab/document/remake/         # SRS, API, DBML, kiến trúc và roadmap đang dùng
  .lab/V1/<Module>/<Stage>/<Task>/material/
  backend/                      # Một Maven project, một ShopcoreApplication
  frontend/                     # React theo Stage riêng
  infrastructure/               # Postgres/Redis Compose ở V1
  docs/                         # Baseline trước remake
```

Upstream là [hoangtien2k3/ecommerce-microservices](https://github.com/hoangtien2k3/ecommerce-microservices) tại `2d687821f8246f426e536641cd0503cb15465275`. Kiểm tra bằng `git -C .originalProject remote get-url origin` và `git -C .originalProject rev-parse HEAD`. Đọc cách map tại [Source map](.lab/document/remake/SOURCE-MAP.md).

Mở `backend/pom.xml` trong IntelliJ với JDK 21 và chạy `com.example.shopcore.ShopcoreApplication`. Các package nghiệp vụ nằm trong cùng `backend/src/main/java/com/example/shopcore/`. Tách service sau gate V1 theo roadmap.

## Cách học

1. Đọc [AGENTS.md](AGENTS.md), [tiến độ](.lab/PROGRESS.md) và [chỉ mục Task](.lab/document/remake/MODULE-STAGE-TASK.md).
2. Đọc mục tiêu và tiêu chí của Task hiện tại. Mở `material/README.md` để xem DTO, patch, JSON hoặc file mẫu cần thiết.
3. Tự thực hành trong backend, đối chiếu lời giải ở `material/solution/` sau khi thử, rồi gửi status, output hoặc diff để review.
