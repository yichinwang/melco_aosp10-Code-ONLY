package com.fca.appmanagertestapp;

import android.app.admin.DeviceAdminReceiver;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcelable;
import android.os.RemoteException;
import android.support.constraint.ConstraintLayout;
import android.support.v4.content.FileProvider;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.app.admin.DevicePolicyManager;
import android.widget.Toast;

import com.fca.appmanagertestapp.IntentReceiver.EClipDataType;
import com.fca.appmanagertestapp.testclasses.DRM;
import com.fca.appmanagertestapp.testclasses.Install;
import com.fca.appmanagertestapp.testclasses.Launcher;
import com.fca.appmanagertestapp.testclasses.RTN;
import com.fca.appmanagertestapp.testclasses.SamStatusReceiver;
import com.fca.appmanagertestapp.testclasses.Uninstall;
import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.fca.uconnectservice.IRestoreStatus;
import com.fca.uconnectservice.IRestoreStatusCallback;
import com.fca.uconnectservice.ISecondAppStsCallback;
import com.fca.uconnectservice.ISecondAppStsManager;
import com.fca.uconnectservice.ManifestReceiverEntry;
import com.fca.uconnectservice.SecondAppSts;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.fca.appmanagertestapp.Callbacks.sTextView;

public class MainActivity extends AppCompatActivity {
    /**
     * Sample implementation of a DeviceAdminReceiver.  Your controller must provide one,
     * although you may or may not implement all of the methods shown here.
     *
     * All callbacks are on the UI thread and your implementations should not engage in any
     * blocking operations, including disk I/O.
     */
    public static class DeviceAdminSampleReceiver extends DeviceAdminReceiver {
        void showToast(Context context, String msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction() == ACTION_DEVICE_ADMIN_DISABLE_REQUESTED) {
                abortBroadcast();
            }
            super.onReceive(context, intent);
        }

        @Override
        public void onEnabled(Context context, Intent intent) {
            showToast(context, "status enabled");
        }

        @Override
        public CharSequence onDisableRequested(Context context, Intent intent) {
            return "status disable warrning";
        }

        @Override
        public void onDisabled(Context context, Intent intent) {
            showToast(context, "onDisabled");
        }
    }

    public static final String PACKAGE_NAME = MainActivity.class.getPackage().getName();

    public static final String TAG = "UconnectServiceTestApp";
    public static final String TAG_CLI = "AppManagerTestAppCli";

    private static AtomicBoolean mTerminateAfterMessengerSent = new AtomicBoolean();

    HashMap<String, File> mAppsToInstall;
    ArrayList<Switch> mSwitches = new ArrayList<>();
    Switch continueOnFailSwitch;
    Switch severalSwitch;
    TextView statusTxt;
    Button buttonInstall;
    Button buttonUninstall;
    Button btnAppRtn;
    Button buttonClearPersonalData;
    Button buttonCheckLastReset;
    Button buttonCheckAvailability;
    Button buttonGetDRM;
    Button buttonNewDRM;
    Button buttonVerifyDRM;
    Button buttonSdTROff;
    EditText edtPackageName;
    private static Context sContext;
    Button buttonHmIRtn;
    Button buttonRegister2ndPartySts;
    Button buttonUnregister2ndPartySts;
    Button buttonRegMrd;
    Button buttonUnRegMrd;
    Button buttonRegRestore;
    Button buttonUnRegRestore;
    private Button buttonRequestSam;
    private ISecondAppStsManager mAppManagerService = null;
    private ISecondAppStsCallback mAppManagerCallback = null;
    private IManifestReceiverManager mManifestReceiverManager = null;
    private boolean isBound = false;
    private final Set<ISecondAppStsCallback> mAppManagerCallbackList = new HashSet<>();
    private int mRequestId;
    private String mCheckingApp;
    private DevicePolicyManager mDpm;
    private SamStatusReceiver mSamStatusReceiver;
    private IsmManager mIsmManager;

    private final ISecondAppStsCallback mSecondAppStsCallback = new ISecondAppStsCallback.Stub() {
        @Override
        public void onSecondAppStsChange(SecondAppSts[] updateStatus){
            String result = "";
            Log.w(TAG, "testApp onSecondAppStsChange");
            for (int i = 0; i < updateStatus.length; ++i) {
                String packageName = updateStatus[i].getPackageName();
                String availability = Boolean.toString(updateStatus[i].getAvailability());
                if (packageName.equals(getCheckingApp())) {
                    result = availability;
                }
                Log.i(TAG, "packageName = " + packageName + " availability=" + availability);
                sTextView.setText("packageName = " + packageName + " availability=" + availability);
            }
            if (!result.equals("")) {
                JsonUtils.setJsonResult(result);
            }
            else {
                JsonUtils.addJsonError("code", -32600);
                JsonUtils.addJsonError("message","NO PACKAGE STATE");
            }
            JsonUtils.sendJsonResponse();
        }
    };

    private final IManifestReceiverCallback mManifestReceiverCallback =
            new IManifestReceiverCallback.Stub() {
        @Override
        public void onDataListUpdated(Map entriesMap) {
            Map<String, Parcelable[]> entries = (Map<String, Parcelable[]>) entriesMap;
            if (entries.size() == 0) {
                Log.i(TAG, "IManifestReceiverCallback#onDataListUpdated: entriesMap is empty");
                JsonUtils.setJsonResult("[]");
            } else {
                StringBuilder result = new StringBuilder();
                // printed as: [packageName#className|eventName,className|eventName]
                for (Map.Entry<String, Parcelable[]> entry : entries.entrySet()) {
                    result.append("[");
                    result.append(entry.getKey()).append("#");
                    for (Parcelable parcelable : entry.getValue()) {
                        ManifestReceiverEntry mrEntry = (ManifestReceiverEntry) parcelable;
                        result.append(mrEntry.getClassName())
                                .append("|")
                                .append(mrEntry.getEventName())
                                .append(",");
                    }
                    result.deleteCharAt(result.length() - 1); // delete extra ','
                    result.append("]");
                }
                result.deleteCharAt(result.length() - 1); // delete extra ']'
                Log.i(TAG, "IManifestReceiverCallback#onDataListUpdated: "
                        + result.toString());
                JsonUtils.setJsonResult(result.toString());
            }
            JsonUtils.sendJsonResponse();
        }

        @Override
        public void onPackageDataAdded(String packageName, ManifestReceiverEntry[] entries) {
            String toPrint = packageName + "#" + Arrays.toString(entries);
            Log.i(TAG, "IManifestReceiverCallback#onPackageDataAdded: " + toPrint);
            JsonUtils.setJsonResult(toPrint);
            JsonUtils.sendJsonResponse();
        }

        @Override
        public void onPackageDataRemoved(String packageName) {
            Log.i(TAG, "IManifestReceiverCallback#onPackageDataRemoved: " + packageName);
            JsonUtils.setJsonResult(packageName);
            JsonUtils.sendJsonResponse();
        }

    };

    public static Context getContext() {
        return sContext;
    }

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mAppManagerService = ISecondAppStsManager.Stub.asInterface(service);
            Log.i(TAG, "mAppManagerService onServiceConnected");
        }
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mAppManagerService = null;
            Log.i(TAG, "mAppManagerService onServiceDisconnected");
        }
    };

    IRestoreStatus restoreStatus;
    IRestoreStatusCallback restoreStatusCallback = new IRestoreStatusCallback.Stub() {
        @Override
        public void restoreComplete(boolean b) throws RemoteException {
            String result = "restoreComplete " + b;
            Log.i(TAG, result);
            JsonUtils.setJsonResult(b?"1":"0");
            JsonUtils.sendJsonResponse();
        }
    };

    private static boolean isRestoreConnected = false;

    private final ServiceConnection RestoreConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            try {
                restoreStatus = IRestoreStatus.Stub.asInterface(service);
                restoreStatus.registerCallback(restoreStatusCallback);
            } catch (RemoteException e) {
                isRestoreConnected = false;
                JsonUtils.setJsonResult("false");
                JsonUtils.sendJsonResponse();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            try {
                restoreStatus.unregisterCallback(restoreStatusCallback);
                restoreStatus = null;
                isRestoreConnected = false;
            } catch (RemoteException e) {
                isRestoreConnected = false;
            }
        }
    };

    private ServiceConnection mManifestReceiverConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mManifestReceiverManager = IManifestReceiverManager.Stub.asInterface(service);
            Log.i(TAG, "mManifestReceiverManager onServiceConnected");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mManifestReceiverManager = null;
            Log.i(TAG, "mManifestReceiverManager onServiceDisconnected");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.i("testapp", "onCreate()");

        moveAppsToData();

        sContext = this;
        initCheckBoxes();
        initElements();

        if (mAppManagerService == null) {
            Intent it = new Intent(ISecondAppStsManager.class.getName());
            it.setComponent(new ComponentName("com.fca.uconnectservice", "com.fca.uconnectservice.AppManagerService"));
            try {
                isBound = sContext.bindService(it, connection, 0);
            } catch (SecurityException e) {
                Log.w(TAG, "SecurityException");
            }
        }

        if (mManifestReceiverManager == null) {
            Intent intent = new Intent(IManifestReceiverManager.class.getName());
            intent.setComponent(new ComponentName("com.fca.uconnectservice", "com.fca.uconnectservice.AppManagerService"));
            intent.setAction("com.fca.Uconnect.CommonApp.MANIFEST_RECEIVER_DECLARATION");
            try {
                if (!sContext.bindService(intent, mManifestReceiverConnection, 0)) {
                    Log.i(TAG, "Connection to ManifestReceiverManager failed - false");
                }
            } catch (SecurityException e) {
                Log.i(TAG, "Connection to ManifestReceiverManager failed - SecurityException");
            }
        }

        if (mSamStatusReceiver == null) {
            mSamStatusReceiver = new SamStatusReceiver(sContext);
            mSamStatusReceiver.registerSamReceiver();
        }

        if (mIsmManager == null) {
            mIsmManager = new IsmManager();
            mIsmManager.subscribe(sContext);
        }

    }

    @Override
    protected void onDestroy() {
        mSamStatusReceiver.unregisterSamReceiver();
        mIsmManager.unsubscribe(sContext);
        sContext.unbindService(connection);
        sContext.unbindService(mManifestReceiverConnection);
        sContext.unbindService(RestoreConnection);

        super.onDestroy();
    }

    protected static ComponentName getUserComponentName() {
        return new ComponentName(PACKAGE_NAME, DeviceAdminSampleReceiver.class.getName());
    }

    private void initCheckBoxes() {
        LinearLayout ll= (LinearLayout)findViewById(R.id.checkBoxLayout);
        ConstraintLayout.LayoutParams param = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT);
        //switchSeveral init
        severalSwitch = (Switch)findViewById(R.id.switchSeveral);
        //Add "CONTINUE ON FAIL" switch
        continueOnFailSwitch = new Switch(this);
        String continueOnFailSwitchName = "CONTINUE ON FAIL";
        continueOnFailSwitch.setLayoutParams(new ConstraintLayout.LayoutParams(param));
        continueOnFailSwitch.setText(continueOnFailSwitchName);
        continueOnFailSwitch.setChecked(true);
        ll.addView(continueOnFailSwitch);
        ///////////////////////
        for (Map.Entry<String, File> entry: mAppsToInstall.entrySet()){
            String switchName = entry.getKey();
            Switch checkBox = new Switch(this);
            checkBox.setLayoutParams(new ConstraintLayout.LayoutParams(param));
            checkBox.setText(switchName);
            ll.addView(checkBox);
            mSwitches.add(checkBox);
//            If you do not have screen use this
//            if (switchName == "com.infullmobile.mcintosh") {
            if (switchName == "com.fca.myservice") {
                checkBox.setChecked(true);
            }
        }
    }

    protected String getPackageName(File apk) {
        PackageManager pm = this.getPackageManager();
        PackageInfo info =
                pm.getPackageArchiveInfo(apk.getAbsolutePath(), 0);
        if (info == null) {
            return null;
        }
        return info.packageName;
    }

    public void sendAPP_RTN(){
        RTN.sendAPP_RTN();
    }

    public void sendCLEAR_PERSONAL_DATA_RTN(){
        RTN.sendCLEAR_PERSONAL_DATA();
    }

    public void sendCHECK_LAST_RESET(){
        RTN.sendCheckLastRTN();
    }

    public void sendHMI_RTN(){
        RTN.sendHMI_RTN();
    }

    public void sendSDTROFF() {
        Launcher.sendShutdownTimerRequestOff();
    }

    private void sendCheckAvailability() {
        ArrayList<String> apps = getCheckedApps();
        sendCheckAvailability(apps);
    }

    public void sendCheckAvailability(ArrayList<String> apps) {
        for (String packageName : apps) {
            sTextView.setText("Availability for " + packageName + " application is: 0x");
            setCheckingApp(packageName);
            Launcher.sendCheckAvailability(packageName);
            break;
        }
     }

    private void verifyDRM() {
        verifyDRM(edtPackageName.getText().toString());
    }

    public void verifyDRM(String app) {
        DRM.sendVerifyDRM(app);
    }

    public void newDRM() {
        DRM.newDRM();
    }

    private void getDRM() {
        final String userPackageName = edtPackageName.getText().toString();
        final String packageName = userPackageName.isEmpty() ? null : userPackageName;
        getDRM(packageName);
    }

    public void getDRM(String packageName) {
        DRM.getDRM(packageName);
    }

    public void sendUninstall(ArrayList<String> apps, String continueOnFail, boolean useClipdata,
            IntentReceiver.EClipDataType clipDataType) {
        if (useClipdata) {
            ClipData clipData;

            switch (clipDataType) {
                case EMPTY:
                    clipData = createEmptyClipData();
                    break;

                case WITH_ITEMS:
                    if (apps.isEmpty()) {
                        clipData = null;
                        Log.w(TAG, "ClipData will be null, as no apps are listed");
                    } else {
                        Iterator<String> iter = apps.iterator();
                        clipData = ClipData.newPlainText("uninstallApps", iter.next());
                        while (iter.hasNext()) {
                            clipData.addItem(new ClipData.Item(iter.next()));
                        }
                    }
                    break;

                case NULLED:
                default:
                    clipData = null;
                    break;
            }

            if (continueOnFail.equals("")) {
                Uninstall.sendUninstall(clipData);
            } else {
                Uninstall.sendUninstall(clipData, Boolean.parseBoolean(continueOnFail));
            }

        } else {
            Uninstall.sendUninstall(apps.toString().replace("[", "").replace("]", ""));
        }
    }

    private void sendUninstall() {
        if (!severalSwitch.isChecked()) {
            ArrayList<String> packageNames = new ArrayList<>();
            for (Switch sw : mSwitches) {
                if (sw.isChecked()) {
                    final String packageName = sw.getText().toString();
                    packageNames.add(packageName);
                }
            }
            sendUninstall(packageNames, String.valueOf(continueOnFailSwitch.isChecked()), true,
                    EClipDataType.WITH_ITEMS);
        } else {
            for (Switch sw : mSwitches){
                if (sw.isChecked()) {
                    final String packageName = sw.getText().toString();
                    Uninstall.sendUninstall(packageName);
                }
            }
        }
    }

    public void sendInstallUsingClipdata(ArrayList<String> apps, String continueOnFail,
            IntentReceiver.EClipDataType clipDataType) throws Resources.NotFoundException {

        Log.i(TAG_CLI, "clipdata: " + clipDataType);

        ClipData clipData;

        switch (clipDataType) {
            case EMPTY:
                clipData = createEmptyClipData();
                break;

            case WITH_ITEMS:
                try {
                    clipData = packUriToClipData(apps);
                } catch (IOException e) {
                    e.printStackTrace();
                    clipData = null;
                }
                break;

            case NULLED:
            default:
                clipData = null;
                break;
        }

        if (continueOnFail.equals("")) {
            Install.sendInstall(clipData);
        } else {
            Install.sendInstall(clipData, Boolean.parseBoolean(continueOnFail));
        }
    }

    public void sendInstallUsingUri(ArrayList<String> apps) throws Resources.NotFoundException {
        Uri uri;
        if (apps.isEmpty()) {
            uri = Uri.parse("");
        } else {
            String packageName = apps.get(0);
            File appFile = new File(Paths.get(this.getFilesDir().toString(), packageName).toString());
            uri = FileProvider.getUriForFile(this, "com.fca.appmanagertestapp", appFile);
            grantUriPermission("com.fca.uconnectservice", uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        }
        Install.sendInstall(uri);
    }

    private void sendInstall() throws Resources.NotFoundException {
        ArrayList<String> apps = getCheckedApps();
        if (severalSwitch.isChecked()) {
            sendInstallUsingUri(apps);
        } else {
            sendInstallUsingClipdata(apps, String.valueOf(continueOnFailSwitch.isChecked()),
                    EClipDataType.WITH_ITEMS);
        }
    }


    private ArrayList<String> getPackageList(ClipData incomingData) {
        ArrayList<String> result = new ArrayList<>();
        for (int i = 0; i < incomingData.getItemCount(); i++) {
            String packageName = incomingData.getItemAt(i).getText().toString();
            result.add(packageName);
        }
        return result;
    }

    private ArrayList<String> getCheckedApps() {
        ArrayList<String> apps = new ArrayList<>();
        for (Switch sw: mSwitches) {
            if (sw.isChecked()) {
                apps.add(sw.getText().toString());
            }
        }

        return apps;
    }


    private ClipData packUriToClipData(ArrayList<String> packages) throws IOException {
        ArrayList<Uri> apkUris = new ArrayList<>();

        for (final String packageName : packages) {
            File apkFile = new File(Paths.get(this.getFilesDir().toString(), packageName).toString());
            apkUris.add(FileProvider.getUriForFile(this,
                    "com.fca.appmanagertestapp",
                    apkFile));
        }

        if (apkUris.size() == 0) {
            return null;
        }

        ClipData clipData = null;
        for (Uri apkUri : apkUris) {
            grantUriPermission("com.fca.uconnectservice", apkUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if (clipData == null) {
                clipData = ClipData.newUri(this.getContentResolver(), "installApps", apkUri);
            } else {
                clipData.addItem(new ClipData.Item(apkUri));
            }
        }
        return clipData;
    }


    public void moveAppsToData() {
        File fileDir = this.getFilesDir(); // eg. /data/user/0/com.fca.aota/files/
        AssetManager am = this.getAssets();
        String[] assetFiles = null;

        try {
            assetFiles = am.list(""); //returns all files under "assets" folder
        } catch (IOException e) {
//            Log.i(TAG, "buildAllAppsData: doInBackground: " + e);
        }

        File[] apkFiles = null;
        HashMap<String, File> allApksMap = new HashMap<>();
        if (!fileDir.exists()) {
//            Log.d(TAG, "FilesDir not existed");
        } else {
//            Log.d(TAG, "FilesDir existed " + fileDir);
            apkFiles = fileDir.listFiles(new FilenameFilter() {
                @Override
                public boolean accept(File file, String name) {
                    return name.endsWith(".apk");
                }
            });
            if (apkFiles != null && apkFiles.length > 0) {
                for (File f : apkFiles) {
                    String packageName = getPackageName(f);
                    if (packageName != null) {
                        allApksMap.put(packageName, f);
                    }
                }
            }
        }

//        Log.d(TAG, "allApksMap under /files folder:" + allApksMap);
        if (assetFiles != null) {
            byte[] buffer = null;
            boolean copiedFromAssets = false;
            for (String s : assetFiles) {
//                Log.d(TAG, "assetFiles:" + s);
                if (s.endsWith(".apk") && !allApksMap.containsKey(s)) {
                    copiedFromAssets = true;
                    if (buffer == null) {
                        buffer = new byte[16384];
                    } else {
                        Arrays.fill(buffer, (byte) 0);
                    }
                    FileOutputStream fout = null;
                    try {
                        fout = this.openFileOutput(s, Context.MODE_PRIVATE);
                        //fout = new FileOutputStream("/cache/" + s);
                    } catch (FileNotFoundException e) {
//                        Log.d(TAG, "openFileOutput " + s + " exception:" + e);
                        continue;
                    }
                    int n;
                    InputStream is = null;
                    try {
                        is = am.open(s);
                    } catch (IOException e) {
//                        Log.d(TAG, "AssetManager open " + s + " exception:" + e);
                        continue;
                    }

                    try {
                        while ((n = is.read(buffer)) >= 0) {
                            fout.write(buffer, 0, n);
                        }
                        File copiedApk = this.getFileStreamPath(s);
                        if (copiedApk != null && copiedApk.exists()) {
                            String packageName = getPackageName(copiedApk);
                            if (packageName != null) {
                                allApksMap.put(packageName, copiedApk);
                            }
                        } else {
//                            Log.i(TAG, "fail to copy " + s);
                        }
                    } catch (IOException e) {
//                        Log.d(TAG, "copying APK " + s + " exception:" + e);
                    }
                }
            }

            if (copiedFromAssets) {
//                Log.d(TAG, "after copy from Assets, allApksMap under /files folder:"
//                + allApksMap);
            }
        }
        mAppsToInstall = allApksMap;
    }

    public void register2ndPartyStsListener() {
        try {
            mAppManagerService.registerSecondAppStsListener(mSecondAppStsCallback);
            mAppManagerCallbackList.add(mSecondAppStsCallback);
        }
        catch (RemoteException e) {
            Log.w(TAG, "RemoteException on register2ndPartyStsListener");
        }
    }

    public void unregister2ndPartyStsListener() {
        try {
            mAppManagerService.unregisterSecondAppStsListener(mSecondAppStsCallback);
        }
        catch (RemoteException e) {
            Log.w(TAG, "RemoteException on unregister2ndPartyStsListener");
        }
    }

    public void registerMrdListener() {
        boolean result = false;
        if (mManifestReceiverManager != null) {
            try {
                mManifestReceiverManager.registerListener(mManifestReceiverCallback);
                Log.i(TAG, "mManifestReceiverCallback registered");
                result = true;
            } catch (RemoteException | SecurityException e) {
                Log.i(TAG, "Failed to register mManifestReceiverCallback - RemoteException");
            }
        } else {
            Log.i(TAG, "Failed to register mManifestReceiverCallback - manager is null");
        }
        JsonUtils.setJsonResult(Boolean.toString(result));
        JsonUtils.sendJsonResponse();
    }

    public void unregisterMrdListener() {
        boolean result = false;
        if (mManifestReceiverManager != null) {
            try {
                mManifestReceiverManager.unregisterListener(mManifestReceiverCallback);
                Log.i(TAG, "mManifestReceiverCallback unregistered");
                result = true;
            } catch (RemoteException | SecurityException e) {
                Log.i(TAG, "Failed to unregister mManifestReceiverCallback - RemoteException");
            }
        } else {
            Log.i(TAG, "Failed to unregister mManifestReceiverCallback - manager is null");
        }
        JsonUtils.setJsonResult(Boolean.toString(result));
        JsonUtils.sendJsonResponse();
    }

    private void initElements() {
        statusTxt = (TextView)findViewById(R.id.statusTxt);
        statusTxt.requestFocus();
        sTextView = statusTxt;
        buttonInstall = (Button)findViewById(R.id.installBtn);
        buttonInstall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendInstall();
            }
        });
        buttonUninstall = (Button)findViewById(R.id.uninstallBtn);
        buttonUninstall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendUninstall();
            }
        });
        btnAppRtn = (Button)findViewById(R.id.appRtnBtn);
        btnAppRtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendAPP_RTN();
            }
        });
        buttonClearPersonalData = (Button)findViewById(R.id.clearPersonalDataBtn);
        buttonClearPersonalData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCLEAR_PERSONAL_DATA_RTN();
            }
        });
        buttonCheckLastReset = (Button)findViewById(R.id.checkLastResetBtn);
        buttonCheckLastReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCHECK_LAST_RESET();
            }
        });
        buttonCheckAvailability = (Button)findViewById(R.id.checkAvailability);
        buttonCheckAvailability.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCheckAvailability();
            }
        });
        buttonGetDRM = (Button)findViewById(R.id.btnGetDRM);
        buttonGetDRM.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getDRM();
            }
        });
        buttonNewDRM = (Button)findViewById(R.id.btnNewDRM);
        buttonNewDRM.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                newDRM();
            }
        });
        buttonVerifyDRM = (Button)findViewById(R.id.btnVerifyDRM);
        buttonVerifyDRM.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyDRM();
            }
        });
        buttonSdTROff = (Button)findViewById(R.id.ShutdownTimerRequestOffBtn);
        buttonSdTROff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendSDTROFF();
            }
        });
        edtPackageName = (EditText) findViewById(R.id.edtPackageName);
        buttonHmIRtn = (Button)findViewById(R.id.HmiRtnBtn);
        buttonHmIRtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendHMI_RTN();
            }
        });
        buttonRegister2ndPartySts = (Button)findViewById(R.id.btnRegister2ndPartySts);
        buttonRegister2ndPartySts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                register2ndPartyStsListener();
            }
        });
        buttonUnregister2ndPartySts = (Button)findViewById(R.id.btnUnregister2ndPartySts);
        buttonUnregister2ndPartySts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unregister2ndPartyStsListener();
            }
        });

        buttonRegMrd = (Button)findViewById(R.id.btnRegMrd);
        buttonRegMrd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerMrdListener();
            }
        });

        buttonUnRegMrd = (Button)findViewById(R.id.btnUnRegMrd);
        buttonUnRegMrd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unregisterMrdListener();
            }
        });

        buttonRegRestore = (Button)findViewById(R.id.btnRegRestore);
        buttonRegRestore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerRestoreListener();
            }
        });

        buttonUnRegRestore = (Button)findViewById(R.id.btnUnRegRestore);
        buttonUnRegRestore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unregisterRestoreListener();
            }
        });

        buttonRequestSam = findViewById(R.id.btnRequestSam);
        buttonRequestSam.setOnClickListener(l -> sendSamStatusRequest());
    }
    Intent restoreIntent = new Intent("com.fca.Uconnect.CommonApp.RESTORE_STATUS");
    public void unregisterRestoreListener() {
        try {
            restoreStatus.unregisterCallback(restoreStatusCallback);
            sContext.unbindService(RestoreConnection);
            isRestoreConnected = false;
            JsonUtils.setJsonResult(String.valueOf("true"));
            JsonUtils.sendJsonResponse();
        } catch (RemoteException | IllegalArgumentException e) {
            JsonUtils.setJsonResult("false");
            JsonUtils.sendJsonResponse();
        }

    }

    public void registerRestoreListener() {
        if (!isRestoreConnected) {
            isRestoreConnected = true;
            restoreIntent.setComponent(new ComponentName("com.fca.uconnectservice", "com.fca.uconnectservice.AppManagerService"));
            try {
                boolean result = sContext.bindService(restoreIntent, RestoreConnection, 0);
                JsonUtils.setJsonResult(String.valueOf(result));
                JsonUtils.sendJsonResponse();
            } catch (SecurityException e) {
                Log.w(TAG, "SecurityException");
                JsonUtils.setJsonResult("SecurityException");
            }
        } else {
            JsonUtils.setJsonResult("false");
            JsonUtils.sendJsonResponse();
        }
    }

    public boolean enableUninstall(String app) {
        if (mDpm == null)
            mDpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);

        ComponentName cn = getUserComponentName();
        boolean isAdmin = mDpm.isAdminActive(cn);


        if (isAdmin) {
            mDpm.setUninstallBlocked(cn, app, false);
        }

        return false;
    }
    public boolean disableUninstall(String app) {
        if (mDpm == null)
            mDpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);

        ComponentName cn = getUserComponentName();
        boolean isAdmin = mDpm.isAdminActive(cn);


        if (isAdmin) {
            mDpm.setUninstallBlocked(cn, app, true);
        }

        return false;
    }

    public int getRequestId() {
        return mRequestId;
    }

    public void setRequestId(int requestId) {
        this.mRequestId = requestId;
    }

    public String getCheckingApp() {
        return mCheckingApp;
    }

    public void setCheckingApp(String checkingApp) {
        this.mCheckingApp = checkingApp;
    }

    private ClipData createEmptyClipData() {
        /*
         * A constructor of the ClipData that allows creating empty objects is hidden
         * from the public SDK API.
         * To use it in the AndroidStudio build we need to involve reflection.
         * This approach satisfies both the AOSP build system and AndroidStudio.
         */
        final Constructor<?> ctor;
        try {
            ctor = Class.forName("android.content.ClipData")
                    .getConstructor(ClipDescription.class, ArrayList.class);
            final ClipDescription description = new ClipDescription("emptyClipData",
                    new String[]{ClipDescription.MIMETYPE_TEXT_URILIST});
            return (ClipData) ctor.newInstance(description, new ArrayList<ClipData.Item>());
        } catch (NoSuchMethodException | ClassNotFoundException | IllegalAccessException
                | InstantiationException | InvocationTargetException e) {
            Log.w(TAG,
                    "createEmptyClipData(): ClipData will be null due to " + e.getMessage());
            return null;
        }
    }

    public void sendSamStatusRequest() {
        if (mSamStatusReceiver != null) {
            mSamStatusReceiver.requestSamStatus();
        } else {
            Log.w(TAG, "sendSamStatusRequest: mSamStatusReceiver == null");
        }
    }

    public static void setTerminateAfterMessengerSent(boolean value) {
        mTerminateAfterMessengerSent.set(value);
        Log.i(TAG, "setTerminateAfterMessengerSent: " + value);
    }

    public static boolean getTerminateAfterMessengerSent() {
        return mTerminateAfterMessengerSent.get();
    }

}
