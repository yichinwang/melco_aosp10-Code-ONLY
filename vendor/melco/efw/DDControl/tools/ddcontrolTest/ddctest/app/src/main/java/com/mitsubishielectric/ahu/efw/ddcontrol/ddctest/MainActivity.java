package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.DRIVER_DISTRACTION_CONTROL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends Activity implements View.OnClickListener {
    private static final String TAG = "ddctest.MainActivity";
    private ExtSrvManager mExtSrvManager;
    private ListenerManager mListenerManager;
    private CpuComClient mCpuComClient;
    private Activity thisReference;
    private DdcDisabler mDdcDisabler;
    private TimerTask mTimerTask;
    private Timer mTimer = new Timer();
    private static final long TIMER_PERIOD_MS = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    @Override
    protected void onStart() {
        super.onStart();
        thisReference = this;
    }

    private ServiceConnection mEsmConnection =
            new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    Log.d(TAG, "Succesfully connected to ESM");
                    ExtSrvManager.setBinder(service);
                    mExtSrvManager = ExtSrvManager.getInstance();
                    IBinder ddcontrolBinder =
                            mExtSrvManager.getService(DRIVER_DISTRACTION_CONTROL_SERVICE);
                    if (ddcontrolBinder != null) {
                        DdControlServiceManager.setBinder(ddcontrolBinder);
                        mListenerManager =
                                new ListenerManager(
                                        DdControlServiceManager.getInstance(), thisReference);
                        DDControlDiagnosticManager.setBinder(ddcontrolBinder);
                        mDdcDisabler =
                                new DdcDisabler(
                                        DDControlDiagnosticManager.getInstance(), thisReference);
                        TextView ddcText = findViewById(R.id.DDCBound);
                        ddcText.setText("Successfully connected to DDC");
                    } else {
                        Toast.makeText(
                                        getApplicationContext(),
                                        "DDControl Not Found in ESM!",
                                        Toast.LENGTH_SHORT)
                                .show();
                    }
                    IBinder cpucomBinder = mExtSrvManager.getService(CPU_COM_SERVICE);
                    if (cpucomBinder != null) {
                        CpuComManager.setBinder(cpucomBinder);
                        mCpuComClient =
                                new CpuComClient(CpuComManager.getInstance(), thisReference);
                        TextView cpuText = findViewById(R.id.CpuComBound);
                        cpuText.setText("Successfully connected to CPUCOM");

                        mTimerTask = new DdControlTimerTask(mCpuComClient);
                        mTimer.scheduleAtFixedRate(mTimerTask, 0, TIMER_PERIOD_MS);
                    } else {
                        Toast.makeText(
                                        getApplicationContext(),
                                        "CPUCOM not Found in ESM!",
                                        Toast.LENGTH_SHORT)
                                .show();
                    }
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    Log.d(TAG, "Disconnected from ESM");
                }
            };

    private void bindESM() {
        Intent eSmIntent = new Intent();
        eSmIntent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        bindService(eSmIntent, mEsmConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onClick(View view) {
        bindESM();
    }
}
