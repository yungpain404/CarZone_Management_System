# Tiến độ CarZone

> Đọc đầu phiên, cập nhật khi xong việc; giữ dưới 60 dòng. Mọi agent làm trên nhánh `refactor/three-tier`; chủ repo tự merge.

## Đã xong
- **Xóa chú thích mã nguồn và cấu hình (02/12/2026):** Loại bỏ khoảng 1.791 comment trong Java, XML, YAML, properties, `.gitignore` và seed SQL; giữ tài liệu Markdown và migration Flyway phiên bản để tránh làm thay đổi checksum lịch sử.
- **Rà soát nghiệp vụ, danh sách và UI (02/12/2026):** thêm getter quan hệ dẫn xuất `KhachHang` cho `HoaDon`/`PhieuTiepNhanSuaChua`; cảnh báo tồn kho khi `soLuongTon < 5`, hiển thị số tồn thật; bỏ hoàn toàn màn hình/API KTV yêu cầu linh kiện nhưng giữ luồng xử lý nhập kho của CCH.
- **Chặn tải danh sách khi chưa có tiêu chí:** DAO tìm kiếm trả rỗng khi không có điều kiện; bổ sung điều kiện tìm kiếm DB cho phiếu chờ thanh toán; các trang tìm kiếm cập nhật trạng thái nút, reset về 0 dòng; trang lịch sử sao lưu không tự tải ban đầu.
- **Phiếu tiếp nhận:** sau khi tạo thành công, truy vấn theo mã vừa tạo, chỉ hiển thị phiếu mới và chọn dòng để xem chi tiết.
- **Bố cục và input:** bảng đổi trả có chiều cao giới hạn, vùng chi tiết cập nhật theo dòng chọn; Tra cứu ẩn vùng chi tiết khi chưa chọn; bỏ nhãn/placeholder giải thích trường chỉ đọc hoặc mã tự sinh.
- **Kiểm tra:** `mvn -q test` thành công; repo hiện không có test source. `git diff --check` sạch. Không đổi schema, migration, seed hoặc dữ liệu DB trong lượt này.
- **Kiến trúc 3 tầng trên `refactor/three-tier`:** DTO tách khỏi DAO; UI gọi Business; SQL/DB ở DAO; bỏ package `controller` và `dao.impl`; entity dùng setter chuẩn. Maven compile thành công.
- **Migration V8:** tính toán hóa đơn/đổi trả nằm ở Business; DB lưu kết quả và giữ các view truy vấn tổng hợp. Flyway Docker đã áp dụng V8 trước lượt này.

## Việc còn lại
- Chạy ứng dụng với DB và kiểm tra trực quan các luồng thay đổi; build/test không thay thế kiểm thử UI thực tế.
- Không thêm migration nếu không có yêu cầu schema.
