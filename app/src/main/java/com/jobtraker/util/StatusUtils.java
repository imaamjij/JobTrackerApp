package com.jobtraker.util;

import com.jobtraker.R;

public final class StatusUtils {
    private StatusUtils() {
    }

    public static int getStatusColorRes(String status) {
        if (status == null) {
            return R.color.status_waiting;
        }
        switch (status) {
            case "Applied":
                return R.color.status_applied;
            case "Interview":
                return R.color.status_interview;
            case "Selected":
                return R.color.status_selected;
            case "Rejected":
                return R.color.status_rejected;
            default:
                return R.color.status_waiting;
        }
    }
}
