package com.atf.shop.contracts;

import java.math.BigDecimal;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class OrderExpectationTest {
    @Test public void totalsAreFixedBeforeTheCreatedOrderIsObserved() {
        var expected = OrderExpectation.fromUi("12.35", 2);
        Assertions.assertEquals(new BigDecimal("24.70"), expected.total());
        Assertions.assertTrue(OrderExpectation.money("$24.70", expected.total()));
        for (String invalid : new String[]{"$24.71", "24.70", "$2,470", "$24.70 extra"}) {
            Assertions.assertFalse(OrderExpectation.money(invalid, expected.total()));
        }
        Assertions.assertThrows(IllegalArgumentException.class, () -> OrderExpectation.fromUi("1,234.50", 2));
        Assertions.assertThrows(IllegalArgumentException.class, () -> OrderExpectation.fromUi("0.00", 2));
    }

    @Test public void invoiceTokensRejectPrefixesAmbiguityAndDamagedIdentifiers() {
        Assertions.assertEquals("INV-202600001", OrderExpectation.invoice("Thanks for your order! INV-202600001."));
        for (String invalid : new String[]{"INV-", "prefixINV-123", "X-INV-123", "INV-1/extra", "INV-1 INV-2", "Thanks for your order!"}) {
            Assertions.assertEquals("", OrderExpectation.invoice(invalid), invalid);
        }
    }
}
