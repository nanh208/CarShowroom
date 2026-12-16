package com.ares.shop.payment;

import com.ares.shop.service.payment.Hmac;
import com.ares.shop.service.payment.PaymentProps;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PaymentPropsAndHmacTest {

    @Test
    void hmacSha256AndSha512MatchConstantTimeComparison() {
        String sig256 = Hmac.sha256Hex("secret-key", "order=TS123&amount=500000");
        assertEquals(64, sig256.length());
        assertTrue(Hmac.equalsHex(sig256, sig256.toUpperCase()));
        assertTrue(Hmac.equalsHex(sig256, "  " + sig256 + "  "));
        assertFalse(Hmac.equalsHex(sig256, sig256.substring(0, 63) + (sig256.endsWith("0") ? "1" : "0")));
        assertFalse(Hmac.equalsHex(null, sig256));
        assertFalse(Hmac.equalsHex(sig256, null));

        String sig512 = Hmac.sha512Hex("vnpay-secret", "vnp_TxnRef=TS123");
        assertEquals(128, sig512.length());
        assertTrue(Hmac.equalsHex(sig512, sig512));
    }

    @Test
    void equalsSecretRejectsNullOrBlankExpectedValues() {
        assertTrue(Hmac.equalsSecret("api-key-123", " api-key-123 "));
        assertFalse(Hmac.equalsSecret("api-key-123", "api-key-124"));
        assertFalse(Hmac.equalsSecret(null, "anything"));
        assertFalse(Hmac.equalsSecret("   ", "   "));
        assertFalse(Hmac.equalsSecret("api-key-123", null));
    }

    @Test
    void paymentPropsValidatesGatewayReadinessFlags() {
        PaymentProps props = new PaymentProps();
        assertFalse(props.bankConfigured());
        assertFalse(props.anyBankWebhook());
        assertFalse(props.momoReady());
        assertFalse(props.vnpayReady());
        assertFalse(props.payosReady());

        props.bankQrEnabled = true;
        props.bankBin = "970415";
        props.bankAccountNo = "101868686868";
        props.bankAccountName = "CONG TY ARES TOYS";
        props.qrTemplate = "compact2";
        assertTrue(props.bankConfigured());

        props.sepayEnabled = true;
        assertTrue(props.anyBankWebhook());

        props.momoEnabled = true;
        props.momoPartnerCode = "MOMO";
        props.momoAccessKey = "AK";
        props.momoSecretKey = "SK";
        assertTrue(props.momoReady());

        props.vnpayEnabled = true;
        props.vnpayTmnCode = "TMN";
        props.vnpayHashSecret = "HASH";
        assertTrue(props.vnpayReady());

        props.payosEnabled = true;
        props.payosClientId = "CID";
        props.payosApiKey = "KEY";
        props.payosChecksumKey = "CHK";
        assertTrue(props.payosReady());
    }

    @Test
    void paymentPropsBuildsVietQrUrlAndBankInfoMap() {
        PaymentProps props = new PaymentProps();
        assertEquals("", props.vietQrUrl("TS001", 100_000));
        assertEquals("http://localhost:8080", props.backendBase());

        props.publicBaseUrl = "https://api.ares.vn/";
        assertEquals("https://api.ares.vn", props.backendBase());

        props.bankQrEnabled = true;
        props.bankBin = "970415";
        props.bankAccountNo = "11223344";
        props.bankAccountName = "ARES TOYS";
        props.qrTemplate = "compact2";

        String qr = props.vietQrUrl("TS261120001", -500);
        assertTrue(qr.startsWith("https://img.vietqr.io/image/970415-11223344-compact2.png?"));
        assertTrue(qr.contains("amount=0"));
        assertTrue(qr.contains("addInfo=TS261120001"));
        assertTrue(qr.contains("accountName=ARES%20TOYS"));

        Map<String, Object> info = props.bankInfo("TS261120001", 350_000);
        assertEquals(true, info.get("configured"));
        assertEquals("VietinBank", info.get("bank"));
        assertEquals("TS261120001", info.get("content"));
        assertEquals(350_000L, info.get("amount"));
        assertEquals(false, info.get("autoConfirm"));
    }
}
