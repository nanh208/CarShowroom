package com.ares.shop.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarrierShippingServiceTest {

    private final CarrierShippingService service = new CarrierShippingService();

    @Test
    void normalizeRemovesVietnameseAccentsAndAdministrativePrefixes() {
        assertEquals("ho chi minh", CarrierShippingService.normalize("Thành phố Hồ Chí Minh"));
        assertEquals("le chan", CarrierShippingService.normalize("Quận Lê Chân"));
        assertEquals("hai phong", CarrierShippingService.normalize("TP. Hải Phòng"));
        assertEquals("", CarrierShippingService.normalize(null));
    }

    @Test
    void calculatesDistancesForHaiPhongDistrictsHcmAndProvinces() {
        assertEquals(1.2, service.calculateDistanceKm("TP. Hải Phòng", "Quận Lê Chân", "Võ Nguyên Giáp"));
        assertEquals(3.5, service.calculateDistanceKm("Hải Phòng", "Ngô Quyền", ""));
        assertEquals(4.0, service.calculateDistanceKm("Hải Phòng", "", ""));
        assertEquals(1710.0, service.calculateDistanceKm("TP. Hồ Chí Minh", "Quận 1", ""));
        assertEquals(105.0, service.calculateDistanceKm("Hà Nội", "Cầu Giấy", ""));
        assertEquals(810.0, service.calculateDistanceKm("Đà Nẵng", "Hải Châu", ""));
        assertEquals(120.0, service.calculateDistanceKm("Unknown", "", ""));
    }

    @Test
    void quotesIncludeAhamoveOnlyWithin40KmAndApplyFreeShipThreshold() {
        var localPaid = service.calculateQuotes("Hải Phòng", "Lê Chân", "Kênh Dương", "Võ Nguyên Giáp", 200_000, 500, false);
        assertFalse(localPaid.isFreeShip());
        assertEquals(5, localPaid.quotes().size());
        assertTrue(localPaid.quotes().stream().anyMatch(q -> "AHAMOVE".equals(q.carrierId())));
        assertEquals(0L, localPaid.hazardousFee());

        var localFree = service.calculateQuotes("Hải Phòng", "Lê Chân", "Kênh Dương", "Võ Nguyên Giáp", CarrierShippingService.FREE_SHIP_THRESHOLD, 500, true);
        assertTrue(localFree.isFreeShip());
        assertTrue(localFree.hasHazardous());
        assertEquals(25_000L, localFree.hazardousFee());
        assertFalse(localFree.hazardousNotice().isBlank());

        var ghnStd = localFree.quotes().stream().filter(q -> "GHN".equals(q.carrierId())).findFirst().orElseThrow();
        assertEquals(0L, ghnStd.finalFee());
        assertTrue(ghnStd.isFree());

        var hcmQuotes = service.calculateQuotes("TP. Hồ Chí Minh", "Quận 1", "", "", 300_000, 1000, false);
        assertEquals(4, hcmQuotes.quotes().size());
        assertTrue(hcmQuotes.quotes().stream().noneMatch(q -> "AHAMOVE".equals(q.carrierId())));
    }

    @Test
    void feeCurvesIncreaseMonotonicallyAcrossDistanceTiers() {
        assertTrue(service.computeGhnStandard(5) < service.computeGhnStandard(25));
        assertTrue(service.computeGhnStandard(25) < service.computeGhnStandard(80));
        assertTrue(service.computeGhnStandard(80) < service.computeGhnStandard(250));
        assertTrue(service.computeGhnStandard(250) < service.computeGhnStandard(900));
        assertTrue(service.computeGhnStandard(900) < service.computeGhnStandard(1700));

        assertTrue(service.computeGhtkStandard(5) <= service.computeGhnStandard(5));
        assertTrue(service.computeViettelPost(10) < service.computeViettelPost(40));
        assertEquals(22_000L, service.computeAhamove(3.0));
        assertEquals(32_000L, service.computeAhamove(6.0));
        assertTrue(service.computeGhnExpress(10) < service.computeGhnExpress(500));
    }

    @Test
    void computeEtaOrdersFromBeforeToAcrossExpressAndStandard() {
        var stdLocal = service.computeEta(10, "STANDARD");
        assertTrue(stdLocal[0].isBefore(stdLocal[1]));

        var expFar = service.computeEta(1710, "EXPRESS");
        var stdFar = service.computeEta(1710, "STANDARD");
        assertTrue(expFar[0].isBefore(stdFar[0]) || expFar[0].isEqual(stdFar[0]));
        assertTrue(expFar[1].isBefore(stdFar[1]));
    }
}
