package com.devian.legalease;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

public class NetworkChangeReceiver extends BroadcastReceiver {

    private AlertDialog dialog;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

            if (!isConnected) {
                showNoInternetDialog(context);
            } else {
                dismissNoInternetDialog();
            }
        }
    }

    private void showNoInternetDialog(Context context) {
        if (dialog != null && dialog.isShowing()) {
            return; // Dialog is already showing
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_no_internet, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        Button buttonRetry = dialogView.findViewById(R.id.buttonRetry);
        buttonRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Optionally, you can add retry logic here
                // For now, just dismiss the dialog
                dismissNoInternetDialog();
            }
        });

        dialog = builder.create();
        dialog.show();
    }

    private void dismissNoInternetDialog() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
            dialog = null;
        }
    }
}