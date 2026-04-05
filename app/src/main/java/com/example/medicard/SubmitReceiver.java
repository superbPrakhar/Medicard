package com.example.medicard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class SubmitReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Toast.makeText(
                context,
                "Medical details submitted successfully",
                Toast.LENGTH_SHORT
        ).show();
    }
}
