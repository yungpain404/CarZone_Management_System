# Luật nghiệp vụ CarZone (bản tra nhanh)

Nguồn: báo cáo `Nhom01_v3_ApplicationDevelopment.docx`, bảng Q&A, và migration `V1`/`V2` (nhiều luật đã được cài thành trigger/stored procedure, mã lỗi 50001–50261). Nếu code, DB và file này lệch nhau, hỏi người dùng trước khi sửa.

## 1. Vai trò và quyền
| Vai trò (`VaiTro`) | Được làm | Không được |
|---|---|---|
| `CHU_CUA_HANG` (duy nhất 1 người, DB có chỉ mục unique) | CRUD dịch vụ, linh kiện, tài khoản/nhân viên, khuyến mãi; tự theo dõi cảnh báo tồn kho; xem báo cáo doanh thu, lịch sử; **toàn quyền quản trị Sao lưu & Phục hồi CSDL** (thủ công, phục hồi chuỗi liên hoàn, cấu hình & chạy tiến trình tự động Quartz/kết ca) | Lập/tìm kiếm/xử lý phiếu đổi trả và xử lý linh kiện khách trả |
| `TIEP_NHAN_VIEN` | Quản lý khách hàng, xe, phiếu sửa chữa, hóa đơn, thanh toán, phiếu đổi trả; tra cứu lịch sử; xem thống kê phiếu lập/đổi trả **của mình** | Sửa dịch vụ/linh kiện do kỹ thuật viên ghi; truy cập chức năng Sao lưu & Phục hồi CSDL |
| `KY_THUAT_VIEN` | Xem/cập nhật phiếu **được giao**; tra cứu; xem thống kê dịch vụ/linh kiện đã sửa **của mình** | Gửi yêu cầu nhập linh kiện; xem phiếu người khác; xem số liệu người khác; truy cập chức năng Sao lưu & Phục hồi CSDL |

## 2. Máy trạng thái
- Phiếu sửa chữa (`TrangThaiPhieu`): KTV lập báo giá cho phiếu `CHO_SUA` thì phiếu chuyển sang `CHO_XAC_NHAN`; mỗi lần gửi/điều chỉnh được lưu thành một phiên báo giá có số lần tăng dần và snapshot tên/đơn vị/đơn giá. Phiên cũ được đánh dấu thay thế; chỉ phiên mới nhất chờ xác nhận. Khi đang chờ, KTV nạp lại phiên mới nhất để tiếp tục điều chỉnh. Sau khi khách đồng ý và KTV bấm xác nhận, phiên được chấp nhận, phiếu chuyển sang `DANG_SUA` và các dịch vụ cùng linh kiện đủ tồn kho trong báo giá được tự động đồng bộ vào hạng mục thực hiện (`ChiTietDichVu`, `ChiTietLinhKien`) trong cùng transaction; linh kiện vượt tồn hoặc ngừng kinh doanh được báo rõ để KTV chuyển `CHO_LINH_KIEN` mà không làm hỏng giao dịch xác nhận. Báo giá linh kiện không kiểm tra tồn kho. Khi KTV thêm linh kiện thực tế vượt tồn kho, có thể chuyển phiếu `DANG_SUA → CHO_LINH_KIEN`; sau khi Chủ cửa hàng nhập đủ, thêm linh kiện thành công sẽ trừ kho và tự chuyển `CHO_LINH_KIEN → DANG_SUA` cùng transaction. Chỉ nút Hoàn tất mới chuyển `DANG_SUA → HOAN_TAT`; không cho hoàn tất khi đang chờ linh kiện. Phiếu `HOAN_TAT` bị khóa (không thêm/sửa/xóa dịch vụ, linh kiện). Không tồn tại trạng thái "Mới phân công" (phiếu phân công cho KTV ban đầu có trạng thái là `CHO_SUA`). KPI "Phiếu cần hoàn thành" = `Tổng phiếu được giao - Phiếu đã hoàn tất`. Form cập nhật phiếu sửa chữa lọc bỏ hoàn toàn các phiếu `HOAN_TAT`.
- Hóa đơn (`TrangThaiThanhToan`): `CHUA_THANH_TOAN → DA_THANH_TOAN`. Đã thanh toán thì không sửa, không xóa. `thoiGianThanhToan` và `phuongThucTT` chỉ có khi đã thanh toán.
- Cảnh báo tồn kho: Chủ cửa hàng tự kiểm tra linh kiện đang kinh doanh có tồn dưới 5; tồn 1–4 là sắp hết, tồn 0 là hết hàng. Chủ cửa hàng tạo yêu cầu nhập trực tiếp bằng số lượng/email nhà cung cấp; 10 email gần đây được gợi ý từ lịch sử yêu cầu. Chỉ yêu cầu đã gửi thành công qua SMTP mới cho phép xác nhận nhập kho. Xác nhận ghi số thực nhận riêng và trigger DB cộng đúng số đó một lần.
- `PhuongThucThanhToan`: `TIEN_MAT`, `CHUYEN_KHOAN`. `HuongXuLyDoiTra`: `DOI_MOI`, `HOAN_TIEN`, `SUA_LAI_MIEN_PHI`.

## 3. Mã tự sinh
| Đối tượng | Định dạng | Ví dụ |
|---|---|---|
| Phiếu sửa chữa | `PSC` + ddMMyyyy + `A`/`P` + 3 số | PSC23092026A001 |
| Hóa đơn | `HD` + ddMMyyyy + `A`/`P` + 3 số (A: trước 12h, P: từ 12h) | HD23092026A001 |
| Phiếu đổi trả | `PDT` + ddMMyyyy + `A`/`P` + 2 số | PDT23092026A01 |
| Khuyến mãi | `KM` + đúng 3 số (DB: `CK_KhuyenMai_Ma`, mặc định lấy từ `seq_KhuyenMai`; entity đang cho `KM\d{3,}`) | KM001 |
| Dịch vụ / Linh kiện | `DV`/`LK` + ≥ 5 số (`^DV\d{5,}$`, `^LK\d{5,}$`) | DV00001 |
| Khách hàng | `KH` + 6 số | KH000001 |
| Nhân viên / tên đăng nhập | `CCH`/`TNV`/`KTV` + 3 số | KTV003 |

Ứng dụng dùng stored procedure để sinh mã cho hóa đơn, phiếu tiếp nhận, phiếu đổi trả, nhân viên, tài khoản và yêu cầu nhập hàng của Chủ cửa hàng.

## 4. Công thức
- `thanhTien` dịch vụ = `soLuong × donGiaThucHien`; linh kiện = `soLuong × donGiaXuat` (giá chụp tại thời điểm ghi nhận).
- `tongTienDichVu`, `tongTienLinhKien` = tổng `thanhTien` các dòng của phiếu.
- **Thuế (đã chốt 25/10/2026):** loại thuế suy ra từ nội dung hóa đơn, không có thuộc tính "loại hóa đơn":
  - chỉ có linh kiện: `tongTienLinhKien × 1,5%`
  - chỉ có dịch vụ: `tongTienDichVu × 7%`
  - có cả hai: `(tongTienLinhKien + tongTienDichVu) × 4,5%`
  - thuế tính trên số tiền **chưa** trừ khuyến mãi (theo view `vw_HoaDon_TongTien`).
- **Khuyến mãi (đã chốt 25/10/2026):** giảm `mucGiamPhanTram`%.
  - Không liệt kê dịch vụ/linh kiện nào (hai danh sách rỗng) = giảm tất cả, không điều kiện ràng buộc.
  - Có liệt kê = chỉ các mặt hàng nằm trong danh sách được giảm, mặt hàng khác không giảm (kể cả khi chỉ liệt kê dịch vụ thì linh kiện không được giảm, và ngược lại).
  - View `vw_HoaDon_TongTien` đã cài đúng như vậy.
- **Điểm thành viên (07/12/2026):** Mọi khách hàng tích lũy 1 điểm cho mỗi 100.000 VNĐ thanh toán thực tế; phần lẻ làm tròn xuống. Chỉ thanh toán thành công mới phát sinh điểm. `KhachHang.diemTichLuy` là tổng điểm đã nhận và không bị trừ khi đổi; hạng thân thiết tự bật khi tổng tích lũy đạt 50 điểm. Điểm khả dụng được suy ra từ sổ giao dịch điểm (cộng điểm nhận, trừ điểm đã dùng), không thêm cột số dư trùng lặp. Chỉ hạng thân thiết được đổi tối thiểu 50 điểm nguyên; 1 điểm giảm 3.000 VNĐ. Mức giảm không vượt 10% tổng phải thu trước khi đổi điểm hoặc giá trị dịch vụ hợp lệ. Điểm đổi chỉ bị trừ và điểm mới chỉ được cộng khi hóa đơn chuyển `CHUA_THANH_TOAN → DA_THANH_TOAN`; việc cập nhật trạng thái, sổ điểm, tổng tích lũy và nâng hạng là nguyên tử, mỗi hóa đơn chỉ ghi tối đa một giao dịch đổi và một giao dịch cộng điểm.
- `tongThanhToan = tongTienDichVu + tongTienLinhKien − tienGiam + thue`. (Công thức `× (1 − khuyenMai)` trong báo cáo đã cũ, cần sửa báo cáo.)
- `ChiTietDoiTra.thanhTien = soLuong × donGia` nếu `HOAN_TIEN`, ngược lại `0`. `soTienHoanTra` = tổng các dòng `HOAN_TIEN`. Tổng số lượng đổi trả không vượt số đã thực hiện/đã dùng.

## 5. Ràng buộc dữ liệu chính
- Số lượng > 0; đơn giá dịch vụ/linh kiện > 0; tồn kho ≥ 0; số lượng dùng ≤ tồn; không thêm dịch vụ/linh kiện đã ngừng cung cấp/kinh doanh vào phiếu.
- Nhập kho theo yêu cầu đã duyệt: số lượng thực nhận phải > 0, có thể khác số lượng yêu cầu; lưu riêng số yêu cầu và số thực nhận. Khi trạng thái sang `DA_NHAP_KHO`, trigger chỉ cộng số thực nhận một lần.
- Khuyến mãi: mức giảm trong (0, 100]; ngày kết thúc ≥ ngày bắt đầu; mã áp dụng phải tồn tại, không trùng; chỉ Chủ cửa hàng tạo; đã gắn vào hóa đơn thì không đổi mức giảm, thời gian, danh sách áp dụng. Danh sách áp dụng lưu ở bảng `KhuyenMai_DichVu`, `KhuyenMai_LinhKien`.
- Xe: biển số duy nhất; bắt buộc có chủ xe; số km không giảm; năm sản xuất ≤ năm hiện tại.
- Khách hàng: SĐT đúng 10 số, bắt đầu bằng 0, duy nhất (V2); CCCD nếu có thì không trùng; có `thanhVienThanThiet` và `diemTichLuy ≥ 0` (V2).
- Tài khoản: tên đăng nhập khớp vai trò của nhân viên; mật khẩu ≥ 8 ký tự gồm chữ hoa, chữ thường, số, ký tự đặc biệt; lưu dạng băm SHA-256 (hex in hoa).
- Đổi trả: hóa đơn `DA_THANH_TOAN`, ≤ 7 ngày từ ngày lập hóa đơn, lý do không rỗng; chỉ Tiếp nhận viên lập phiếu. Số tiền hoàn trên phiếu là nghĩa vụ dự kiến; chỉ ghi doanh thu giảm sau khi khoản tiền thực tế đã được hoàn, kèm phương thức, thời điểm, nhân viên và mã giao dịch nếu chuyển khoản. Phiếu cũ có khoản hoàn chưa được ghi nhận thanh toán được chuyển về `CHO_HOAN_TIEN`; Tiếp nhận viên có thể xác nhận sau khi thực trả, không cần trạng thái đối soát riêng. Chủ cửa hàng theo dõi dòng tiền vào/ra qua báo cáo.
- Thanh toán hóa đơn bằng chuyển khoản không yêu cầu nhập mã giao dịch ngân hàng; QR VietQR hiển thị thông tin nhận tiền và tổng thanh toán để khách thực hiện chuyển khoản. Thông tin mã giao dịch trên hóa đơn là tùy chọn.
- Linh kiện khách giao lại được ghi nhận riêng theo số lượng; Kỹ thuật viên được phân công chọn một trong hai hướng: nhập kho khả dụng hoặc nhập kho linh kiện lỗi. DB lưu hai số lượng tồn riêng; chỉ tồn khả dụng tham gia xuất bán và cảnh báo thiếu hàng, tồn lỗi không được dùng thay thế tồn khả dụng. Trigger cộng đúng loại tồn theo hướng chọn. Việc hoàn tiền không thay đổi tồn kho; phần chưa phân loại vẫn chờ xử lý.
- Đổi mới linh kiện: chỉ áp dụng cho dòng linh kiện và trong phiên bản hiện tại linh kiện cấp mới cùng mã với linh kiện cũ; số lượng khách giao lại phải bằng số lượng đổi. KTV được phân công phải phân loại đủ linh kiện cũ trước; khi cấp linh kiện mới, DB kiểm tra và trừ tồn khả dụng đúng một lần. KTV ghi nhận lắp đặt và kết quả kiểm tra (`DAT`/`CHUA_DAT`); chỉ khi mọi dòng đổi mới có lần kiểm tra mới nhất đạt thì phiếu chờ TNV bàn giao. TNV xác nhận bàn giao mới hoàn tất phiếu, lưu nhân viên và thời điểm; phiếu hoàn tất không chuyển ngược trạng thái.
- Sửa lại miễn phí dịch vụ: chỉ áp dụng cho dòng dịch vụ. KTV được phân công ghi nhận đã sửa lại miễn phí; thao tác không phát sinh hoàn tiền hoặc thay đổi tồn kho. Phiếu chỉ chờ bàn giao khi tất cả dịch vụ cần sửa lại đã được ghi nhận hoàn thành và mọi dòng đổi mới linh kiện (nếu có) đã lắp đặt, kiểm tra đạt. TNV xác nhận bàn giao để hoàn tất phiếu.
- Nhật ký phân loại linh kiện cũ và nhật ký cấp/lắp/kiểm tra đổi mới dùng chung bảng `XuLyLinhKienDoiTra`; `loaiThaoTac` phân biệt từng bước. Tổng số lượng đã phân loại chỉ cộng các dòng `PHAN_LOAI_LINH_KIEN`.
- Hóa đơn: mỗi phiếu sửa chữa tối đa 1 hóa đơn (`UQ_HoaDon_maPhieu`); chỉ Tiếp nhận viên lập.
- Bảo hành: điện 6 tháng; động cơ/hộp số 6 tháng hoặc 5000 km; thay dầu và phụ kiện 3 tháng hoặc 3000 km (từ ngày lập hóa đơn).

## 6. Chỗ lệch giữa tài liệu, DB và code
Đã xử lý khi refactor entity sang Hibernate (26/10/2026): mục 1–4 cũ (HoaDon↔phiếu, bỏ setter trường dẫn xuất, `KhuyenMai` dùng `Set` + bảng nối, mã `KM` đúng 3 số), cùng một số lỗi ngầm: ngày cuối khuyến mãi bị từ chối (nay so theo ngày), `equals/hashCode` của `ChiTiet*` thiếu dịch vụ/linh kiện, constructor `PhieuYeuCauNhapLinhKien` luôn ném lỗi khi có người xử lý, `TaiKhoan.toString` lộ mật khẩu, tuổi tối thiểu nhân viên 16 (DB: 18).
Còn lại:
1. Báo cáo Word chưa cập nhật công thức thuế/khuyến mãi và định dạng mã mới.
2. Mã mẫu `DV01/LK01` trong bảng giá giấy chỉ là minh họa hiện trạng, hệ thống dùng `DV00001/LK00001`.
3. Comment đầu V1 nhắc tên file demo cũ.

## 7. Giám sát hành vi phi lý & Hàng rào Mã PIN cấp 2 (04/11/2026)
- **Hành vi phi lý bị chặn ngay trước khi xuống CSDL**:
  1. *Mass Delete*: Xóa ≥ 3 bản ghi dữ liệu cốt lõi trong < 2 giây hoặc xóa không có điều kiện `WHERE`.
  2. *Mass Update / DDL*: Lệnh `DROP`, `TRUNCATE`, `ALTER TABLE ... DROP` hoặc vô hiệu hóa tài khoản hàng loạt.
  3. *Temporal Anomaly*: Thao tác xóa/sửa dữ liệu cốt lõi ngoài giờ mở cửa (00:00 - 05:00 sáng).
  4. *Cascading Danger*: Thao tác xóa tài khoản hoặc nhân viên Chủ cửa hàng `CCH...`.
- **Cơ chế xác thực**:
  + Bắt buộc nhập mã PIN cấp 2 của Chủ cửa hàng trên modal dialog.
  + Đúng PIN: Cấp quyền ngoại lệ tạm thời trong 60 giây.
  + Sai PIN ≥ 3 lần: Khóa phiên làm việc tức thì (Force Logout), hủy toàn bộ giao dịch, sao lưu khẩn cấp dữ liệu (Emergency Transaction Log Backup), và phát cảnh báo đến kênh an ninh `ntfy.sh`.
- **Khôi phục mật khẩu qua OTP**: Hiển thị số lần nhập sai trên tổng 5 lần; đến lần sai thứ 5, khóa mã, gửi cảnh báo an ninh ghi rõ OTP tới `ntfy.sh`, hủy phiên hiện tại và đóng ứng dụng qua `AppShutdownManager` sau khi hoàn tất gửi cảnh báo.
