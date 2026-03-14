package com.siriusxm.svcsxedl;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;
import android.widget.Toast;

import com.sxm.sxedl.SxeDlSvc;
import com.siriusxm.jrom.R;

import java.io.File;
import java.util.HashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SxeDlService extends Service implements SxeResourcesGenerator.StateListener, FtdiProxy.UsbInterfaceInitializer {
    private static final String TAG = "SxeDlService";

    private static final String DEFAULT_DEVICE_PATH = "403;6010;0";
    private static final String DEFAULT_DATA_SERVICES = "";
    private static final String DEFAULT_SERVER = "";
    private static final String NOTIFICATION_CHANNEL = "SXMDLNCHAN";

    private Semaphore mRunningSem = new Semaphore(1);
    private NotificationManager mNotificationMgr;
    private Handler mToastHandler = new Handler();

    class ProtocolInfo {
        public String protocol;
        public String address;
    }

    static class UsbDevInfo {
        public int usbAccVid = -1;
        public int usbAccPid = -1;
        public int usbAccDevIdx = -1;
    }

    static class Params implements Parcelable {
        public Params() {
        }

        public Params(Parcel in) {
            devType = DeviceType.valueOf(DeviceType.class, in.readString());
            resourcesDir = in.readString();
            devicePath = in.readString();
            dataServices = in.readString();
            server = in.readString();
            ipDir = in.readString();
            resourcesForceGen = in.readInt() != 0;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(devType.toString());
            dest.writeString(resourcesDir);
            dest.writeString(devicePath);
            dest.writeString(dataServices);
            dest.writeString(server);
            dest.writeString(ipDir);
            dest.writeInt(resourcesForceGen ? 1 : 0);
        }

        public static final Parcelable.Creator<Params> CREATOR = new Parcelable.Creator<Params>() {
            public Params createFromParcel(Parcel in) {
                return new Params(in);
            }

            public Params[] newArray(int size) {
                return new Params[size];
            }
        };

        enum DeviceType {
            USB_ACCESSORY,
            UART,
            SOCKET,
            DYNO
        }

        DeviceType devType = DeviceType.SOCKET;

        public String resourcesDir = "";
        public String devicePath = DEFAULT_DEVICE_PATH;
        public String dataServices = DEFAULT_DATA_SERVICES;
        public String server = DEFAULT_SERVER;
        public String ipDir = "";
        public Boolean resourcesForceGen = false;
        public ProtocolInfo protocolInfo;

        @Override
        public String toString() {
            switch (devType) {
                case USB_ACCESSORY:
                    return "USB dev=" + devicePath + " resDir=" + resourcesDir + " -ds=" + dataServices + " server=" + server + " ipDir=" + ipDir;
                case UART:
                    return "UART dev=" + devicePath + " resDir=" + resourcesDir + " -ds=" + dataServices + " server=" + server + " ipDir=" + ipDir;
                case SOCKET:
                    return "SOCKET dev=" + devicePath + " resDir=" + resourcesDir + " -ds=" + dataServices + " server=" + server + " ipDir=" + ipDir;
                case DYNO:
                    return "DYNO dev=" + devicePath + " resDir=" + resourcesDir + " -ds=" + dataServices + " server=" + server + " ipDir=" + ipDir;
            }
            return super.toString();
        }
    }

    public SxeDlService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private FtdiProxy mProxy = null;

    private static final String ACTION_USB_PERMISSION = "com.siriusxm.svcsxedl.USB_PERMISSION";

    private static class UsbPermissionRequest {
        private CountDownLatch mLatch = new CountDownLatch(1);
        private boolean mPermissionGranted = false;
        private final Context mContext;

        public UsbPermissionRequest(Context ctx) {
            mContext = ctx;
        }

        private class UsbPermissionReceiver extends BroadcastReceiver {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (ACTION_USB_PERMISSION.equals(action)) {
                    synchronized (this) {
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            Log.i(TAG, "Permission granted for USB device");
                            mPermissionGranted = true;
                        } else {
                            Log.w(TAG, "Permission denied for USB device");
                            mPermissionGranted = false;
                        }
                        mLatch.countDown();
                    }
                }
            }
        }

        public boolean requestUsbPermission(UsbDevice dev) {
            IntentFilter filter = new IntentFilter(ACTION_USB_PERMISSION);
            UsbPermissionReceiver receiver = new UsbPermissionReceiver();
            mContext.registerReceiver(receiver, filter);
            UsbManager usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
            usbManager.requestPermission(dev, PendingIntent.getBroadcast(mContext, 0, new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_UPDATE_CURRENT));
            try {
                mLatch.await();
                return mPermissionGranted;
            } catch (InterruptedException e) {
                Log.w(TAG, "Waiting for USB permission interrupted");
                return false;
            } finally {
                mContext.unregisterReceiver(receiver);
            }
        }
    }

    private final BroadcastReceiver mPowerdownReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (Intent.ACTION_SHUTDOWN.equals(action) || "android.intent.action.QUICKBOOT_POWEROFF".equals(action)) {
                Log.i(TAG, "System shutting down");
                stopDl();
            }
        }
    };


    private boolean requestUsbPermission(UsbDevice dev) {
        UsbPermissionRequest request = new UsbPermissionRequest(this);
        return request.requestUsbPermission(dev);
    }

    SxeResourcesGenerator mGenerator = null;
    Thread mSxeDlMainJavaThread = null;


    @Override
    public int initializeUsb(String dev) {
        return initializeUSBAccessory(dev);
    }

    protected int initializeUSBAccessory(String devicePath) {
        UsbDevInfo di = new UsbDevInfo();
        if(parseUsbAccDeviceString(devicePath, di) == false) {
            return -1;
        }

        int ftdiLocation = -1;
        UsbDevice device = null;
        // look for USB device attached
        UsbManager usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> devList = usbManager.getDeviceList();
        if (devList != null && devList.size() > 0) {
            for (UsbDevice dev : devList.values()) {
                if (dev.getVendorId() == di.usbAccVid && dev.getProductId() == di.usbAccPid) {
                    if(dev.getInterfaceCount() > di.usbAccDevIdx) {
                        device = dev;
                        int devId = dev.getDeviceId();
                        // this formula is from FT_Device
                        ftdiLocation = devId << 4 | (dev.getInterface(di.usbAccDevIdx).getId() + 1) & 0xf;
                        Log.i(TAG, "Found requested USB device " + devicePath + " devId=" + devId + " ftdiLocation=" + ftdiLocation);
                        break;
                    }
                }
            }
            if(device == null) {
                Log.w(TAG, "Device not found " + devicePath);
                final String msg = getString(R.string.device_not_found, devicePath);
                mToastHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(SxeDlService.this, msg, Toast.LENGTH_SHORT).show();
                    }
                });
                return -1;
            }
        } else {
            Log.w(TAG, "Empty or null device list");

            mToastHandler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(SxeDlService.this, R.string.empty_dev_list, Toast.LENGTH_SHORT).show();
                }
            });
            return -1;
        }
        boolean granted = requestUsbPermission(device);
        if(granted == false) {
            return -1;
        }

        return ftdiLocation;
    }

    private void startDl(final Params p) {
        if (mRunningSem.tryAcquire()) {
            mGenerator = new SxeResourcesGenerator(SxeDlService.this, getAssetsTmpDir(), p.resourcesDir, getSxeVersion());
            mGenerator.setStateListener(SxeDlService.this);

            startForeground(1, getNotification(null));

            mSxeDlMainJavaThread = new Thread() {
                @Override
                public void run() {
                    try {
                        if(mGenerator.generate(p.dataServices, p.resourcesForceGen) == false) {
                            Log.w(TAG, "SXe resources generation failed");
                            return;
                        }

                        mNotificationMgr.notify(1, getNotification(null));

                        String devicePath = p.devicePath;
                        if(p.devType == Params.DeviceType.USB_ACCESSORY || 
                          (p.protocolInfo != null && p.protocolInfo.protocol.compareTo("usbacc") == 0)) {
                            // create FTDI proxy
                            if (mProxy == null) {
                                mProxy = new FtdiProxy(SxeDlService.this,SxeDlService.this);

                            }

                            if(p.devType == Params.DeviceType.DYNO) {
                                devicePath = p.protocolInfo.protocol + "://" + devicePath;
                            }

                        }

                        boolean r = startConvLayer(p.devType.toString(), devicePath, p.resourcesDir, p.dataServices, p.server, p.ipDir);
                        Log.i(TAG, "Native conv layer exited with " + r);

                        stopForeground(true);

                    } catch (Throwable thr) {
                        Log.e(TAG, "Something wrong happened during execution in SXe run thread");
                        thr.printStackTrace();
                    } finally {
                        stopForeground(true);
                        mRunningSem.release();
                    }
                }
            };
            mSxeDlMainJavaThread.setName("sxeDlMainJavaTh");
            mSxeDlMainJavaThread.start();
        } else {
            Log.i(TAG, "Attempt to start service while it seems to be running");
            // redeliver current sxe baselines status to cover the case when application was started after service
            synchronized(SxeDlService.this) {
                Intent i = new Intent(SxeDlSvc.ACTION_SXE_RESOURCES_STATUS);
                i.putExtra(SxeDlSvc.SXE_RESOURCES_STATUS_EXTRA, mSxeBaselinesStatus);
                sendBroadcast(i);
            }
        }
    }

    private String getAssetsTmpDir() {
        return getFilesDir().getAbsolutePath() + File.separator + "tmp" + File.separator;
    }

    private String getResourcesDefaultDir() {
        return getFilesDir().getAbsolutePath() + File.separator + "resources" + File.separator;
    }

    private String mSxeBaselinesStatus = SxeDlSvc.SXE_RESOURCES_STATUS_EXTRACTING;

    @Override
    public void onStateChange(SxeResourcesGenerator.State state, String info) {
        String status = "";
        switch(state) {
            case EXTRACTING:
                mNotificationMgr.notify(1, getNotification(getResources().getString(R.string.extracting, info)));
                status = SxeDlSvc.SXE_RESOURCES_STATUS_EXTRACTING;
                break;
            case GENERATING:
                mNotificationMgr.notify(1, getNotification(getResources().getString(R.string.generatingSxeResources)));
                status = SxeDlSvc.SXE_RESOURCES_STATUS_GENERATING;
                break;
            case READY:
            case UP_TO_DATE:
                status = SxeDlSvc.SXE_RESOURCES_STATUS_READY;
                break;
            case ERROR:
                status = SxeDlSvc.SXE_RESOURCES_STATUS_ERROR;
                break;
        }
        synchronized(SxeDlService.this) {
            mSxeBaselinesStatus = status;
        }
        if(state != SxeResourcesGenerator.State.EXTRACTING || info == null) {
            Intent i = new Intent(SxeDlSvc.ACTION_SXE_RESOURCES_STATUS);
            i.putExtra(SxeDlSvc.SXE_RESOURCES_STATUS_EXTRA, status);
            sendBroadcast(i);
        }
    }

    private boolean parseUsbAccDeviceString(String devicePath, UsbDevInfo p) {
        // parse device string
        ProtocolInfo pi = getDynoProtocol(devicePath);
        if(pi != null) {
             devicePath = pi.address;
        }

        try {
            String[] parts = devicePath.split(";");
            if (parts.length < 3) {
                Log.e(TAG, "Invalid value for device param");
                return false;
            }

            p.usbAccVid = Integer.parseInt(parts[0], 16);
            p.usbAccPid = Integer.parseInt(parts[1], 16);
            p.usbAccDevIdx = Integer.parseInt(parts[2], 16);

        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid value '" + devicePath + "' for device param");
            return false;
        }
        return true;
    }

    private ProtocolInfo getDynoProtocol(String address) {
        final String regexp = "^[a-zA-Z]+:\\/\\/";
        Pattern pattern = Pattern.compile(regexp);
        Matcher matcher = pattern.matcher(address);
        String protocol;
        String addr;
        ProtocolInfo protocolinfo = null;
        if(matcher.find() == true) {
            String result = matcher.group();
            int index = result.indexOf(":");
            protocol = result.substring(0, index);
            addr = address.substring(index + 3 /*skip '://' */, address.length());
            protocolinfo = new ProtocolInfo();
            protocolinfo.protocol = protocol;
            protocolinfo.address = addr;
        } else {
            Log.i(TAG, "Dyno protocol not found for the address: " + address);
        }
        return protocolinfo;
    }
    private Params parseStartIntent(Intent intent) {
        Params p = new Params();

        p.devicePath = intent.getStringExtra(SxeDlSvc.EXTRA_DEVICE_PATH);
        if(p.devicePath == null) {
            p.devicePath = DEFAULT_DEVICE_PATH;
        }
        p.resourcesDir = intent.getStringExtra(SxeDlSvc.EXTRA_RES_DIR);
        if(p.resourcesDir == null) {
            p.resourcesDir = getResourcesDefaultDir();
        }
        p.resourcesForceGen = intent.getBooleanExtra(SxeDlSvc.EXTRA_RES_FORCE_GEN, false);
        p.dataServices = intent.getStringExtra(SxeDlSvc.EXTRA_DATA_SERVICES);
        if(p.dataServices == null) {
            p.dataServices = DEFAULT_DATA_SERVICES;
        }        
        p.server = intent.getStringExtra(SxeDlSvc.EXTRA_SERVER);
        if(p.server == null) {
            p.server = DEFAULT_SERVER;
        }
        p.ipDir = intent.getStringExtra(SxeDlSvc.EXTRA_IP_DIR);
        if(p.ipDir == null) {
            p.ipDir = getResourcesDefaultDir();
        }

        p.protocolInfo = getDynoProtocol(p.devicePath);  /*example: ip://172.19.0.141:1515  => protocol: ip, address: 172.19.0.141:1515 */
        if(p.protocolInfo != null) { //if the 'protocolInfo' is not null then dyno hal will be used
            Log.i(TAG, "Found Protocol: " + p.protocolInfo.protocol + 
                            ", Address: " + p.protocolInfo.address);
            if(p.protocolInfo.address.length() == 0 ||
               p.protocolInfo.protocol.length() == 0) {
               Log.e(TAG, "Incorrect device path. Protocol: " + p.protocolInfo.protocol + 
                          ", Address: " + p.protocolInfo.address);
               return null;
            }
            p.devType = Params.DeviceType.DYNO;
        } else if(p.devicePath.startsWith("/dev/")) {
            p.devType = Params.DeviceType.UART;
        } else if(p.devicePath.matches("[0123456789abcdef]+\\;[0123456789abcdef]+\\;[0123456789abcdef]+")) {  // hexadecimal vid;pid;devIdx
            p.devType = Params.DeviceType.USB_ACCESSORY;
        } else {
            p.devType = Params.DeviceType.SOCKET;
        }

        return p;
    }

    private Notification getNotification(String subState) {
        Notification.Builder b = new Notification.Builder(this);
        b.setContentTitle(getResources()
         .getString(R.string.running_notification))
         .setSmallIcon(R.drawable.ic_launcher);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b.setChannelId(NOTIFICATION_CHANNEL);
        }
        if (subState != null) {
            b.setContentText(subState);
        }
        return b.build();
    }

    @Override
    public int onStartCommand(final Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);

        Params p = parseStartIntent(intent);
        if(p == null) {
            Log.w(TAG, "Invalid start params");
            return START_STICKY;
        }

        final File resourcesDirFile = new File(p.resourcesDir);
        if (!resourcesDirFile.canRead() || !resourcesDirFile.canWrite()) {
            p.resourcesDir = getResourcesDefaultDir();
            Log.w(TAG, "resourcesDir(" + resourcesDirFile.getAbsolutePath() + ") cannot be used " + p.resourcesDir + " instead");
        }

        final File ipDirFile = new File(p.ipDir);
        if (!ipDirFile.canRead() || !ipDirFile.canWrite()) {
            p.ipDir = getResourcesDefaultDir();
            Log.w(TAG, "ipDir(" + ipDirFile.getAbsolutePath() + ") cannot be used " + p.ipDir + " instead");
        }
        Log.i(TAG, "Start params:" + p);
        startDl(p);

        return START_STICKY;
    }

    @Override
    public void onCreate() {
        Log.i(TAG, "onCreate");

        super.onCreate();

        System.loadLibrary("svcsxedl_jni");

        IntentFilter filter = new IntentFilter(Intent.ACTION_SHUTDOWN);
        filter.setPriority(IntentFilter.SYSTEM_LOW_PRIORITY + 1);
        filter.addAction("android.intent.action.QUICKBOOT_POWEROFF");
        registerReceiver(mPowerdownReceiver, filter);

        mNotificationMgr = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.app_name);
            String description = getString(R.string.notification_channel_description);
            NotificationChannel ntfChannel = new NotificationChannel(NOTIFICATION_CHANNEL, name, NotificationManager.IMPORTANCE_LOW);
            ntfChannel.setDescription(description);
            mNotificationMgr.createNotificationChannel(ntfChannel);
        }
    }

    @Override
    public void onDestroy() {
        long t = System.currentTimeMillis();
        Log.i(TAG, "onDestroy enter");

        unregisterReceiver(mPowerdownReceiver);

        stopDl();

        super.onDestroy();

        t = System.currentTimeMillis() - t;
        Log.i(TAG, "onDestroy exit. Took " + t);
    }

    private void stopDl() {
        Log.d(TAG, "stopDl");

        try {
            if(mRunningSem.tryAcquire()) {
                Log.d(TAG, "stopDl: not running");
            } else {
                if(mGenerator != null) {
                    mGenerator.interrupt();
                }
                if (mSxeDlMainJavaThread != null) {
                    // Unblock thread waiting until "Request USB permissions" dialog completion.
                    // For more details see SXEDL-2036
                    mSxeDlMainJavaThread.interrupt();
                }

                boolean r = stopConvLayer();
                Log.d(TAG, "stopConvLayer->" + r);
                mRunningSem.acquireUninterruptibly();  // wait for thread running startConvLayer exit
                mSxeDlMainJavaThread = null;
            }
        } catch (Exception e) {
            Log.w(TAG, "stopDl", e);
        } finally {
            mRunningSem.release();
        }
    }

    private native boolean startConvLayer(String deviceType, String devicePath, String resourcesDir, String dataService, String server, String ipDir);
    private native boolean stopConvLayer();
    private native String getSxeVersion();
}

