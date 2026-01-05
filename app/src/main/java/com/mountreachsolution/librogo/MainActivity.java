package com.mountreachsolution.librogo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;



import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    ImageView logo;

    SharedPreferences studentSession;
    SharedPreferences lockPrefs;

    String savedPin;
    boolean isPinEnabled, isFingerprintEnabled;
    String lockType;

    Executor executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logo = findViewById(R.id.iv_splash_logo);
        logo.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.fade_in));

        studentSession = getSharedPreferences("studentSession", MODE_PRIVATE);
        lockPrefs = getSharedPreferences("AppLock", MODE_PRIVATE);

        // Load lock settings saved earlier
        savedPin = lockPrefs.getString("pinCode", "");
        isPinEnabled = lockPrefs.getBoolean("is_pin_enabled", false);
        isFingerprintEnabled = lockPrefs.getBoolean("is_fingerprint_enabled", false);
        lockType = lockPrefs.getString("lockType", "none");

        executor = ContextCompat.getMainExecutor(this);

        // Splash delay
        new Handler().postDelayed(this::processLoginAndLock, 5000);
    }

    private void processLoginAndLock() {

        // Check login status
        String isLogin = studentSession.getString("isLogin", "false");

        if (!isLogin.equals("true")) {
            startActivity(new Intent(MainActivity.this, WelcomeActivity.class));
            finish();
            return;
        }

        // If logged in → now check lock type
        switch (lockType) {

            case "fingerprint":
                authenticateFingerprint();
                break;

            case "pin":
                showPinVerificationDialog();
                break;

            default:
                goToHome();
                break;
        }
    }

    // =========================================================================
    // FINGERPRINT AUTH
    // =========================================================================
    private void authenticateFingerprint() {

        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuth = biometricManager.canAuthenticate();

        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {

            // fallback to PIN if exists
            if (isPinEnabled) {
                showPinVerificationDialog();
                return;
            }

            goToHome();
            return;
        }

        BiometricPrompt.AuthenticationCallback callback =
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        goToHome();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Toast.makeText(MainActivity.this,
                                "Fingerprint not recognized", Toast.LENGTH_SHORT).show();
                    }
                };

        BiometricPrompt biometricPrompt =
                new BiometricPrompt(this, executor, callback);

        BiometricPrompt.PromptInfo promptInfo =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Unlock LibroGo")
                        .setSubtitle("Use fingerprint to continue")
                        .setNegativeButtonText("Cancel")
                        .build();

        biometricPrompt.authenticate(promptInfo);
    }

    // =========================================================================
    // PIN AUTH
    // =========================================================================
    private void showPinVerificationDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter 4-digit PIN");
        builder.setCancelable(false);

        final EditText pinInput = new EditText(this);
        pinInput.setHint("Enter PIN");
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        builder.setView(pinInput);

        builder.setPositiveButton("Verify", (dialog, which) -> {

            String enteredPin = pinInput.getText().toString().trim();

            if (enteredPin.equals(savedPin)) {
                goToHome();
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                showPinVerificationDialog(); // retry
            }
        });

        builder.show();
    }

    // =========================================================================
    // GO TO HOME
    // =========================================================================
    private void goToHome() {
        startActivity(new Intent(MainActivity.this, HomePage.class));
        finish();
    }
}
