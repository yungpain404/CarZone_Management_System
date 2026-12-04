# Tiến độ CarZone

> Đọc đầu phiên, cập nhật khi xong việc; giữ dưới 60 dòng. Mọi agent làm trên nhánh `refactor/three-tier`; chủ repo tự merge.

## Đã xong
- **Bộ lọc ngày hóa đơn (04/12/2026):** Danh sách chờ thanh toán và lịch sử hóa đơn mặc định để trống, có kỳ 7 ngày gần nhất cùng bộ lọc ngày; chỉ tải khi bấm Tìm kiếm. Danh sách chờ lọc theo ngày tiếp nhận, lịch sử theo ngày lập hóa đơn; phạm vi ngày được áp dụng trước phân trang.
- **Phân trang hóa đơn (04/12/2026):** Danh sách phiếu chờ lập/thanh toán và lịch sử hóa đơn đều hiển thị 10 dòng mỗi trang.
- **Lỗi lập hóa đơn (04/12/2026):** Ngày `ngayLap` do SQL Server/stored procedure sinh; entity không còn so sánh timestamp này với đồng hồ Java đến mili giây, tránh từ chối hóa đơn mới do lệch/ làm tròn giây giữa hai đồng hồ.
- **Tab Báo giá và phiên bản báo giá KTV (04/12/2026):** V12 thêm trạng thái `CHO_XAC_NHAN`; V13 thêm bảng phiên báo giá và chi tiết snapshot. KTV chỉnh sửa/gửi nhiều phiên, mở lại phiếu sẽ nạp phiên mới nhất; phiên cũ giữ lịch sử và đánh dấu thay thế. Lưu phiên cùng chuyển trạng thái ban đầu và xác nhận phiên cùng chuyển `DANG_SUA` trong transaction. Linh kiện báo giá không kiểm tồn; xác nhận không thêm hạng mục vào phiếu sửa chữa.
- **Luồng cập nhật phiếu KTV (04/12/2026):** Khóa phiếu theo mã điều hướng hoặc tự chọn phiếu được giao đầu tiên; bỏ bộ chọn trạng thái, thêm nút Hoàn tất. Khi không đủ tồn, KTV có thể chuyển sang `CHO_LINH_KIEN`; thêm linh kiện sau khi nhập kho sẽ tự trừ tồn và chuyển lại `DANG_SUA` nguyên tử.
- **Danh sách phiếu được phân công (04/12/2026):** Mặc định không tải danh sách; nút Tìm kiếm chỉ bật và chạy khi có từ khóa, trạng thái cụ thể hoặc mốc ngày. Làm mới xóa kết quả và trả bảng về rỗng.
- **Ưu tiên công việc Dashboard KTV (04/12/2026):** Danh sách lấy riêng phiếu của KTV đang đăng nhập ở trạng thái `CHO_SUA`, `CHO_XAC_NHAN`, `DANG_SUA`, `CHO_LINH_KIEN`, xếp theo thời điểm tiếp nhận cũ nhất trước; KPI tính Chờ xác nhận riêng. Sau khi DB xác nhận Hoàn tất, nạp lại Dashboard và thống kê sửa chữa ngay, giữ bộ lọc thống kê.
- **Hiện phiếu đổi trả vừa tạo (03/12/2026):** Trả mã phiếu mới từ modal về trang quản lý, tìm lại phiếu đó qua Business sau khi lưu, nạp vào bảng và tự chọn/cuộn tới dòng phiếu mới.
- **Tra cứu hóa đơn khi lập phiếu đổi trả (03/12/2026):** Bỏ subtitle trong modal; thay combobox hóa đơn bằng ô tìm theo mã phiếu, SĐT hoặc biển số, gợi ý bất đồng bộ bên dưới và chọn bằng Enter. UI gọi Business, Business gọi DAO; truy vấn chỉ trả hóa đơn đã thanh toán còn hạn 7 ngày.
- **Gọn trang hóa đơn (03/12/2026):** Bỏ breadcrumb và subtitle dưới tiêu đề trang quản lý hóa đơn, giữ nguyên bộ lọc đang có.
- **Gọn và cố định thông tin phiếu tiếp nhận (03/12/2026):** Bỏ subtitle/breadcrumb trang quản lý và hướng dẫn mặc định ở chân form; khi sửa phiếu khóa khách hàng, xe ở UI và Business từ chối đổi biển số. Form lập phiếu tra cứu khách bằng tên/SĐT qua Business, hiển thị tối đa 8 gợi ý bên dưới ô nhập và nạp xe sau khi chọn.
- **Gọn trang Hồ sơ khách hàng và xe (03/12/2026):** Bỏ các mô tả và hướng dẫn phụ, tăng kích thước nút thêm khách hàng/xe, gắn phím tắt F3/F4 và giữ F2 cho tạo phiếu tiếp nhận. Thông báo lỗi/lưu vẫn hiển thị theo thao tác.
- **Gọn trang Thống kê tiếp nhận (03/12/2026):** Bỏ mô tả phụ, bảng chi tiết phiếu, khối tình hình xử lý và bảng 10 phiếu đổi trả; thêm nhận xét tổng quan, nhận xét so sánh phiếu/khách/xe theo tháng và năm, nhận xét đổi trả do Business tính từ dữ liệu DAO. Gỡ các truy vấn chỉ phục vụ bảng đã bỏ. `mvn -q compile` và `git diff --check` thành công.
- **Gọn Dashboard Tiếp nhận viên (03/12/2026):** Bỏ subtitle dưới tiêu đề và KPI, gỡ bảng danh sách xe tại xưởng; thay khung cảnh báo bằng danh sách phiếu chưa phân KTV, truy vấn qua DAO và điều hướng tới phiếu cần phân công. `mvn -q compile` và `git diff --check` thành công.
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
