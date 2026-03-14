/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.example.ecucertonlinemngdummyapp;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr.ECUCertOnlineServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class MainActivity extends Activity {

    private static final String TAG = "TestECUCertOnlineManager";
    private ServiceConnection mESMServiceConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        Button getECUCertChainInstallStatus = new Button(this);
        getECUCertChainInstallStatus.setText("getECUCertChainInstallStatus");
        getECUCertChainInstallStatus.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertOnlineServiceManager ecuCertOnlineManager =
                                ECUCertOnlineServiceManager.getInstance();
                        try {
                            CertChainInstallStatus status =
                                    ecuCertOnlineManager.getInstallationStatus();
                            Log.i(TAG, "Installation status: " + status);
                        } catch (RemoteException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button raiseDTC = new Button(this);
        raiseDTC.setText("raiseDTC");
        raiseDTC.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertOnlineServiceManager ecuCertOnlineManager =
                                ECUCertOnlineServiceManager.getInstance();
                        try {
                            boolean res = ecuCertOnlineManager.raiseDTC();
                            Log.i(TAG, "raiseDTC operation result: " + res);
                        } catch (RemoteException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button getECUIdentityNumber = new Button(this);
        getECUIdentityNumber.setText("getECUIdentityNumber");
        getECUIdentityNumber.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertOnlineServiceManager ecuCertOnlineManager =
                                ECUCertOnlineServiceManager.getInstance();
                        try {
                            String id = ecuCertOnlineManager.getECUIdentityNumber();
                            Log.i(TAG, "ECU ID: " + id);
                        } catch (RemoteException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        try {
            connectToEsmService();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        layout.addView(getECUCertChainInstallStatus);
        layout.addView(getECUIdentityNumber);
        layout.addView(raiseDTC);
        setContentView(layout);
    }

    private void connectToECUCertervice() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertOnlineServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to ECUCertService");
        }
    }

    private void connectToEsmService() throws InterruptedException {
        Lock lock = new ReentrantLock();
        Condition condition = lock.newCondition();
        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        lock.lock();
        try {
            mESMServiceConnection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder binder) {
                            lock.lock();
                            try {
                                if (binder != null) {
                                    Log.i(TAG, "Connected to ESM");
                                    ExtSrvManager.setBinder(binder);
                                    connectToECUCertervice();
                                    condition.signal();
                                }
                            } finally {
                                lock.unlock();
                            }
                        }

                        public void onServiceDisconnected(ComponentName name) {
                            Log.i(TAG, "Disconnected from ESM");
                        }
                    };
            getApplicationContext().bindService(intent, mESMServiceConnection, BIND_AUTO_CREATE);
            condition.await(1, TimeUnit.MINUTES);
        } finally {
            lock.unlock();
        }
    }
}
