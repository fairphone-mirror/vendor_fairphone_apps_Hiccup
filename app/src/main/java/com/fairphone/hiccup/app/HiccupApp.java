package com.fairphone.hiccup.app;

import android.app.Application;

public class HiccupApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        HiccupUtil.LOG("HiccupApp is alive!");
        HiccupUtil.registerNetworkChangeReceiver(this);
    }
}
