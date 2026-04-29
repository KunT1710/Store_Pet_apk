package com.example.android.data.model.appointment;

/**
 * AppointmentStatus enum - represents the status of an appointment
 */
public class AppointmentStatus {

    public static final String PENDING = "pending";
    public static final String CONFIRMED = "confirmed";
    public static final String IN_PROGRESS = "in_progress";
    public static final String COMPLETED = "completed";
    public static final String CANCELLED = "cancelled";

    private final String value;

    public AppointmentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        if (value == null) return "";
        switch (value) {
            case PENDING:
                return "Chờ xác nhận";
            case CONFIRMED:
                return "Đã xác nhận";
            case IN_PROGRESS:
                return "Đang thực hiện";
            case COMPLETED:
                return "Hoàn thành";
            case CANCELLED:
                return "Đã hủy";
            default:
                return value;
        }
    }

    public int getColor() {
        if (value == null) return 0xFF757575;
        switch (value) {
            case PENDING:
                return 0xFFFF9800;
            case CONFIRMED:
                return 0xFF2196F3;
            case IN_PROGRESS:
                return 0xFF9C27B0;
            case COMPLETED:
                return 0xFF4CAF50;
            case CANCELLED:
                return 0xFFF44336;
            default:
                return 0xFF757575;
        }
    }

    public boolean canCancel() {
        return PENDING.equals(value) || CONFIRMED.equals(value);
    }

    public boolean canConfirm() {
        return PENDING.equals(value);
    }

    public boolean canComplete() {
        return CONFIRMED.equals(value) || IN_PROGRESS.equals(value);
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        AppointmentStatus that = (AppointmentStatus) obj;
        return value != null ? value.equals(that.value) : that.value == null;
    }

    @Override
    public int hashCode() {
        return value != null ? value.hashCode() : 0;
    }
}
