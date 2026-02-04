package pers.zhc.android.stcflash.utils;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;

import org.jetbrains.annotations.NotNull;

public class Common {
    private static final String TAG = Common.class.getName();

    public static void showException(@NotNull Exception e, @NotNull Activity activity) {
        e.printStackTrace();
        activity.runOnUiThread(() -> ToastUtils.show(activity, e.toString()));
    }

    public static void showException(@NotNull Exception e, Context ctx) {
        ToastUtils.show(ctx, e.toString());
    }

    public static void showException(@NotNull Exception e, Context ctx, @NotNull Handler handler) {
        e.printStackTrace();
        handler.post(() -> ToastUtils.show(ctx, e.toString()));
    }
}
