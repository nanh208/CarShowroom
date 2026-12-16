package com.ares.shop.service;

import com.ares.shop.model.Enums;
import com.ares.shop.model.User;
import com.ares.shop.security.JwtService;
import com.ares.shop.web.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class OrderCodesAndCacheTest {

    @Test
    void nextOrderCodeGeneratesUnique14DigitSuffixesForTsAndAu() {
        Set<String> existing = new HashSet<>();
        String first = OrderCodes.next("TS", existing::contains);
        existing.add(first);
        String second = OrderCodes.next("TS", existing::contains);
        String auction = OrderCodes.next("AU", existing::contains);

        assertTrue(first.matches("TS\\d{14}"));
        assertTrue(second.matches("TS\\d{14}"));
        assertTrue(auction.matches("AU\\d{14}"));
        assertNotEquals(first, second);
    }

    @Test
    void nextOrderCodeRejectsUnsupportedPrefix() {
        assertThrows(IllegalArgumentException.class, () -> OrderCodes.next("POS", code -> false));
        assertThrows(IllegalArgumentException.class, () -> OrderCodes.next("", code -> false));
    }

    @Test
    void cacheLoadsOnceWithinTtlAndSupportsPrefixAndFullEviction() {
        PublicCatalogCacheService cache = new PublicCatalogCacheService(true);
        AtomicInteger loads = new AtomicInteger();

        String v1 = cache.getOrLoad("public:brands:all", Duration.ofMinutes(5), () -> "brands-" + loads.incrementAndGet());
        String v2 = cache.getOrLoad("public:brands:all", Duration.ofMinutes(5), () -> "brands-" + loads.incrementAndGet());
        assertEquals("brands-1", v1);
        assertEquals("brands-1", v2);
        assertEquals(1, loads.get());

        cache.getOrLoad("public:categories:all", Duration.ofMinutes(5), () -> "cats-" + loads.incrementAndGet());
        assertEquals(2, loads.get());

        cache.evictPrefix("public:brands");
        String v3 = cache.getOrLoad("public:brands:all", Duration.ofMinutes(5), () -> "brands-" + loads.incrementAndGet());
        assertEquals("brands-3", v3);
        assertEquals("cats-2", cache.getOrLoad("public:categories:all", Duration.ofMinutes(5), () -> "cats-99"));

        cache.evictAll();
        String v4 = cache.getOrLoad("public:categories:all", Duration.ofMinutes(5), () -> "cats-" + loads.incrementAndGet());
        assertEquals("cats-4", v4);
    }

    @Test
    void disabledCacheAlwaysInvokesLoader() {
        PublicCatalogCacheService cache = new PublicCatalogCacheService(false);
        AtomicInteger loads = new AtomicInteger();

        assertEquals(1, cache.getOrLoad("k", Duration.ofMinutes(5), loads::incrementAndGet));
        assertEquals(2, cache.getOrLoad("k", Duration.ofMinutes(5), loads::incrementAndGet));
    }

    @Test
    void jwtTokenVersionDefaultsToZeroAndEmbedsInClaims() {
        assertEquals(0, JwtService.tokenVersion(null));
        User u = new User();
        u.id = 9L;
        u.email = "member@ares.vn";
        u.role = Enums.Role.STAFF;
        assertEquals(0, JwtService.tokenVersion(u));

        u.tokenVersion = 4;
        JwtService jwt = new JwtService("test-secret-must-be-very-long-at-least-32-characters-12345", 60_000);
        var claims = jwt.parse(jwt.generate(u));
        assertEquals("STAFF", claims.get("role"));
        assertEquals(4, ((Number) claims.get("tv")).intValue());
    }

    @Test
    void apiExceptionFactoryHelpersExposeExpectedHttpStatuses() {
        ApiException bad = ApiException.bad("Dữ liệu sai");
        ApiException notFound = ApiException.notFound("Không thấy");
        assertEquals(HttpStatus.BAD_REQUEST, bad.status);
        assertEquals("Dữ liệu sai", bad.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, notFound.status);
        assertEquals("Không thấy", notFound.getMessage());
    }
}
