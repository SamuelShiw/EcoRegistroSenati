package com.ecoregistro.app.utils;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ecoregistro.app.R;

public class AlertUtils {

    private AlertUtils() {
    }

    public static void showSuccess(AppCompatActivity activity, String title, String message) {
        showDialog(activity, title, message);
    }

    public static void showError(AppCompatActivity activity, String title, String message) {
        showDialog(activity, title, message);
    }

    private static void showDialog(AppCompatActivity activity, String title, String message) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_alert_message);
        dialog.setCancelable(true);

        TextView tvTitle = dialog.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialog.findViewById(R.id.tvDialogMessage);
        Button btnAceptar = dialog.findViewById(R.id.btnDialogAceptar);

        tvTitle.setText(title);
        tvMessage.setText(message);

        btnAceptar.setOnClickListener(v -> dialog.dismiss());

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = new WindowManager.LayoutParams();
            params.copyFrom(window.getAttributes());
            params.width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            window.setAttributes(params);
        }

        dialog.show();
    }
}