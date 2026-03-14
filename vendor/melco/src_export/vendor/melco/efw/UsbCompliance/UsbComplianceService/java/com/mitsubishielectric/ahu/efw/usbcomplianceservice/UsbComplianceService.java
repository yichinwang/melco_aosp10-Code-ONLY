/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.usbcomplianceservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Point;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Handler;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.widget.RemoteViews;

import java.io.UnsupportedEncodingException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;


/**
 * Created by Iurii Mysan on 24-Sep-2018
 *
 * UsbComplianceService is a android.app.Service which provides abbility
 * to show kernel usb error messages on UI(usign PopupService).
 */
public final class UsbComplianceService extends Service {

    static {
        System.loadLibrary("usb_compliance_service_jni");
    }

    public native void initNativeResource();
    public native void terminateNativeResource();

    private Handler mHandler;
    private IBinder mExtSrvBinder;
    private ServiceConnection mExtSrvConnection;
    private IBinder mPopupBinder;
    private IBinder mVehiclePowerBinder;

    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnReceiveBroadcast);
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            initExtSrvManager(esmBinder);
        }
    };

    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    try {
                        VehiclePowerServiceManager.getInstance().startComplete(
                                UsbComplianceService.class.getCanonicalName());
                    } catch (RemoteException ex) {
                        MLog.w(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionVpsStartCompleteNotification);
                    }
                }

                @Override
                public void onAppRestart() {
                    try {
                        VehiclePowerServiceManager.getInstance().restartCompleteEfw(UsbComplianceService.class.getCanonicalName());
                    } catch (RemoteException ex) {
                        MLog.w(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionVpsRestartCompleteNotification);
                    }

                }

                @Override
                public void onAppStop() {
                    try {
                        VehiclePowerServiceManager.getInstance().stopCompleteEfw(UsbComplianceService.class.getCanonicalName());
                    } catch (RemoteException ex) {
                        MLog.w(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionVpsStopCompleteNotification);
                    }
                }

                @Override
                public void onAppResume() {
                    try {
                        VehiclePowerServiceManager.getInstance().resumeCompleteEfw(UsbComplianceService.class.getCanonicalName());
                    } catch (RemoteException ex) {
                        MLog.w(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionVpsResumeCompleteNotification);
                    }
                }
            };

    public void initVehiclePowerManager() {
        if (mVehiclePowerBinder != null) {
            // nothing todo
            return;
        }

        mVehiclePowerBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        if (mVehiclePowerBinder != null) {
            try {
                mVehiclePowerBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        mVehiclePowerBinder.unlinkToDeath(this, 0);
                        mVehiclePowerBinder = null;
                        MLog.i(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnBinderVPSDied);
                        initVehiclePowerManager();
                    }
                }, 0);
            } catch (RemoteException e) {
                mVehiclePowerBinder = null;
            }
        }

        if (mVehiclePowerBinder == null) {
            try {
                mHandler.postDelayed(new Runnable() {
                    public void run() {
                        initVehiclePowerManager();
                    }
                }, 1000);
            } catch (Exception e) {
                MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionPostDelayed);
            }
        } else {
            MLog.i(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnBinderVPSSet);
            VehiclePowerServiceManager.setBinder(mVehiclePowerBinder);
            try {
                VehiclePowerServiceManager.getInstance().subscribeFWService(mVehiclePowerServiceListener, UsbComplianceService.class.getCanonicalName());
            } catch (RemoteException e) {
                MLog.w(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionRegisterService);
            }
        }
    }

    public void initPopupManager() {
        if (mPopupBinder != null) {
            // nothing todo
            return;
        }

        mPopupBinder = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
        if (mPopupBinder != null) {
            try {
                mPopupBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        mPopupBinder.unlinkToDeath(this, 0);
                        mPopupBinder = null;
                        MLog.i(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnBinderPopupDied);
                        initPopupManager();
                    }
                }, 0);
            } catch (RemoteException e) {
                mPopupBinder = null;
            }
        }

        if (mPopupBinder == null) {
            try {
                mHandler.postDelayed(new Runnable() {
                    public void run() {
                        initPopupManager();
                    }
                }, 1000);
            } catch (Exception e) {
                MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionPostDelayed);
            }
        } else {
            MLog.i(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnBinderPopupSet);
            PopupManager.setBinder(mPopupBinder);
        }
    }

    public void initExtSrvManager(IBinder esmBinder) {
        if (mExtSrvBinder != null) {
            // nothing todo
            return;
        }

        mExtSrvBinder = esmBinder;
        if (mExtSrvBinder != null) {
            try {
                mExtSrvBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        mExtSrvBinder.unlinkToDeath(this, 0);
                        mExtSrvBinder = null;
                        MLog.i(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnBinderESMDied);
                        connectExtSrvManager();
                    }
                }, 0);
            } catch (RemoteException e) {
                mExtSrvBinder = null;
            }
        }

        if (mExtSrvBinder == null) {
            try {
                mHandler.postDelayed(new Runnable() {
                    public void run() {
                        connectExtSrvManager();
                    }
                }, 1000);
            } catch (Exception e) {
                MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionPostDelayed);
            }
        } else {
            MLog.i(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnBinderESMSet);
            ExtSrvManager.setBinder(mExtSrvBinder);
            ExtSrvManager.getInstance().addService(Const.USB_COMPLIANCE_SERVICE, null);

            initVehiclePowerManager();
            initPopupManager();
        }
    }

    public void connectExtSrvManager() {
        if (mExtSrvConnection != null) {
            unbindService(mExtSrvConnection);
            mExtSrvConnection = null;
        }

        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                initExtSrvManager(esmBinder);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
            }
        };
        Intent esmIntent = new Intent();
        esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (bindService(esmIntent, connection, BIND_AUTO_CREATE)) {
            mExtSrvConnection = connection;
        }
    }

    private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {

        @Override
        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        }

        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
            return null;
        }
    };

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.logMessageFormats);
        MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.Created);
        super.onCreate();
        mHandler = new Handler();
        initNativeResource();

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.Destroyed);
        terminateNativeResource();
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        super.onDestroy();

        MLog.terminate(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID);
    }

    /**
     * onBind request handler.
     *
     * @param intent intent that was used to bind to this service, as given to bindService()
     * @return IBinder Bind to service return null
     */
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the service's
     * current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnStartCommand);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            initExtSrvManager(esmBinder);
        } else {
            connectExtSrvManager();
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    public void showPopup(String message) {
        RemoteViews views = new RemoteViews(getPackageName(), R.layout.popup_buttom_one_line);
        views.setCharSequence(R.id.title, "setText", "USB ERROR:");
        views.setCharSequence(R.id.message, "setText", message);
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(5)
            .setDisplayPosition(new Point(dpToPixels(20), dpToPixels(570)), true)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
            .setDisplayTime(3)
            .setContent(views)
            .setUserOperation(true)
            .setOperationEnabled(false)
            .setCanceledOnTouchOutside(true);

        try {
            PopupManager.getInstance().show(reqInfo, mListener);
        } catch (IllegalArgumentException e) {
            MLog.f(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionIllegalArgumentShowPopup);
        } catch (RemoteException e) {
            MLog.f(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionRemoteShowPopup);
        }
    }

    /**
     * Converting dp to px.
     *
     * @param context context
     * @param dp dp
     * @return pixels
     */
    private int dpToPixels(int dp) {
        return (int)(dp * ((float) this.getResources().getDisplayMetrics().densityDpi /
                            DisplayMetrics.DENSITY_DEFAULT));
    }

    /**
     * showMessage show UI message.
     *
     * @param String message message that describe usb error
     * @return void
     */
    private void showMessage(final String message) {
        if (mPopupBinder == null) {
            MLog.f(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.OnShowMessageNoPopup);
        } else {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    showPopup(message);
                }
            });
        }
    }

    /**
     * onErrorEvent listener of native usb error uevents.
     *
     * @param byte[] ueventMessage message that describe usb error
     * @return void
     */
    public void onErrorEvent(final byte[] ueventMessage) {
        try {
            String message = new String(ueventMessage, "UTF-8");
            MLog.d(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ErrorEvent);
            showMessage(message);
        } catch (UnsupportedEncodingException e) {
            MLog.f(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.LogID.ExceptionUnsupportedEncoding);
        }
    }
}
