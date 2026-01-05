package com.mountreachsolution.librogo.MenuActiity;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.mountreachsolution.librogo.R;

public class ScanActivity extends AppCompatActivity {

    private DecoratedBarcodeView barcodeView;
    private static final int CAMERA_REQUEST_CODE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        barcodeView = findViewById(R.id.barcode_scanner);

        // 1. Check camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQUEST_CODE
            );

        } else {
            startScanning();
        }
    }

    // 2. Start scanning after permission granted
    private void startScanning() {
        barcodeView.decodeContinuous(result -> {
            if (result != null) {
                runOnUiThread(() -> {
                    barcodeView.pause();
                    showResultDialog(result.getText());
                });
            }
        });
    }

    // 3. Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_REQUEST_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startScanning(); // Permission granted → start scanner

            } else {
                Toast.makeText(this,
                        "Camera permission is required for scanning.",
                        Toast.LENGTH_LONG).show();
                finish(); // Stop activity if denied
            }
        }
    }

    // Show result dialog
    private void showResultDialog(String text) {

        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle("Scan Result");
        dialog.setMessage(text);

        dialog.setPositiveButton("Copy", (d, i) -> {
            ClipboardManager cm =
                    (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("qr_text", text);
            cm.setPrimaryClip(clip);
            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
            barcodeView.resume();
        });

        // If QR contains image URL
        if (text.startsWith("http") &&
                (text.endsWith(".jpg") || text.endsWith(".jpeg") || text.endsWith(".png"))) {

            dialog.setNeutralButton("Open Image", (d, i) -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(text));
                startActivity(intent);
                barcodeView.resume();
            });
        }

        dialog.setNegativeButton("Close",
                (d, i) -> barcodeView.resume());

        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null) barcodeView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (barcodeView != null) barcodeView.pause();
    }
}
