package com.hh.app.libbase.common;

import static android.app.Activity.RESULT_CANCELED;

import android.app.Activity;
import android.content.IntentSender;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;

public class InAppUpdate {

    private final Activity parentActivity;

    private AppUpdateManager appUpdateManager;

    private final View viewContent;

    private int appUpdateType;
    private final int MY_REQUEST_CODE = 500;

    public InAppUpdate(Activity activity, int appUpdateType, View viewContent) {
        this.parentActivity = activity;
        this.viewContent = viewContent;
        this.appUpdateType = appUpdateType;
        appUpdateManager = AppUpdateManagerFactory.create(parentActivity);
    }

    private final InstallStateUpdatedListener stateUpdatedListener = installState -> {
        if (installState.installStatus() == InstallStatus.DOWNLOADED) {
            if (appUpdateType == AppUpdateType.FLEXIBLE) {
                popupSnackBarForCompleteUpdate();
            } else if (appUpdateType == AppUpdateType.IMMEDIATE) {
                appUpdateManager.completeUpdate();
            }
        }
    };

    public void checkForAppUpdate() {
        appUpdateManager.getAppUpdateInfo().addOnSuccessListener(info -> {
            boolean isUpdateAvailable = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE;
            boolean isUpdateAllowed = info.isUpdateTypeAllowed(appUpdateType);

            if (isUpdateAvailable && isUpdateAllowed) {
                try {
                    appUpdateManager.startUpdateFlowForResult(info, appUpdateType, parentActivity, MY_REQUEST_CODE);
                } catch (IntentSender.SendIntentException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        appUpdateManager.registerListener(stateUpdatedListener);
    }

    public void onActivityResult(int requestCode, int resultCode) {
        if (requestCode == MY_REQUEST_CODE) {
            if (resultCode == RESULT_CANCELED) {
                Toast.makeText(parentActivity.getApplicationContext(), "Next time update", Toast.LENGTH_LONG).show();
            } else if (resultCode != AppCompatActivity.RESULT_OK) {
                checkForAppUpdate();
            }
        }
    }

    private void popupSnackBarForCompleteUpdate() {
        Snackbar.make(viewContent, "An update has just been downloaded.", Snackbar.LENGTH_INDEFINITE).setAction("RESTART", view -> {
            if (appUpdateManager != null) {
                appUpdateManager.completeUpdate();
            }
        }).show();
    }

    public void onResume() {
        if (appUpdateManager != null) {
            appUpdateManager.getAppUpdateInfo().addOnSuccessListener(info -> {
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    if (appUpdateType == AppUpdateType.FLEXIBLE) {
                        popupSnackBarForCompleteUpdate();
                    } else if (appUpdateType == AppUpdateType.IMMEDIATE) {
                        appUpdateManager.completeUpdate();
                    }
                }
            });
        }
    }

    public void onDestroy() {
        if (appUpdateManager != null) {
            appUpdateManager.unregisterListener(stateUpdatedListener);
        }
    }

}