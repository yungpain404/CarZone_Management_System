package dto;

/** DTO kết quả tra cứu xe thuộc khách hàng. */
public record XeResult(
        String bienSo,
        String hangXe,
        String model,
        String mauSac,
        Integer namSanXuat,
        int soKm
) {}
