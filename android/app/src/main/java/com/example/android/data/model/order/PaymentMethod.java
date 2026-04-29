package com.example.android.data.model.order;

/**
 * PaymentMethod enum - payment method types
 */
public class PaymentMethod {

    public static final String CASH = "cash";
    public static final String BANK_TRANSFER = "bank_transfer";
    public static final String CREDIT_CARD = "credit_card";
    public static final String E_WALLET = "e_wallet";
    public static final String OTHER = "other";

    private final String value;

    public PaymentMethod(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        if (value == null) return "";
        switch (value) {
            case CASH:
                return "Tiền mặt";
            case BANK_TRANSFER:
                return "Chuyển khoản";
            case CREDIT_CARD:
                return "Thẻ tín dụng";
            case E_WALLET:
                return "Ví điện tử";
            case OTHER:
                return "Khác";
            default:
                return value;
        }
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PaymentMethod that = (PaymentMethod) obj;
        return value != null ? value.equals(that.value) : that.value == null;
    }

    @Override
    public int hashCode() {
        return value != null ? value.hashCode() : 0;
    }
}
