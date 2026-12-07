package business;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiemThuong_BusinessTest {
    @Test
    void earnsTwoPointsFor250000() {
        assertEquals(2, DiemThuong_Business.tinhDiemTichLuy(250_000));
    }

    @Test
    void upgradesAtExactlyFiftyLifetimePoints() {
        assertTrue(DiemThuong_Business.duDieuKienThanThiet(50));
        assertFalse(DiemThuong_Business.duDieuKienThanThiet(49));
    }

    @Test
    void regularCustomerCannotRedeem() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemThuong_Business.tinhTienGiamDiem(50, false, 100, 2_000_000, 2_000_000));
    }

    @Test
    void loyalCustomerCanRedeemMinimumFiftyPoints() {
        assertEquals(150_000, DiemThuong_Business.tinhTienGiamDiem(50, true, 50, 2_000_000, 2_000_000));
    }

    @Test
    void rejectsFewerThanFiftyPoints() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemThuong_Business.tinhTienGiamDiem(49, true, 100, 2_000_000, 2_000_000));
    }

    @Test
    void rejectsInsufficientAvailableBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemThuong_Business.tinhTienGiamDiem(50, true, 49, 2_000_000, 2_000_000));
    }

    @Test
    void lowInvoiceCannotMeetMinimumRedemption() {
        assertEquals(33, DiemThuong_Business.tinhSoDiemToiDaSuDung(true, 100, 1_000_000, 1_000_000));
        assertThrows(IllegalArgumentException.class,
                () -> DiemThuong_Business.tinhTienGiamDiem(50, true, 100, 1_000_000, 1_000_000));
    }

    @Test
    void twoMillionInvoiceIsLimitedToSixtysixPointsByTenPercentCap() {
        assertEquals(66, DiemThuong_Business.tinhSoDiemToiDaSuDung(true, 100, 2_000_000, 2_000_000));
        assertEquals(198_000, DiemThuong_Business.tinhTienGiamDiem(66, true, 100, 2_000_000, 2_000_000));
        assertThrows(IllegalArgumentException.class,
                () -> DiemThuong_Business.tinhTienGiamDiem(67, true, 100, 2_000_000, 2_000_000));
    }

    @Test
    void rejectsRedemptionAboveEligibleServiceValue() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemThuong_Business.tinhTienGiamDiem(50, true, 100, 2_000_000, 100_000));
    }
}
