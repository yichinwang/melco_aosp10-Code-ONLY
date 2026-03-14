package com.mitsubishielectric.ahu.efw.logdogservicetest;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogLogRequest;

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
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class LogdogLogRequestActivity extends AppCompatActivity {
    public static final String FW_SERVICE_PREFIX = "com.mitsubishielectric.ahu.efw";
    public static final String LOGDOG_LOG_REQUEST_SERVICE =
        FW_SERVICE_PREFIX + ".logdogservice.LogdogLogRequestService";
    public static final String ESM_PACKAGE =
        FW_SERVICE_PREFIX + ".extendedservicemanager";
    public static final String ESM_SERVICE = ESM_PACKAGE + ".ExtSrvMngService";

    private static final String TAG = "LogdogLogRequestServiceTest";

    private static final int OUTPUT_KIND_NONE                = 0;
    private static final int OUTPUT_KIND_EXTERNALLOGGER      = 1;
    private static final int OUTPUT_KIND_USB_MEMORY          = 2;
    private static final int OUTPUT_KIND_SD_CARD             = 3;
    private static final int OUTPUT_KIND_UFS                 = 4;
    private static final int OUTPUT_KIND_STANDARD            = 9;

    private static final int PRIORITY_RESET                  = 1;
    private static final int PRIORITY_HIGH                   = 2;
    private static final int PRIORITY_LOW                    = 3;

    private ILogdogLogRequest mService = null;
    private static Toast toast;
    private TextView toast_msg;

    private final ServiceConnection mEsmServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (service != null) {
                try {
                    IExtSrvMngService esm = IExtSrvMngService.Stub.asInterface(service);
                    // Retrieve LogdogLogRequestService binder
                    IBinder binder = esm.getService(LOGDOG_LOG_REQUEST_SERVICE);
                    if (binder != null) {
                        // Get service
                        mService = ILogdogLogRequest.Stub.asInterface(binder);

                        final String msgStr = "LogdogLogRequestService binder has been obtained";
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                toast_msg.setText(msgStr);
                                toast.show();
                            }
                        });
                    } else {
                        final String msgStr = "LogdogLogRequestService not found in ESM";
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                toast_msg.setText(msgStr);
                                toast.show();
                            }
                        });
                        Log.e(TAG, "LogdogLogRequestService not found in ESM");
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
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logdoglogrequestservice);

        mService = null;
        this.createUI();
        this.bindToESM();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unbindService(mEsmServiceConnection);
        mService = null;
    }

    private int parseOutputKind(String outputKind) {
        switch (outputKind) {
            case "EXTERNALLOGGER":
                return OUTPUT_KIND_EXTERNALLOGGER;
            case "USB_MEMORY":
                return OUTPUT_KIND_USB_MEMORY;
            case "SD_CARD":
                return OUTPUT_KIND_SD_CARD;
            case "EMMC":
                return OUTPUT_KIND_UFS;
            case "STANDARD":
                return OUTPUT_KIND_STANDARD;
        }
        return OUTPUT_KIND_NONE;
    }

    private int parsePriority(String priority) {
        switch (priority) {
            case "PRIORITY_RESET":
                return PRIORITY_RESET;
            case "PRIORITY_HIGH":
                return PRIORITY_HIGH;
            case "PRIORITY_LOW":
                return PRIORITY_LOW;
        }
        return PRIORITY_RESET;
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

        toast = new Toast(LogdogLogRequestActivity.this);
        toast.setGravity(Gravity.TOP | Gravity.RIGHT, 24, 75);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);

        // SnapshotLog acquisition
        final Spinner spnSnapshotLogOutputKind =
            (Spinner)findViewById(R.id.spnSnapshotLogOutputKind_logRequest);
        final Spinner spnSnapshotLogPriority =
            (Spinner)findViewById(R.id.spnSnapshotLogPriority_logRequest);
        final Switch swhSnapshotLogIsInterrupt =
            (Switch)findViewById(R.id.swhSnapshotLogIsInterrupt_logRequest);
        final EditText txtSnapshotLogTag =
            (EditText)findViewById(R.id.txtSnapshotLogTag_logRequest);
        final Button btnRequestBackup =
            (Button)findViewById(R.id.btnRequestSnapshotLog_logRequest);
        btnRequestBackup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mService != null) {
                    try {
                        mService.requestSnapshotLog(parseOutputKind(
                            spnSnapshotLogOutputKind.getSelectedItem().toString()),
                            parsePriority(spnSnapshotLogPriority.getSelectedItem().toString()),
                            swhSnapshotLogIsInterrupt.isChecked(),
                            txtSnapshotLogTag.getText().toString());
                    } catch (RemoteException|NullPointerException|SecurityException e) {
                        Log.e(TAG, "LogdogLogRequestService.requestSnapshotLog error");
                    }
                }
            }
        });
        final Button btnBackupEventLog =
            (Button)findViewById(R.id.btnRequestSnapshotLog_bachupEventLog);
        btnBackupEventLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mService != null) {
                    try {
                        mService.backupEventLog();
                    } catch (RemoteException|NullPointerException|SecurityException e) {
                        Log.e(TAG, "LogdogLogRequestService.bachupEventLog error");
                    }
                }
            }
        });
    }
}