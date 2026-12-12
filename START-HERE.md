# Shopcore — bắt đầu tại đây
Bộ tài liệu baseline đề xuất, chưa phải source code đã chạy. Mục tiêu: tự xây dựng e-commerce, ôn Backend, học Microservices/System Design/Kubernetes, có project CV giải thích được. Không chạy theo số lượng công nghệ.

## Setup (người học thực hiện)
1. Giải nén toàn bộ vào thư mục Shopcore mới. Mở thư mục này bằng IDE/Agent.
2. `git clone https://github.com/sivaprasadreddy/spring-boot-microservices-course.git .originalProject` (nếu đã có thì không clone lại). `git -C .originalProject rev-parse HEAD` để ghi commit.
3. Khởi tạo Git riêng cho Shopcore nếu chưa có. Không commit repo lồng, secrets hay lab solutions. Tự tạo `.gitignore` và `.dockerignore` trước khi có source theo docs/08.
4. Gửi prompt BOOTSTRAP trong PROMPTS.md. Agent chỉ phân tích, tạo báo cáo và đề xuất tài liệu trong .lab/bootstrap; bạn duyệt trước khi bắt đầu code.
5. Gửi prompt STAGE lần lượt theo docs/06. Không yêu cầu build toàn bộ một lần.

## Cấu trúc đích
```text
shopcore/
  AGENTS.md
  START-HERE.md
  PROMPTS.md
  docs/                      # hợp đồng đã duyệt
  .originalProject/          # repo gốc, read-only
  .lab/                      # bài học, code mẫu, evidence, progress
  backend/                   # V1 do người học viết
  frontend/                  # React do người học viết
  services/                  # V2, chỉ tạo khi tới stage
  infrastructure/            # Compose/K8s/CI assets theo stage
```
Không cần tạo thư mục rỗng trước. `.github/workflows` là vị trí CI thật ở stage tương ứng. Không có code ứng dụng trong ZIP.

## Thứ tự đọc
AGENTS → docs/00,01,02,03,04,05 → docs/06 (roadmap) → docs/07 (lab) → docs/08 (verification) → docs/09 (mapping) → docs/10 (migration) → docs/11 (K8s/CI) → docs/12 (CV). Mọi tài liệu là baseline cần đối chiếu repo và duyệt; không tự sửa hợp đồng.

Ngân sách 160 giờ là mục tiêu MVP, không bảo đảm hoàn thành. Với tự viết mọi stage, 22–32 ngày x 8h là dự phòng thực tế; nếu chỉ có 20 ngày, cắt optional và đơn giản UI, không bỏ kiểm thử checkout/security. Không xem phần trăm bao phủ roadmap là kết quả đo lường khi chưa có roadmap gốc.
