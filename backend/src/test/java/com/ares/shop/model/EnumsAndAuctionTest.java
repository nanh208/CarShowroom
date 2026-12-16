package com.ares.shop.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EnumsAndAuctionTest {

    @Test
    void domainEnumsExposeExpectedValues() {
        assertEquals(3, Enums.Role.values().length);
        assertEquals(7, Enums.PaymentMethod.values().length);
        assertEquals(4, Enums.PaymentStatus.values().length);
        assertEquals(6, Enums.OrderStatus.values().length);
        assertEquals(4, Enums.AuctionStatus.values().length);
        assertEquals(4, Enums.ReturnStatus.values().length);
        assertEquals(3, Enums.TicketStatus.values().length);
        assertEquals(3, Enums.VoucherKind.values().length);
    }

    @Test
    void auctionStatusReflectsScheduleEndTimeAndCancelledState() {
        LocalDateTime now = LocalDateTime.now();

        Auction scheduled = new Auction();
        scheduled.startTime = now.plusHours(2);
        scheduled.endTime = now.plusDays(1);
        assertEquals(Enums.AuctionStatus.SCHEDULED, scheduled.getStatus());

        Auction live = new Auction();
        live.startTime = now.minusHours(1);
        live.endTime = now.plusHours(4);
        assertEquals(Enums.AuctionStatus.LIVE, live.getStatus());

        Auction ended = new Auction();
        ended.startTime = now.minusDays(2);
        ended.endTime = now.minusMinutes(10);
        assertEquals(Enums.AuctionStatus.ENDED, ended.getStatus());

        live.cancelled = true;
        assertEquals(Enums.AuctionStatus.CANCELLED, live.getStatus());
    }

    @Test
    void auctionNextMinBidUsesStartPriceBeforeFirstBid() {
        Auction a = new Auction();
        a.startPrice = 5_000_000L;
        a.minIncrement = 250_000L;
        a.currentPrice = 5_000_000L;
        a.bidCount = 0;

        assertEquals(5_000_000L, a.getNextMinBid());

        a.bidCount = 1;
        a.currentPrice = 5_250_000L;
        assertEquals(5_500_000L, a.getNextMinBid());
    }
}
