package com.tumbuhkembang;

import android.app.Application;
import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class TumbuhKembangApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Load the SQLCipher native library for encrypted database support
        System.loadLibrary("sqlcipher");
    }
}
