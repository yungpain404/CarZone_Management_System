package dto;

import enums.CheDoTruyCap;

import java.util.Set;

/** DTO cấu hình quyền truy cập riêng của một tài khoản nhân viên. */
public record CauHinhQuyen(CheDoTruyCap cheDo, Set<String> maChucNang) {}
