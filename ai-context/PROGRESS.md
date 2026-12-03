# Tiến độ CarZone

> Đọc đầu phiên, cập nhật khi xong việc; giữ dưới 60 dòng. Mọi agent làm trên nhánh `refactor/three-tier`; chủ repo tự merge.

## Đã xong
- **Tìm kiếm với bộ lọc “Tất cả” (02/12/2026):** Cho phép chạy tìm kiếm với bộ lọc mặc định “Tất cả” ở các màn hình danh sách/tra cứu, kể cả khi ô từ khóa để trống; DAO dùng các điều kiện tùy chọn để trả toàn bộ bản ghi trong phạm vi quyền của màn hình.
- **Quản lý linh kiện và tồn kho (02/12/2026):** Thêm bộ lọc và cột trạng thái “Sắp hết hàng” cho tồn từ 1 đến 4; bỏ nút xác nhận nhập kho khỏi màn hình này.
- **Xử lý yêu cầu linh kiện cho CCH (02/12/2026):** Thêm bộ lọc cảnh báo tồn kho; chỉ tải khi người dùng bấm Tìm kiếm, mặc định không truy vấn khi mở trang; phân biệt mức tồn 1–4 và hết hàng (0).
- **Cảnh báo tồn kho và đặt nhập trực tiếp (03/12/2026):** Giữ trang Cảnh báo tồn kho cho Chủ cửa hàng; bỏ luồng KTV gửi và CCH duyệt, thay bằng CCH gửi yêu cầu qua email nhà cung cấp và xác nhận hàng thực nhận.
- **Xóa chú thích mã nguồn và cấu hình (02/12/2026):** Loại bỏ khoảng 1.791 comment trong Java, XML, YAML, properties, `.gitignore` và seed SQL; giữ tài liệu Markdown và migration Flyway phiên bản để tránh làm thay đổi checksum lịch sử.
- **Rà soát nghiệp vụ, danh sách và UI (02/12/2026):** thêm getter quan hệ dẫn xuất `KhachHang` cho `HoaDon`/`PhieuTiepNhanSuaChua`; cảnh báo tồn kho khi `soLuongTon < 5`, hiển thị số tồn thật; bỏ luồng KTV gửi yêu cầu và quy trình CCH duyệt.
- **Tìm kiếm theo tiêu chí tùy chọn:** Bổ sung điều kiện tìm kiếm DB cho phiếu chờ thanh toán; nút Tìm kiếm phản ánh tiêu chí đang chọn. Trạng thái nạp dữ liệu khi Làm mới được đồng bộ ở mục bên dưới.
- **Làm mới khi quay lại màn hình (03/12/2026):** Khi quay lại một màn đã mở, MainFrame kích hoạt các nút Làm mới của màn đó để xóa bộ lọc, chi tiết và kết quả về 0 dòng. Nút Làm mới vẫn dùng được; Cảnh báo tồn kho không tự truy vấn lần đầu.
- **Yêu cầu nhập hàng qua email (03/12/2026):** Thêm V9, entity/DAO/Business và thao tác CCH trong chi tiết cảnh báo tồn kho; xác nhận chỉ hợp lệ sau khi email nhà cung cấp đã gửi thành công. `mvn -q compile` và `git diff --check` thành công.
- **Sửa hiển thị chi tiết cảnh báo tồn kho (03/12/2026):** Gỡ thẻ tải tạm trước khi đặt form thao tác vào `BorderLayout`, rồi tính lại layout cha để tránh component cũ che/cắt phần đặt hàng. Compile và `git diff --check` thành công.
- **Phiếu tiếp nhận:** sau khi tạo thành công, truy vấn theo mã vừa tạo, chỉ hiển thị phiếu mới và chọn dòng để xem chi tiết.
- **Bố cục và input:** bảng đổi trả có chiều cao giới hạn, vùng chi tiết cập nhật theo dòng chọn; Tra cứu ẩn vùng chi tiết khi chưa chọn; bỏ nhãn/placeholder giải thích trường chỉ đọc hoặc mã tự sinh.
- **Kiểm tra:** `mvn -q test` thành công; repo hiện không có test source. `git diff --check` sạch. Không đổi schema, migration, seed hoặc dữ liệu DB trong lượt này.
- **Kiến trúc 3 tầng trên `refactor/three-tier`:** DTO tách khỏi DAO; UI gọi Business; SQL/DB ở DAO; bỏ package `controller` và `dao.impl`; entity dùng setter chuẩn. Maven compile thành công.
- **Migration V8:** tính toán hóa đơn/đổi trả nằm ở Business; DB lưu kết quả và giữ các view truy vấn tổng hợp. Flyway Docker đã áp dụng V8 trước lượt này.

## Việc còn lại
- Chạy ứng dụng với DB và kiểm tra trực quan các luồng thay đổi; build/test không thay thế kiểm thử UI thực tế.
- Không thêm migration nếu không có yêu cầu schema.
