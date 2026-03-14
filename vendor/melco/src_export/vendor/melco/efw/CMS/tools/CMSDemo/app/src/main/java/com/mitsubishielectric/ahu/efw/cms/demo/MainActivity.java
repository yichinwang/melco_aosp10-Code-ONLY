package com.mitsubishielectric.ahu.efw.cms.demo;

import static com.mitsubishielectric.ahu.efw.cms.demo.Constants.LogCatTags.TAG_DEMO;
import static com.mitsubishielectric.ahu.efw.cms.demo.DemoUtils.checkObjectLink;

import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;

import com.mitsubishielectric.ahu.efw.cms.Receiver;
import com.mitsubishielectric.ahu.efw.cms.cmstestapp.CmsWrapper;
import com.mitsubishielectric.ahu.efw.cms.cmstestapp.PersistentListenerService;
import com.mitsubishielectric.ahu.efw.cms.demo.adapters.device.RVAdapter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiParameter;

import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final LogCMS mLog = new LogCMS(
            MainActivity.class.getSimpleName(),
            TAG_DEMO);

    private ConnectionManagementServiceManager cmsManager = null;
    private RVAdapter mListAdapter = new RVAdapter(Collections.emptyList());
    private CMSListener mCmsListener = new CMSListener(this);
    private Handler mHandler = new Handler();

    private ServiceConnection mEsmServiceConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (!checkObjectLink(binder, "binder", "onServiceConnected", mLog)) return;
            mLog.d("onServiceConnected: ESM started");

            ExtSrvManager.setBinder(binder);
            IBinder cmsBinder = ExtSrvManager.getInstance().getService(Const.CMS_SERVICE);
            ConnectionManagementServiceManager.setBinder(cmsBinder);

            IBinder vpsReaderBinder = ExtSrvManager
                    .getInstance()
                    .getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            VehicleConfigManager.setReaderBinder(vpsReaderBinder);

            cmsManager = ConnectionManagementServiceManager.getInstance();
            cmsManager.registerListener(mCmsListener.getCmsListener());
            Intent ps = new Intent();
            ps.setClass(MainActivity.this, PersistentListenerService.class);
            MainActivity.this.startForegroundService(ps);
            registerReceiver();
        }

        public void onServiceDisconnected(ComponentName name) {
            mLog.d("MainActivity onServiceDisconnected");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        bindAllService();
    }

    @Override
    protected void onStart() {
        super.onStart();


        final Button btLast = findViewById(R.id.btLast);
        if (btLast != null) {
            btLast.setOnClickListener(v -> {
                Intent intLast = new Intent(MainActivity.this, TestLastCase.class);
                startActivity(intLast);
            });
        }

        final Button btMerge = findViewById(R.id.btMerge);
        if (btMerge != null) {
            btMerge.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, FunctionTab.class);
                startActivity(intent);
            });
        }

        final Button btGetDeviceInfo = findViewById(R.id.btGetDeviceInfoList);
        if (btGetDeviceInfo != null) {
            btGetDeviceInfo.setOnClickListener(v -> {
                List<DeviceInformation> deviceInformationList = cmsManager.getDevices();
                updateDevicesList(deviceInformationList);
            });
        }

        final Button btGetWifiParameter = findViewById(R.id.btGetWifiParameter);
        if (btGetWifiParameter != null) {
            btGetWifiParameter.setOnClickListener(view -> {
                WifiParameter wifiParameter = cmsManager.getWifiParameter();
                if (wifiParameter != null) {
                    mLog.e("MainActivity WifiParameter = " + wifiParameter.toString());
                } else {
                    mLog.e("MainActivity WifiParameter is null");
                }
            });
        }

        final EditText editChannel = findViewById(R.id.editChannel);
        final Button btProjectionChannel = findViewById(R.id.btProjectionChannel);
        IConnectionManagementServiceCallback callback
                = new IConnectionManagementServiceCallback.Stub() {
            @Override
            public void onFinish(int i) {
                mLog.d("MainActivity setProjectionChannelForDebug result=" + i);
            }
        };
        if (btProjectionChannel != null && editChannel != null) {
            btProjectionChannel.setOnClickListener(v -> {
                if (!TextUtils.isEmpty(editChannel.getText())) {
                    int channel = Integer.parseInt(editChannel.getText().toString());
                    cmsManager.setProjectionChannelForDebug(channel, callback);
                }
            });
        }

        findViewById(R.id.btTestCases).setOnClickListener(l -> openTestCasesActivity());

        findViewById(R.id.btCMSRefresh).setOnClickListener(l -> openCMSRefreshActivity());

    }

    private void openTestCasesActivity() {
        Intent intent = new Intent(MainActivity.this, TestCaseActivity.class);
        startActivity(intent);
    }

    private void openCMSRefreshActivity() {
        Intent intent = new Intent(MainActivity.this, CMSRefreshActivity.class);
        startActivity(intent);
    }

    public void updateDevicesList(List<DeviceInformation> list) {
        mHandler.post(() -> {
            RecyclerView rv = findViewById(R.id.rvDeviceInformation);
            rv.setHasFixedSize(true);
            LinearLayoutManager llm = new LinearLayoutManager(getApplicationContext());
            rv.setLayoutManager(llm);

            rv.setAdapter(mListAdapter);

            mListAdapter.updateList(list);
            mListAdapter.notifyDataSetChanged();
        });
    }

    private void connectToEsm() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE));

        bindService(intent, mEsmServiceConnection, BIND_AUTO_CREATE);
    }

    private void bindAllService() {
        mLog.d("bindService call T=" + Thread.currentThread().getId() + " P=" + Process.myPid());
        connectToEsm();
    }

    void registerReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("com.mitsubishielectric.ahu.efw.cms.intent.action.TEST");
        Receiver r = new Receiver(new CmsWrapper());
        this.registerReceiver(r, filter);
    }
}


