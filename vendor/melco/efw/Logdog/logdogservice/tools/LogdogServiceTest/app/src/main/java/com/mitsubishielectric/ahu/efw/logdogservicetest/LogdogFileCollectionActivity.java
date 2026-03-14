package com.mitsubishielectric.ahu.efw.logdogservicetest;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagService;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollection;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollectionNotificationListener;

import androidx.appcompat.app.AppCompatActivity;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LogdogFileCollectionActivity extends AppCompatActivity {
    public static final String FW_SERVICE_PREFIX = "com.mitsubishielectric.ahu.efw";
    public static final String LOGDOG_FILE_COLLECTION_SERVICE =
        FW_SERVICE_PREFIX + ".logdogservice.LogdogFileCollectionService";
    public static final String ESM_PACKAGE =
        FW_SERVICE_PREFIX + ".extendedservicemanager";
    public static final String ESM_SERVICE = ESM_PACKAGE + ".ExtSrvMngService";

    private static final String TAG = "LogdogFileCollectionServiceTest";

    private ILogdogFileCollection mService = null;
    private boolean isListenerRegistered = false;
    private static Toast toast;
    private TextView toast_msg;
    private int listener_client_id;

    private final ILogdogFileCollectionNotificationListener mListener =
        new ILogdogFileCollectionNotificationListener.Stub() {
            @Override
            public void onBackupTriggerd(int backupid) throws RemoteException {
                final String msgStr = "onBackupTriggerd" + "\n" +
                    "\tbackupid => " + backupid;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        toast_msg.setText(msgStr);
                        toast.show();
                    }
                });
            }
        };

    private final ServiceConnection mEsmServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (service != null) {
                try {
                    IExtSrvMngService esm = IExtSrvMngService.Stub.asInterface(service);
                    // Retrieve LogdogFileCollectionService binder
                    IBinder binder = esm.getService(LOGDOG_FILE_COLLECTION_SERVICE);
                    if (binder != null) {
                        // Get service
                        mService = ILogdogFileCollection.Stub.asInterface(binder);
                        final String msgStr = "LogdogFileCollectionService binder has been obtained";
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                toast_msg.setText(msgStr);
                                toast.show();
                            }
                        });
                        // Register DiagListener
                        if ((listener_client_id = mService.registerListener(mListener, TAG)) == -1) {
                            Log.e(TAG, "LogdogFileCollectionService.registerListener error");
                            isListenerRegistered = false;
                        } else {
                            isListenerRegistered = true;
                        }
                    } else {
                        final String msgStr = "LogdogFileCollectionService not found in ESM";
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                toast_msg.setText(msgStr);
                                toast.show();
                            }
                        });
                        Log.e(TAG, "LogdogFileCollectionService not found in ESM");
                    }
                } catch (RemoteException |NullPointerException|SecurityException e) {
                    Log.e(TAG, "onServiceConnected: " + e.toString());
                }

            } else {
                Log.e(TAG, "onServiceConnected: service is empty");
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            try {
                if (isListenerRegistered) {
                    if (!mService.unregisterListener(mListener, listener_client_id)) {
                        Log.e(TAG, "LogdogFileCollectionService.unregisterListener error");
                    }
                }
            } catch (RemoteException|NullPointerException|SecurityException e) {
                Log.e(TAG, "onServiceDisconnected: " + e.toString());
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.content_logdog_file_collection);

        isListenerRegistered = false;
        mService = null;
        this.createUI();
        this.bindToESM();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unbindService(mEsmServiceConnection);
        isListenerRegistered = false;
        mService = null;
    }

    private void bindToESM() {
        Intent esmIntent = new Intent();
        esmIntent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        try {
            if (!bindService(esmIntent, mEsmServiceConnection, BIND_AUTO_CREATE)) {
                Log.e(TAG, "bindToESM: bindService error");
            }
        } catch (SecurityException e) {
            Log.e(TAG, "bindToESM: " + e.toString());
        }
    }

    private void createUI() {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast,
                (ViewGroup) findViewById(R.id.custom_toast_layout_id));
        toast_msg = layout.findViewById(R.id.text);

        toast = new Toast(LogdogFileCollectionActivity.this);
        toast.setGravity(Gravity.TOP | Gravity.RIGHT, 24, 75);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);

        final EditText txtSnapshotLogTag =
                (EditText)findViewById(R.id.txtBackupId);
        final Button btnRequestBackup =
                (Button)findViewById(R.id.btnNotifyLoggingComplete);
        btnRequestBackup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mService != null) {
                    try {
                        mService.notifyLoggingComplete(listener_client_id,
                                Integer.getInteger(txtSnapshotLogTag.getText().toString()));
                    } catch (RemoteException|NullPointerException|SecurityException e) {
                        Log.e(TAG, "LogdogFileCollectionService.requestSnapshotLog error");
                    }
                }
            }
        });
    }
}