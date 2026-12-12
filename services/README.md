# Service extraction — V2

Trong V1, các feature chạy chung từ [backend](../backend/pom.xml) và [ShopcoreApplication](../backend/src/main/java/com/example/shopcore/ShopcoreApplication.java).

Tạo từng service khi tới M12 và các module sau. Bước đầu tách Auth, Product, Inventory, Order và Notification. Cart Redis đi theo Order. Gateway được thêm ở M13. [Roadmap remake](../.lab/document/remake/ROADMAP.md)
