package com.atf.shop.validation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/** Price and quantity are fixed before cart/payment observations are inspected. */
public record OrderExpectation(BigDecimal unitPrice, int quantity) {
    private static final Pattern INVOICE = Pattern.compile("(?<![\\p{L}\\p{N}_-])INV-\\S+");

    public OrderExpectation {
        unitPrice = unitPrice.setScale(2, RoundingMode.UNNECESSARY);
        if (unitPrice.signum() <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Order price and quantity must be positive");
        }
    }

    public static OrderExpectation fromUi(String price, int quantity) {
        if (price == null || !price.strip().matches("[0-9]+(?:\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Shop price is not an ungrouped decimal");
        }
        return new OrderExpectation(new BigDecimal(price.strip()), quantity);
    }

    public BigDecimal total() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    public static boolean money(String actual, BigDecimal expected) {
        return actual != null && actual.strip().matches("\\$[0-9]+(?:\\.[0-9]{1,2})?")
                && new BigDecimal(actual.strip().substring(1)).compareTo(expected) == 0;
    }

    public static String invoice(String confirmation) {
        if (confirmation == null) {
            return "";
        }
        var tokens = INVOICE.matcher(confirmation);
        if (!tokens.find()) {
            return "";
        }
        String invoice = tokens.group().replaceFirst("[.,;:!?]+$", "");
        return !invoice.matches("INV-[\\p{L}\\p{N}_-]+") || tokens.find() ? "" : invoice;
    }
}
