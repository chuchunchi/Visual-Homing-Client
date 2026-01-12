package com.example.visualhomingclient;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import dji.common.error.DJIError;
import dji.common.error.DJISDKError;
import dji.sdk.base.BaseProduct;
import dji.sdk.sdkmanager.DJISDKManager;

/**
 * ConnectionActivity - Initial screen for DJI SDK registration and device connection.
 * This activity registers the DJI SDK and displays the connection status.
 */
public class ConnectionActivity extends AppCompatActivity {

    private TextView statusText;
    private Button openButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connection);

        statusText = findViewById(R.id.statusTextView);
        openButton = findViewById(R.id.openButton);

        // Initialize DJI SDK
        initializeDJISDK();

        // Button to verify connection status
        openButton.setOnClickListener(v -> checkConnectionStatus());
    }

    /**
     * Initializes the DJI SDK and registers the app.
     * This must be called before any DJI SDK operations.
     */
    private void initializeDJISDK() {
        DJISDKManager.getInstance().registerApp(getApplicationContext(), new DJISDKManager.SDKManagerCallback() {
            @Override
            public void onRegister(DJIError djiError) {
                if (djiError == DJISDKError.REGISTRATION_SUCCESS) {
                    showStatus("DJI SDK Registered Successfully");
                    DJISDKManager.getInstance().startConnectionToProduct();
                } else {
                    showStatus("SDK Registration Failed: " + djiError.getDescription());
                }
            }

            @Override
            public void onProductConnect(BaseProduct baseProduct) {
                String productName = (baseProduct != null) ?
                    baseProduct.getModel().getDisplayName() : "Unknown Device";
                showStatus("DJI Device Connected: " + productName);
            }

            @Override
            public void onProductDisconnect() {
                showStatus("DJI Device Disconnected");
            }

            @Override
            public void onProductChanged(BaseProduct baseProduct) {
                // Product changed, update status
            }

            @Override
            public void onComponentChange(BaseProduct.ComponentKey componentKey,
                                        dji.sdk.base.BaseComponent oldComponent,
                                        dji.sdk.base.BaseComponent newComponent) {
                // Component changed
            }

            @Override
            public void onInitProcess(dji.sdk.sdkmanager.DJISDKInitEvent djisdkInitEvent, int progress) {
                // Initialization progress
            }

            @Override
            public void onDatabaseDownloadProgress(long current, long total) {
                // Database download progress
            }
        });
    }

    /**
     * Checks if a DJI device is currently connected.
     */
    private void checkConnectionStatus() {
        BaseProduct product = DJISDKManager.getInstance().getProduct();
        if (product != null && product.isConnected()) {
            showStatus("Device is connected and ready!");
        } else {
            showStatus("No DJI device detected. Please check connection.");
        }
    }

    /**
     * Updates the status text on the UI thread.
     */
    private void showStatus(final String status) {
        runOnUiThread(() -> statusText.setText(status));
    }
}
