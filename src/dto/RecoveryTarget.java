package dto;

/** DTO thông tin đích nhận mã khôi phục mật khẩu theo mã nhân viên. */
public record RecoveryTarget(String maNV, String email) {}
