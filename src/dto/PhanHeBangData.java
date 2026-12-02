package dto;

import java.util.List;

/** DTO bảng dữ liệu tổng quát theo phân hệ điều hướng. */
public record PhanHeBangData(String[] columns, List<Object[]> rows, String emptyMessage) {}
