package com.example.visualhomingclient;

import android.app.Application;
import android.content.Context;

import com.secneo.sdk.Helper;

/**
 * Application class for DJI SDK initialization.
 * This class handles the DJI SDK Helper installation which is required
 * for proper SDK functionality.
 */
public class MApplication extends Application {

    @Override
    protected void attachBaseContext(Context paramContext) {
        super.attachBaseContext(paramContext);
        // DJI SDK Helper must be installed before SDK registration
        Helper.install(MApplication.this);
    }

}
