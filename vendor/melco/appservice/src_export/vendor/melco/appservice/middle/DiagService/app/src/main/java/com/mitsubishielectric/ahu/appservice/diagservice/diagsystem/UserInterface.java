/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagsystem;

import android.Manifest;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.OnNmeaMessageListener;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import com.mitsubishielectric.ahu.appservice.diagservice.DiagService;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagJni;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubCpu;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.TmpReceiveData;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusService;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UpdateStatusServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult.ErrorCode;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortGroupInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.ECUCertDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keyinstalldiagservicemanager.KeyInstallDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaDiagInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface.IServiceConnectionCallback;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import com.tomtom.navinfo.INavInfoListener;
import com.tomtom.navinfo.INavInfoService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("ConstantConditions")
public class UserInterface extends Service implements LocationListener {
    // *****************************************************************************
    // 定数定義
    
    //ClassName
    @SuppressWarnings("CanBeFinal")
    String mClassName = DiagService.class.getCanonicalName();

    // *****************************************************************************
    // メンバ変数
    @SuppressWarnings("unused")
    //private LocationManager mLocationManager;
    private OnNmeaMessageListener mOnNmeaMessageListener;

    //マトリクス(System)
    private final DiagSystem mDiagSystem = DiagSystem.getInstance();

    //CpuComManagerインスタンス
    private CpuComManager mCpuComManager;

    //テンポラリ情報
    private final TmpReceiveData mTmpReceiveData = TmpReceiveData.getInstance();
    //System停止時に初期化されないデータ管理
    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance();
    //ComDiagCmdInfoクラス
    private final ComDiagCmdInfo mComDiagCmdInfo = ComDiagCmdInfo.getInstance();
    //ExtSrvManager Binder
    @SuppressWarnings("FieldCanBeLocal")
    private IBinder mEsmBinder;
    //CpuComService Binder
    private IBinder mCpuBinder;

    //デバッグログ出力可否情報
    @SuppressWarnings("FieldCanBeLocal")
    private final boolean mDbgOnLocationChanged = false; //onLocationChanged受信時ログ出力可否
    @SuppressWarnings("FieldCanBeLocal")
    private final boolean mDbgOnModeStart = true; //onModeStart受信時ログ出力可否
    @SuppressWarnings("FieldCanBeLocal")
    private final boolean mDbgOnModeEnd = true; //onModeEnd受信時ログ出力可否
    @SuppressWarnings("FieldCanBeLocal")
    private final boolean mDbgOnNmeaMessage = false; //onNmeaMessage受信時ログ出力可否

    //RadioService IF
    @SuppressWarnings("WeakerAccess")
    protected IRadioServiceInterface mRadioServiceInterface;

    //MediaService IF
    @SuppressWarnings("WeakerAccess")
    protected IMediaDiagInterface mMediaDiagInterface;

    //PhoneService IF
    @SuppressWarnings("WeakerAccess")
    protected IPhoneService mPhoneService;

    //DeviceManagerService IF
    @SuppressWarnings("WeakerAccess")
    protected IDeviceManagerService mDeviceManagerService;

    //SiriusXMService IF
    @SuppressWarnings("WeakerAccess")
    protected ISiriusxmServiceInterface mSiriusxmServiceInterface;

    //SiriusxmDiagnostic IF
    @SuppressWarnings("WeakerAccess")
    protected ISiriusxmDiagnosticInterface mSiriusxmDiagnosticInterface;

    //NormalRvcService IF
    @SuppressWarnings("WeakerAccess")
    protected NormalRvcServiceInterface mNormalRvcServiceInterface;
    
    //SystemSettingService IF
    @SuppressWarnings("WeakerAccess")
    protected ISystemSettingServiceInterface mSystemSettingServiceInterface;

    //NaviInfoService
    @SuppressWarnings("WeakerAccess")
    protected INavInfoService mNavInfoService;

    //FeatureSetService IF
    @SuppressWarnings("WeakerAccess")
    protected IFeatureSetService mFeatureSetService;

    //VsmService IF
    @SuppressWarnings("WeakerAccess")
    protected IVsmServiceInterface mVsmServiceInterface;

    //UpdateStatusService IF
    @SuppressWarnings("WeakerAccess")
    protected IUpdateStatusService mUpdateStatusService;

    //スレッドID保持変数
    @SuppressWarnings("WeakerAccess")
    protected final int mThreadId;

    //Handler保持変数
    private final Handler mHandler;

    //GnssStatusコールバック登録中情報
    private boolean mIsGnssStatusCallback;
    //NmeaMessageコールバック登録中情報
    private boolean mIsNmeaMessageCallback;
    
    //VSMのnorifyStatusコールバック登録中情報
    private boolean mIsVsmNotifyStatusCallback;

    //PROXI_SDARS_PRESENCE Absent value
    private static final int DIAG_PROXI_SDARS_PRESENCE_ABSENT = (0x00);
    //PROXI_NAV_PRESENCE Absent value
    private static final int DIAG_PROXI_NAV_PRESENCE_ABSENT = (0x00);
    
    
    //TBM現在接続状況(初期値：Not Tested）
    //private int mTbmCurrentConnectionStatus = ComDefine.COM_DIAG_DTC_NOT_TESTED;

    // Instance of ConnectionManagementService.
    private ConnectionManagementServiceManager mCmsManager;
    
    // USB MediaHUB Log制御
    private static final int UMH_LOG_CONTROL_INITIAL = -1;
    private static final int UMH_LOG_CONTROL_SUCCESS = 0;
    private static final int UMH_LOG_CONTROL_ERROR_A = 1;
    private static final int UMH_LOG_CONTROL_ERROR_B = 2;
    private static final int UMH_LOG_CONTROL_ERROR_C = 3;
    private static int mUmhLogControl = UMH_LOG_CONTROL_INITIAL;

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final UserInterface M_THISINSTANCE = new UserInterface();

    /**
     * コンストラクタ.
     *
     * @see            "-"
     */
    public UserInterface() {
        mThreadId = android.os.Process.myTid();
        mHandler = new Handler();
        if (mHandler == null) {
            ComUtil.outputDebug("Handler is null");
        }
        ComUtil.outputDebug("threadId = " + mThreadId);

        //初期化
        //GnssStatusコールバック登録中情報
        mIsGnssStatusCallback = false;
        //NmeaMessageコールバック登録中情報
        mIsNmeaMessageCallback = false;
        //VSMのnorifyStatusコールバック登録中情報
        mIsVsmNotifyStatusCallback = false;

    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @see
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static UserInterface getInstance() {
        return M_THISINSTANCE;
    }

    @Override
    public void onCreate() {
        // ESM Broadcast notification register
        registerReceiver(mBroadcastReceiver, new IntentFilter(
                Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT), Const.ACCESS_MELCO_SERVICES, null);
    }

    @SuppressWarnings("unused")
    private void startLoc() {
        LocationManager locationManager; //LocationManager
        locationManager = mComResidentDataInfo.getLocationManager();

        if (locationManager != null) {
            try {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED
                        || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                //コールバック登録
                /*
                //noinspection PointlessBooleanExpression
                if (locationManager.registerGnssStatusCallback(mGnssStatusCallback) == false) {
                    ComUtil.outputDebug("registerGnssStatusCallback failed");
                }
                //noinspection PointlessBooleanExpression
                if (locationManager.addNmeaListener(mOnNmeaMessageListener) == false) {
                    ComUtil.outputDebug("addNmeaListener failed");
                }
                */
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10000, 10, this);
            } catch (Exception e) {
                //Error
                e.printStackTrace();
            }
        } else {
            ComUtil.outputDebug("locationManager is null");
        }
    }

    /**
     * GnssStatusコールバック登録.
     *
     * @see            "-"
     */
    public void startGnssStatusCallback() {
        LocationManager locationManager; //LocationManager
        locationManager = mComResidentDataInfo.getLocationManager();

        //nullチェック
        if (locationManager == null) {
            ComUtil.outputDebug("locationManager is null");
            return;
        }

        //登録済みチェック
        if (mIsGnssStatusCallback) {
            //    ・[GnssStatusコールバック登録中]
            //        ・GnssStatusコールバック解除
            locationManager.unregisterGnssStatusCallback(mGnssStatusCallback);
            mIsGnssStatusCallback = false; //未登録
        }

        //    ・GnssStatusコールバック登録
        //        LocationManager.registerGnssStatusCallback(mGnssStatusCallback)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            ComUtil.outputDebug("locationManager_startGnssStatusCallback() no permission ");
            return;
        }

        if (!locationManager.registerGnssStatusCallback(mGnssStatusCallback)) {
            ComUtil.outputDebug("registerGnssStatusCallback failed");
        } else {
            mIsGnssStatusCallback = true; //登録中
            //取得データ初期化
            mComResidentDataInfo.setGnssStatus(null);
        }
    }

    /**
     * GnssStatusコールバック解除.
     *
     * @see            "-"
     */
    public void finishGnssStatusCallback() {
        LocationManager locationManager; //LocationManager
        locationManager = mComResidentDataInfo.getLocationManager();

        //nullチェック
        if (locationManager == null) {
            ComUtil.outputDebug("locationManager is null");
            return;
        }

        if (mIsGnssStatusCallback) {
            //    ・[GnssStatusコールバック登録中]
            //        ・GnssStatusコールバック解除
            locationManager.unregisterGnssStatusCallback(mGnssStatusCallback);
            mIsGnssStatusCallback = false; //未登録
        }
    }

    /**
     * NmeaMessageコールバック登録.
     *
     * @see            "-"
     */
    public void startNmeaMessageCallback() {
        LocationManager locationManager; //LocationManager
        locationManager = mComResidentDataInfo.getLocationManager();

        //nullチェック
        if (locationManager == null) {
            ComUtil.outputDebug("locationManager is null");
            return;
        }

        //登録済みチェック
        if (mIsNmeaMessageCallback) {
            //    ・[NmeaMessageコールバック登録中]
            //        ・NmeaMessageコールバック解除
            locationManager.removeNmeaListener(mOnNmeaMessageListener);
            mIsNmeaMessageCallback = false; //未登録
        }

        //    ・NmeaMessageコールバック登録
        //        LocationManager.addNmeaListener(mOnNmeaMessageListener)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            ComUtil.outputDebug("locationManager_startGnssStatusCallback() no permission ");
            return;
        }

        if (!locationManager.addNmeaListener(mOnNmeaMessageListener)) {
            ComUtil.outputDebug("addNmeaListener failed");
        } else {
            mIsNmeaMessageCallback = true; //登録済み
            //取得データ初期化
            mComResidentDataInfo.setNmeaMessage("");
        }
    }

    /**
     * NmeaMessageコールバック解除.
     *
     * @see            "-"
     */
    public void finishNmeaMessageCallback() {
        LocationManager locationManager; //LocationManager
        locationManager = mComResidentDataInfo.getLocationManager();

        //nullチェック
        if (locationManager == null) {
            ComUtil.outputDebug("locationManager is null");
            return;
        }

        //登録済みチェック
        if (mIsNmeaMessageCallback) {
            //    ・[NmeaMessageコールバック登録中]
            //        ・NmeaMessageコールバック解除
            locationManager.removeNmeaListener(mOnNmeaMessageListener);
            mIsNmeaMessageCallback = false; //未登録
        }
    }

    /**
     * VSM notifyStatusコールバック登録.
     *
     * @see            "-"
     */
    public void startVsmNotifyStatusCallback() {

        //nullチェック
        if (mVsmServiceInterface == null) {
            ComUtil.outputDebug("mVsmServiceInterface is null");
            return;
        }

        //登録済みチェック
        if (mIsVsmNotifyStatusCallback) {
            //    ・[VSM notifyStatusコールバック登録中]
            //       何もせずReturn
            return;
        }
    
        try {
            // 未登録のため登録する。
            mVsmServiceInterface.subscribe(mVsmServiceInterfaceCallback);
            ComUtil.outputDebug("subscribe callback");
            mIsVsmNotifyStatusCallback = true;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    
        return;

    }

    /**
     * VSM notifyStatusコールバック解除.
     *
     * @see            "-"
     */
    public void finishVsmNotifyStatusCallback() {

        //nullチェック
        if (mVsmServiceInterface == null) {
            ComUtil.outputDebug("mVsmServiceInterface is null");
            return;
        }

        //登録済みチェック
        if (mIsVsmNotifyStatusCallback) {
            //    ・[VSM notifyStatusコールバック登録中]
            //        ・VSM notifyStatusコールバック解除
            try {
                mVsmServiceInterface.unsubscribe(mVsmServiceInterfaceCallback);
                ComUtil.outputDebug("unsubscribe callback");
                mIsVsmNotifyStatusCallback = false; //未登録
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }

    public final ServiceConnection mExtendedServiceManagerConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            //内部onServiceConnectedをコール
            internalOnServiceConnected(name, service);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("ExtendedServiceManager disconnected");
        }
    };

    public final ServiceConnection mRadioSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("RadioService connected");
            try {
                mRadioServiceInterface = IRadioServiceInterface.Stub.asInterface(service);
                mComResidentDataInfo.setRadioServiceInterface(mRadioServiceInterface);
                mRadioServiceInterface.addRadioConnectionCallback(mRadioConnectionCallback);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("RadioService disconnected");
            mRadioServiceInterface = null;
            //noinspection ConstantConditions
            mComResidentDataInfo.setRadioServiceInterface(mRadioServiceInterface);
        }
    };

    public final ServiceConnection mMediaSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("MediaService connected");
            try {
                IMediaServiceCallback mediaServiceCallback = IMediaServiceCallback.Stub.asInterface(service);
                mMediaDiagInterface = mediaServiceCallback.getMediaDiagInterface();
                mComResidentDataInfo.setMediaDiagInterface(mMediaDiagInterface);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("MediaService disconnected");
            mMediaDiagInterface = null;
            //noinspection ConstantConditions
            mComResidentDataInfo.setMediaDiagInterface(mMediaDiagInterface);
        }
    };

    public final ServiceConnection mPhoneServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("PhoneService connected");
            try {
                mPhoneService = IPhoneService.Stub.asInterface(service);
                mComResidentDataInfo.setPhoneService(mPhoneService);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("PhoneService disconnected");
            mPhoneService = null;
            //noinspection ConstantConditions
            mComResidentDataInfo.setPhoneService(mPhoneService);
        }
    };

    public final ServiceConnection mDeviceManagerServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("DeviceManagerService connected");
            try {
                mDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
                mComResidentDataInfo.setDeviceManagerService(mDeviceManagerService);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("DeviceManagerService disconnected");
            mDeviceManagerService = null;
            //noinspection ConstantConditions
            mComResidentDataInfo.setDeviceManagerService(mDeviceManagerService);
        }
    };

    //SiriusXM Service
    public final ServiceConnection mSxmServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            ComUtil.outputDebug("SiriusXMService connected");
            try {
                mSiriusxmServiceInterface = ISiriusxmServiceInterface.Stub.asInterface(service);
                mComResidentDataInfo.setSiriusxmServiceInterface(mSiriusxmServiceInterface);
                mSiriusxmDiagnosticInterface = mSiriusxmServiceInterface.getSiriusxmDiagnosticInterface();
                mComResidentDataInfo.setSiriusxmDiagnosticInterface(mSiriusxmDiagnosticInterface);
                ComUtil.outputDebug("SXMService callback");
                mSiriusxmDiagnosticInterface.registerDiagCallback(mSiriusxmDiagCallback);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            ComUtil.outputDebug("disconnected connected");
            mSiriusxmServiceInterface = null;
            mComResidentDataInfo.setSiriusxmServiceInterface(mSiriusxmServiceInterface);
            mSiriusxmDiagnosticInterface = null;
            mComResidentDataInfo.setSiriusxmDiagnosticInterface(mSiriusxmDiagnosticInterface);
        }
    };

    @SuppressWarnings("WeakerAccess")
    public final IServiceConnectionCallback mNormalRvcServiceConnection = new IServiceConnectionCallback() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("NormalRvcService connected");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("NormalRvcService disconnected");
        }
    };

    //SystemSettingService
    public final ServiceConnection mSystemSettingServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("SystemSettingService connected");
            try {
                mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(service);
                mComResidentDataInfo.setSystemSettingServiceInterface(mSystemSettingServiceInterface);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        /**
         * Method used for service disconnection
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mSystemSettingServiceInterface = null;
            mComResidentDataInfo.setSystemSettingServiceInterface(mSystemSettingServiceInterface);
            ComUtil.outputDebug("SystemSettingService disconnected");
        }
    };
    
    //NaviInfoService
    public final ServiceConnection mNaviServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("NaviInfoService connected");
            mNavInfoService = INavInfoService.Stub.asInterface(service);
        	mComResidentDataInfo.setNaviInfoService(mNavInfoService);
            try {
                mNavInfoService.registerListener(mNaviInfoCallback);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        	
        }

        /**
         * Method used for service disconnection
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mNavInfoService = null;
            mComResidentDataInfo.setNaviInfoService(mNavInfoService);
            ComUtil.outputDebug("NaviInfoService disconnected");
        }
    };
    
    //FeatureSetService
    public final ServiceConnection mFeaturSetServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("FeatureSetService connected");
            try {
                mFeatureSetService = IFeatureSetService.Stub.asInterface(service);
                mComResidentDataInfo.setFeatureSetService(mFeatureSetService);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        /**
         * Method used for service disconnection
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mFeatureSetService = null;
            mComResidentDataInfo.setFeatureSetService(mFeatureSetService);
            ComUtil.outputDebug("FeatureSetService disconnected");
        }
    };

    //VsmServiceInterface
    public final ServiceConnection mVsmServiceInterfaceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("VsmServiceInterface connected");
            try {
                mVsmServiceInterface = IVsmServiceInterface.Stub.asInterface(service);
                mComResidentDataInfo.setVsmServiceInterface(mVsmServiceInterface);
                //startVsmNotifyStatusCallback(); // この時点でCallback登録すると余計な通知が飛んでくるため、コマンド実行時に登録する様に変更する。
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        /**
         * Method used for service disconnection
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mVsmServiceInterface = null;
            mComResidentDataInfo.setVsmServiceInterface(mVsmServiceInterface);
        
            ComUtil.outputDebug("VsmServiceInterface disconnected");
        }
    };

    //UpdateStatusService
    public final ServiceConnection mUpdateStatusServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ComUtil.outputDebug("UpdateStatusService connected");
            try {
                mUpdateStatusService = IUpdateStatusService.Stub.asInterface(service);
                mComResidentDataInfo.setUpdateStatusService(mUpdateStatusService);
                mUpdateStatusService.subscribeListener(mUpdateStatusListener);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("UpdateStatusService disconnected");
            mUpdateStatusService = null;
            mComResidentDataInfo.setUpdateStatusService(mUpdateStatusService);
        }
    };
    
    /**
     * 内部onServiceConnected.
     *
     * @param name [in] ComponentName
     * @param service [in] IBinder
     * @see            "-"
     */
    @SuppressWarnings("unused")
    public void internalOnServiceConnected(ComponentName name, IBinder service) {
        if (service == null) {
            ComUtil.outputDebug("ExtendedServiceManager binder is null");
            return;
        }

        ComUtil.outputDebug("ExtendedServiceManager connected");
        mEsmBinder = service;
        ExtSrvManager.setBinder(mEsmBinder);

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_START, param1, param2);
    }

    /**
     * CpuComManager接続確立.
     *
     * @see            "-"
     */
    public void connectToCpuComService() {
        if (mCpuBinder == null) {
            mCpuBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        }

        if (mCpuBinder == null) {
            ComUtil.outputDebug("Could not connect to CpuComService");
            return;
        }

        ComUtil.outputDebug("Connect to CpuComService");
        CpuComManager.setBinder(mCpuBinder);

        //インスタンス取得
        mCpuComManager = CpuComManager.getInstance();

        //CB登録
        subscribeToCpuComManager();
    }

    //CpuComManager Callback登録
    private void subscribeToCpuComManager() {
        List<CpuCommand> cpuCommandList = new ArrayList<>();    //CpuComManager登録リスト

        ComUtil.outputDebug("Subscribe to CpuComManager");

        //CpuComManager CB List登録用リスト設定
        mComDiagCmdInfo.setCpuComCbList(cpuCommandList);

        //コールバック登録
        mCpuComManager.subscribeListCB(cpuCommandList, mCpuComServiceCallBack);

        //エラー受信コールバック登録
        //noinspection RedundantThrows,RedundantThrows
        mCpuComManager.subscribeErrorCB(new ICpuComServiceErrorListener.Stub() {
            @SuppressWarnings("RedundantThrows")
            @Override
            public void onError(int errors, CpuCommand command) throws RemoteException {
                ComUtil.outputDebug("onError callback");
            }
        });
    }
    
    //CpuCommManager接続確認 (true:接続済み, false:未接続)
    public boolean isCpuCommConnected(){
        boolean ret = false;
        
        if(mCpuComManager != null){
            ret = true;
        }
        
        return ret;
    }

    /**
     * 起動時登録処理.
     *
     * @see            "-"
     */
    public void registerProc() {
        //VehiclePowerService接続手続き
        IBinder vehiclePowerService = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerService == null) {
            ComUtil.outputDebug("Could not connect to VehiclePowerService");
        } else {
            VehiclePowerServiceManager.setBinder(vehiclePowerService);
            try {
                VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener, mClassName);
            } catch (RemoteException e) {
                ComUtil.outputDebug("Could not subscripe App(service) to VehiclePowerService");
            }
        }
    }

    /**
     * アプリ開始時登録処理.
     *
     * @see            "-"
     */
    public void appStartProc() {
        //OnNmeaMessageListenerインスタンス生成
        //noinspection Anonymous2MethodRef,Convert2Lambda
        mOnNmeaMessageListener = new OnNmeaMessageListener() {
            @Override
            public void onNmeaMessage(String message, long timestamp) {
                //内部受信関数コール
                internalOnNmeaMessage(message, timestamp);
            }
        };

        //LocationManager インスタンス生成
        //mLocationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        //Location情報取得開始
        startLoc();

        //AudioModeManager接続手続き
        IBinder audioModeManager = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_SERVICE);
        if (audioModeManager == null) {
            ComUtil.outputDebug("Could not connect to AudioModeManager");
        } else {
            AudioModeManager.setBinder(audioModeManager);
            mComResidentDataInfo.setAudioCallback(mAudioCallBack);
        }

        //VehicleConfigManager(Reader)接続手続き
        IBinder configReaderBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (configReaderBinder == null) {
            ComUtil.outputDebug("Could not connect to VehicleConfigManager(Reader)");
        } else {
            VehicleConfigManager.setReaderBinder(configReaderBinder);
        }

        //VehicleConfigManager(Writer)接続手続き
        IBinder configWriterBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_WRITER_SERVICE);
        if (configWriterBinder == null) {
            ComUtil.outputDebug("Could not connect to VehicleConfigManager(Writer)");
        } else {
            VehicleConfigManager.setWriterBinder(configWriterBinder);
        }
    
        // VehicleConfigのCAN_ARCHI情報を取得してDiagService内で覚える。
        getVehicleConfigCanArchiPnet();

        //RadioService接続手続き
        Intent intentRadio = new Intent();
        intentRadio.setClassName(RadioConstants.RADIO_SERVICE_PACKAGE_NAME, RadioConstants.RADIO_SERVICE_CLASS_NAME);
        intentRadio.putExtra(RadioConstants.RADIO_BINDER_TYPE, 0);
        if ((null != intentRadio) && (null != mRadioSyncConnection)) {
            bindService(intentRadio, mRadioSyncConnection, BIND_AUTO_CREATE);
        }
        //IRadioServiceDiagCallback保持
        mComResidentDataInfo.setRadioServiceDiagCallback(mRadioCallBack);

        //MediaService接続手続き
        Intent intentMedia = new Intent(
                com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PACKAGE_NAME);
        intentMedia.setClassName(com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PACKAGE_NAME,
                com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CLASS_NAME);
        if ((null != intentMedia) && (null != mMediaSyncConnection)) {
            bindService(intentMedia, mMediaSyncConnection, BIND_AUTO_CREATE);
        }

        //PhoneService接続手続き
        ComponentName phoneComponentName = new ComponentName(
                com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.PACKAGE_NAME,
                com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.CLASS_NAME);
        Intent intentPhone = new Intent().setComponent(phoneComponentName);
        bindService(intentPhone, mPhoneServiceConnection, BIND_AUTO_CREATE);

        //DeviceManagerService接続手続き
        ComponentName deviceManagerComponentName = new ComponentName(
                com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PACKAGE_NAME,
                com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.CLASS_NAME);
        Intent intentDeviceManager = new Intent().setComponent(deviceManagerComponentName);
        bindService(intentDeviceManager, mDeviceManagerServiceConnection, BIND_AUTO_CREATE);

        //SiriusXM Service接続手続き
        if (checkSdarsPresence()) {
            ComponentName sxmComponentName = new ComponentName(
                    com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants
                            .SIRIUSXM_SERVICE_PACKAGE_NAME,
                    com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants
                            .SIRIUSXM_SERVICE_CLASS_NAME);
            Intent intentSxmService = new Intent().setComponent(sxmComponentName);
            bindService(intentSxmService, mSxmServiceConnection, BIND_AUTO_CREATE);
        } else {
            ComUtil.outputDebug("No connection to SiriusXMService.(Absent)");
        }

        //[PopupService手続き]
        //    ・ExtSrvManager.getService(Const.POPUP_SERVICE)
        //    ・PopupManager.setBinder(ibinder)
        //    ・ExtPopupNotificationListener mPopupServiceListener =
        //              new PopupManager.ExtPopupNotificationListener()
        popupSrvProc();

        //NormalRvcService接続手続き
        //NormalRvcServiceInterfaceにCallbackを設定する
        mNormalRvcServiceInterface = new NormalRvcServiceInterface(getApplicationContext());
        mNormalRvcServiceInterface.setServiceConnectionCallback(mNormalRvcServiceConnection);
        mComResidentDataInfo.setNormalRvcServiceInterface(mNormalRvcServiceInterface);
        //DiagServiceとNormalRvcServiceInterfaceを接続する。
        mNormalRvcServiceInterface.bindRvcAppService();

        //KeyInstallDiagService接続手続き
        IBinder keyInstBinder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
        if (keyInstBinder == null) {
            ComUtil.outputDebug("Could not connect to KeyInstallDiagService");
        } else {
            KeyInstallDiagServiceManager.setBinder(keyInstBinder);
        }

        //DiagDaemon接続手続き
        ComUtil.outputDebug("@@@ConnectJNI 1st time.");
        ComDiagJni.getInstance().jni_started();

        //[ECUCertDiagServiceManager接続手続き]
        IBinder ecuCertBinder = ExtSrvManager.getInstance().getService(Const.ECUCERT_SERVICE);
        if (ecuCertBinder == null) {
            ComUtil.outputDebug("Could not connect to ECUCertDiagServiceManager");
        } else {
            ECUCertDiagServiceManager.setBinder(ecuCertBinder);
        }
    
        //SystemSettingService接続手続き
        Intent intentSystemSettingService = new Intent();
        intentSystemSettingService.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME, 
             SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
        if ((null != intentSystemSettingService) && (null != mSystemSettingServiceConnection)){
            bindService(intentSystemSettingService, mSystemSettingServiceConnection, BIND_AUTO_CREATE);
        }

        //DDControlService接続手続き
        IBinder ddControlServiceBinder = ExtSrvManager.getInstance().getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        if (ddControlServiceBinder == null) {
            ComUtil.outputDebug("Could not connect to DDControlService");
        } else {
            DDControlDiagnosticManager.setBinder(ddControlServiceBinder);
            DdControlServiceManager.setBinder(ddControlServiceBinder);
        }
        
        //ConnectionManagementServiceManager(CMS)接続手続き
        IBinder cmsServiceBinder = ExtSrvManager.getInstance().getService(Const.CMS_SERVICE);
        if (cmsServiceBinder == null) {
            ComUtil.outputDebug("Could not connect to CMS");
        } else {
            ConnectionManagementServiceManager.setBinder(cmsServiceBinder);
            mCmsManager = ConnectionManagementServiceManager.getInstance();
            ComUtil.outputDebug("Connect to CMS");
        }
        
        //NaviInfoService接続手続き
        if (checkNavPresence()) {
            ComponentName naviComponentName = new ComponentName(
                "com.tomtom.r1navapp",
                "com.tomtom.r1vehicleadapter.NavInfoService");
            Intent intentNaviInfoService = new Intent().setComponent(naviComponentName);
            if ((null != intentNaviInfoService) && (null != mNaviServiceConnection)){
                ComUtil.outputDebug("Connect to NaviInfoService");
                bindService(intentNaviInfoService, mNaviServiceConnection, BIND_AUTO_CREATE);
            }
        } else {
            ComUtil.outputDebug("No connection to NaviInfoService.(Absent)");
        }
    
        //FeatureSetService接続手続き
        Intent intentFeatureSetService = new Intent(Const.FEATURE_SET_SERVICE_PACKAGE);
        intentFeatureSetService.setClassName(Const.FEATURE_SET_SERVICE_PACKAGE, Const.FEATURE_SET_SERVICE_CLASS_NAME);
        if ((null != intentFeatureSetService) && (null != mFeaturSetServiceConnection)){
            bindService(intentFeatureSetService, mFeaturSetServiceConnection, BIND_AUTO_CREATE);
        }

        //VsmServiceInterface接続手続き
        Intent intentVsmServiceInterface = new Intent(VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME);
        intentVsmServiceInterface.setClassName(VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME, 
                                             VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);
        if ((null != intentVsmServiceInterface) && (null != mVsmServiceInterfaceConnection)){
            bindService(intentVsmServiceInterface, mVsmServiceInterfaceConnection, BIND_AUTO_CREATE);
        }

        //UpdateStatusService接続手続き
        Intent intentUpdateStatusService = new Intent("com.mitsubishielectric.ahu.appservice.ota.google");
        if((intentUpdateStatusService != null) && (mUpdateStatusServiceConnection != null)){
            intentUpdateStatusService.setClassName("com.mitsubishielectric.ahu.appservice.ota.google",
                "com.mitsubishielectric.ahu.appservice.ota.google.UsbUpdateService");
            bindService(intentUpdateStatusService, mUpdateStatusServiceConnection, BIND_AUTO_CREATE);
        }

    }

    //CpuComManager Callback登録解除
    @SuppressWarnings("unused")
    private void unsubscribeToCpuComManager() {
        ComUtil.outputDebug("unsubscribeToCpuComManager");
    }

    private void connectToEsm() {
        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

        bindService(intent, mExtendedServiceManagerConnection, BIND_AUTO_CREATE);
    }

    // -------------------------------------------------------------------------
    /*!
        PopupService手続き
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void popupSrvProc() {
        //[PopupService手続き]
        //    ・ExtSrvManager.getService(Const.POPUP_SERVICE)
        //    ・PopupManager.setBinder(ibinder)
        //    ・ExtPopupNotificationListener mPopupServiceListener =
        //              new PopupManager.ExtPopupNotificationListener()
        IBinder popupService = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
        if (null == popupService) {
            ComUtil.outputDebug("Could not connect to PopupService");
        } else {
            PopupManager.setBinder(popupService);
            ComUtil.outputDebug("setBinder to PopupService");

        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ComUtil.outputDebug("onStartCommand start");

        super.onStartCommand(intent, flags, startId);

        //context確保
        //M_THISINSTANCE.attachBaseContext(getApplicationContext());
        Context attachContext;

        //attachするContextを設定
        //※2020-09-25時点
        //  getApplicationContextでnullになるケースあり。
        //  nullの場合はthisのContextを設定する。
        attachContext = getApplicationContext();
        if (attachContext == null) {
            ComUtil.outputDebug("onStartCommand getApplicationContext null");
            attachContext = this;
        }

        //Contextをattach
        //  リセット後の起動時、既にContextが設定されている。
        //  nullの場合のみ設定する
        if (M_THISINSTANCE.getBaseContext() == null) {
            M_THISINSTANCE.attachBaseContext(attachContext);
        }

        if (intent != null && intent.getExtras() != null && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            try {
                IBinder binder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                //noinspection ConstantConditions
                ExtSrvManager.setBinder(binder);

                int param1;             //マトリクス第一引数
                List<Byte> param2;      //マトリクス第二引数

                //初期化
                param1 = 0;
                param2 = new ArrayList<>();

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_START, param1, param2);
            } catch (IllegalArgumentException ex) {
                ComUtil.outputDebug("onStartCommand setBinder error");
            }
        } else {
            connectToEsm();
        }

        //LocationManager インスタンス生成
        LocationManager locationManager;
        locationManager = mComResidentDataInfo.getLocationManager(); //取得
        if (locationManager == null) {
            locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
            mComResidentDataInfo.setLocationManager(locationManager); //設定
        }

        return START_STICKY;
    }

    //Process終了
    @Override
    public void onDestroy() {
        //DiagDaemon終了手続き
        ComDiagJni.getInstance().jni_finished();

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_END, param1, param2);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    //radioserviceコールバック
    @SuppressWarnings("WeakerAccess")
    public final IRadioServiceDiagCallback mRadioCallBack = new IRadioServiceDiagCallback.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void onDiagRequestResult(int result, int typeRequest) throws RemoteException {
            ComUtil.outputDebug("onDiagRequestResult callback");
            internalOnDiagRequestResult(result, typeRequest);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onStepComplete(StationInfoForDiag station) {
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onReadDevice(int result, int length, String readData) {
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onModeStart(int result) {
            ComUtil.outputDebug("onModeStart callback");
            getInstance().onModeStart(result);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onModeEnd(int result) {
            ComUtil.outputDebug("onModeEnd callback");
            getInstance().onModeEnd(result);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onTuneComplete(StationInfoForDiag station) {
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onSeekComplete(int result, StationInfoForDiag station) {
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onChangeBandComplete(StationInfoForDiag station) {
        }
    };

    //RadioDeviceInfoコールバック
    @SuppressWarnings("WeakerAccess")
    public final IRadioDeviceInfoCallback mRadioDeviceCallBack = new IRadioDeviceInfoCallback.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void onSignalQualityFm(int sequenceNo, List<DiagFmSignalQuality> qualitys) throws RemoteException {
            ComUtil.outputDebug("onSignalQualityFm callback");
            internalOnSignalQualityFm(qualitys);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onSignalQualityAm(int sequenceNo, List<DiagAmSignalQuality> qualitys) throws RemoteException {
            ComUtil.outputDebug("onSignalQualityAm callback");
            internalOnSignalQualityAm(qualitys);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onCurrentStation(int sequenceNo, StationInfoForDiag station) throws RemoteException {
            ComUtil.outputDebug("onCurrentStation callback");
            internalOnCurrentStation(station);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onRadioHistoricalData(int sequenceNo, List<DiagHistoricalData> times) throws RemoteException {
            ComUtil.outputDebug("onRadioHistoricalData callback");
            internalOnRadioHistoricalData(times);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onSignalQualityDab(int sequenceNo, List<DiagDabSignalQuality> qualitys)
                                                                                    throws RemoteException {
            ComUtil.outputDebug("onSignalQualityDab callback");
            internalOnSignalQualityDab(qualitys);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onAntennaStatus(int sequenceNo, List<DiagAntennaStatus> status) {
        }
    };

    //private ICpuComService mCpuComService;
    @SuppressWarnings("unused")
    public final ICpuComServiceListener mCpuComServiceCallBack = new ICpuComServiceListener.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void onReceiveCmd(CpuCommand command) throws RemoteException {
        	// コマンド受信直後にログを出力しない。(internalOnReceiveCmd()内で出力する。)
            //ComUtil.outputDebug("onReceiveCmd callback");
            //内部のonReceiveCmd()受信処理をコール
            internalOnReceiveCmd(command);
        }
    };

    //RadioServiceコールバック
    @SuppressWarnings("WeakerAccess")
    public final IRadioConnectionCallback mRadioConnectionCallback = new IRadioConnectionCallback.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void onRadioConnected() throws RemoteException {
            ComUtil.outputDebug("onRadioConnected callback");
            internalOnRadioConnected();
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onRadioDisconnected() throws RemoteException {
            ComUtil.outputDebug("onRadioDisconnected callback");
        }
    };

    //SiriusXMServiceコールバック
    @SuppressWarnings("WeakerAccess")
    public final ISiriusxmDiagCallback mSiriusxmDiagCallback = new ISiriusxmDiagCallback.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void onNotifyIndicationCode(int indicationCode) throws RemoteException {
            ComUtil.outputDebug("onNotifyIndicationCode callback");
            internalOnNotifyIndicationCode(indicationCode);
        }

        @SuppressWarnings("RedundantThrows")
        @Override
        public void onNotifyPellet(int[] pellet) throws RemoteException {
            ComUtil.outputDebug("onNotifyPellet callback");
            internalOnNotifyPellet(pellet);
        }
    };

    //NaviInfoコールバック
    @SuppressWarnings("WeakerAccess")
    public final INavInfoListener mNaviInfoCallback = new INavInfoListener.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void onMapVersionAvailable(String mapVersion) throws RemoteException {
            //mMapVersion = mapVersion;
            ComUtil.outputDebug("mapVersion callback = " + mapVersion);
        }
    };

    //VsmServiceInterfaceコールバック
    @SuppressWarnings("WeakerAccess")
    public final IVsmServiceListener mVsmServiceInterfaceCallback = new IVsmServiceListener.Stub() {
        @SuppressWarnings("RedundantThrows")
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            if( kind != VsmServiceInterfaceConstants.Kind.KEY_SENSE_RESET_PIN_ACK ){
                // 関係ない種別のCallbackなので処理しない
                // コールバック登録は関数実行時のみに限定しているため、来ないはずだがガードしておく。
                return;
            }
            
            ComUtil.outputDebug("notifyStatus callback : kind = " + kind + ", value = " + value );
            internalVsmNotifyStatus(value);
        }
    };



    /*------------------------------------------------------------------------------*/

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread.
     */
    public final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
            /**
             * (外)アプリ開始通知.
             *
             * @see            "-"
             */
            @SuppressWarnings("RedundantThrows")
            @Override
            public void onAppStart() throws RemoteException {
                int param1;             //マトリクス第一引数
                List<Byte> param2;      //マトリクス第二引数

                //初期化
                param1 = 0;
                param2 = new ArrayList<>();

                ComUtil.outputDebug("[onReceiveEvent] onAppStart");

                //マトリクスコール
                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);
                
                //startComplete
                try {
                    VehiclePowerServiceManager.getInstance().startComplete(mClassName);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }

            /**
             * (外)アプリ再開通知.
             *
             * @see            "-"
             */
            @SuppressWarnings("RedundantThrows")
            @Override
            public void onAppRestart() throws RemoteException {
                int param1;             //マトリクス第一引数
                List<Byte> param2;      //マトリクス第二引数

                //初期化
                param1 = 0;
                param2 = new ArrayList<>();

                ComUtil.outputDebug("[onReceiveEvent] onAppRestart");

                //マトリクスコール
                if (mCpuBinder == null) {
                    ComUtil.outputDebug("Execute onAppStart matrix because mCpuBinder is NULL");
                    mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);
                } else {
                    mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESTART, param1, param2);
                }

                //restartCompleteApp
                try {
                    VehiclePowerServiceManager.getInstance().restartCompleteApp(mClassName);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }

            /**
             * (外)アプリ停止通知.
             *
             * @see            "-"
             */
            @SuppressWarnings("RedundantThrows")
            @Override
            public void onAppStop() throws RemoteException {
                int param1;             //マトリクス第一引数
                List<Byte> param2;      //マトリクス第二引数

                //初期化
                param1 = 0;
                param2 = new ArrayList<>();

                ComUtil.outputDebug("[onReceiveEvent] onAppStop");

                //マトリクスコール
                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTOP, param1, param2);
            
            }

            /**
             * (外)アプリ再開通知.
             *
             * @see            "-"
             */
            @SuppressWarnings("RedundantThrows")
            @Override
            public void onAppResume() throws RemoteException {
                int param1;             //マトリクス第一引数
                List<Byte> param2;      //マトリクス第二引数

                //初期化
                param1 = 0;
                param2 = new ArrayList<>();

                ComUtil.outputDebug("[onReceiveEvent] onAppResume");

                //マトリクスコール
                if (mCpuBinder == null) {
                    ComUtil.outputDebug("Execute onAppStart matrix because mCpuBinder is NULL");
                    mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);
                } else {
                    mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESUME, param1, param2);
                }

                //resumeCompleteApp
                try {
                    VehiclePowerServiceManager.getInstance().resumeCompleteApp(mClassName);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
        };

    /**
     * (外)DiagSession要求.
     * (外)Diag要求.
     * (外)Diag応答受信通知.
     *
     * @param command [in] CpuCommandデータ
     * @see            "-"
     */
    @SuppressWarnings("UnusedAssignment")        //初期化の明示化
    public void internalOnReceiveCmd(CpuCommand command) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数
        int cmdId;              //コマンドID
        List<Byte> arrayData = new ArrayList<>();

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();
        cmdId = 0;

        //ログ出力
        //受信コマンドログ出力
        int i = 0;
        for (i = 0; i < command.data.length; i++) {
            arrayData.add(command.data[i]);
        }
        //ComUtil.outputDebug("START" + String.format(" mCmdId:0x%08x%08x", command.cmd, command.subCmd));
        // Interaction(0x8580以外の場合に出力する。
        if( ( command.cmd != 0x85 ) && ( command.subCmd != 0x80 ) ) {
            ComUtil.outputDebug("START" + String.format(" mCmdId:0x%02x%02x", command.cmd, command.subCmd));
            ComUtil.outputDebugHexDump(arrayData);
        }

        //TmpRecieveDataに受信コマンドデータを一時保管
        //mTmpReceiveData.setOnReceiveCmd(command);

        //設定
        cmdId = (((command.cmd & 0xFF) << 8) | (command.subCmd & 0xFF));       //cmd+mSubCmd

        switch (cmdId) {
            case ComSubCpu.SC_CMD_ID_DIAG_REQ:        //Diag要求(0xD201)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD201(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ,
                                         param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_DIAG_RES_ANS:    //Diag応答受信通知(0xD283)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD283(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D283_NOTIFY,
                                         param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ:        //Diag session request(0xD204)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD204(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                                         param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_PROXIDATA_ANS:        //ProxiData取得応答(0xD288)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD288(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D288_ANS,
                        param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_ECU_NUMBER_ANS:        //ECU Number応答(0xD289)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD289(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D289_ANS,
                        param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION:        //INTERACTION status notification(0x8580)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmd8580(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_8580,
                        param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_PNET_CONFIG_DATA_NOTIFY:        //PNet Configuration Data通知(0xD28D)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD28D(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28D,
                        param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_VCPU_CAN_ARCHI_TYPE_NOTIFY:        //V-CPU CAN Archi Type通知(0xD28E)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD28E(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28E,
                        param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_DTC_CLEAR_REQ:        //)DTC Clear通知(要求)(0xD286)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD286(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D286_REQ,
                                         param1, param2);
                break;
            case ComSubCpu.SC_CMD_ID_DTC_GEN_ENA_COND_REQ:        //)DTC Clear通知(要求)(0xD286)
                //TmpRecieveDataに受信コマンドデータを一時保管
                mTmpReceiveData.setOnReceiveCmdD287(command);

                mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D287_REQ,
                                         param1, param2);
                break;
            default:
                break;
        }
    }

    /**
     * (外)DiagMode開始応答(結果).
     * void IRadioServiceDiagCallback.onModeStart ( int  mResult ).
     *
     * @param result [in] result
     * @see            "-"
     */
    @SuppressWarnings("unused")
    public void onModeStart(int result) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //noinspection PointlessBooleanExpression,ConstantConditions
        if (mDbgOnModeStart != false) {
            ComUtil.outputDebug("[onModeStart]result:" + result);
        }

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnModeStart(result);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODESTART, param1, param2);

    }

    /**
     * (外)DiagMode終了応答(結果).
     * void IRadioServiceDiagCallback.onModeEnd  ( int  mResult ).
     *
     * @param result [in] result
     * @see            "-"
     */
    @SuppressWarnings("unused")
    public void onModeEnd(int result) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //noinspection PointlessBooleanExpression,ConstantConditions
        if (mDbgOnModeEnd != false) {
            ComUtil.outputDebug("[onModeEnd]result:" + result);
        }

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnModeEnd(result);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODEEND, param1, param2);

    }

    //(外)LocationChanged通知
    @Override
    public void onLocationChanged(Location location) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //noinspection PointlessBooleanExpression,ConstantConditions
        if (mDbgOnLocationChanged != false) {
            ComUtil.outputDebug("[onLocationChanged]" + location.toString());
        }

        //TmpRecieveDataにLocationデータを一時保管
        mTmpReceiveData.setOnLocationInfo(location);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONLOCATIONCHANGED, param1, param2);
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }

    @SuppressWarnings("Convert2Lambda")
    public final AudioModeManager.Callback mAudioCallBack = new AudioModeManager.Callback() {
        @Override
        public void onResponse(Throwable e, Object value) {
            internalOnResponse(e, (int)value);
        }
    };

    /**
     * (外)AudioSource取得応答.
     * void AudioModeManager::onResponse(java.lang.Throwable e, V value).
     *
     * @param e [in] exception
     * @param value [in] AudioSourceId
     * @see            "-"
     */
    private void internalOnResponse(Throwable e, int value) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        TmpReceiveData.ResponseInfo rcvInfo = new TmpReceiveData.ResponseInfo();
        rcvInfo.mException = e;
        rcvInfo.mValue = value;

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnResponse(rcvInfo);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
    }

    /**
     * (外)Diag要求結果通知.
     * void IRadioServiceDiagCallback.onDiagRequestResult(int result, int typeRequest).
     *
     * @param result [in] result
     * @param typeRequest [in] typeRequest
     * @see            "-"
     */
    private void internalOnDiagRequestResult(int result, int typeRequest) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onDiagRequestResult]");
        ComUtil.outputDebug(String.format(Locale.US,"result:%d typeRequest:%d", result, typeRequest));

        TmpReceiveData.DiagRequestResultInfo rcvInfo = new TmpReceiveData.DiagRequestResultInfo();
        rcvInfo.mResult = result;
        rcvInfo.mTypeRequest = typeRequest;

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnDiagRequestResult(rcvInfo);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
    }

    /**
     * (外)FM受信品質取得応答.
     * void IRadioServiceDiagCallback.onSignalQualityFm(List< DiagFmSignalQuality > qualitys).
     *
     * @param qualitys [in] 品質データ
     * @see            "-"
     */
    private void internalOnSignalQualityFm(List<DiagFmSignalQuality> qualitys) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onSignalQualityFm]");

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnSignalQualityFm(qualitys);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
    }

    /**
     * (外)AM受信品質取得応答.
     * void IRadioServiceDiagCallback.onSignalQualityAm(List< DiagAmSignalQuality > qualitys).
     *
     * @param qualitys [in] 品質データ
     * @see            "-"
     */
    private void internalOnSignalQualityAm(List<DiagAmSignalQuality> qualitys) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onSignalQualityAm]");

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnSignalQualityAm(qualitys);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
    }

    /**
     * (外)DAB受信品質取得応答.
     * void IRadioServiceDiagCallback.onSignalQualityDab(List< DiagDabSignalQuality > qualitys).
     *
     * @param qualitys [in] 品質データ
     * @see            "-"
     */
    private void internalOnSignalQualityDab(List<DiagDabSignalQuality> qualitys) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onSignalQualityDab]");

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnSignalQualityDab(qualitys);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
    }

    /**
     * (外)CurrentStation情報取得応答.
     * void IRadioServiceDiagCallback.onCurrentStation(StationInfoForDiag station).
     *
     * @param station [in] カレント放送局
     * @see            "-"
     */
    private void internalOnCurrentStation(StationInfoForDiag station) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onCurrentStation]");

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnCurrentStation(station);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
    }

    /**
     * (外)ラジオ受信時間取得応答.
     * void IRadioServiceDiagCallback.onRadioHistoricalData(List< DiagHistoricalData > times).
     *
     * @param times [in] Radioの受信時間
     * @see            "-"
     */
    private void internalOnRadioHistoricalData(List<DiagHistoricalData> times) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onRadioHistoricalData]");

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnRadioHistoricalData(times);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
    }

    //GnssStatus.Callback
    private final GnssStatus.Callback mGnssStatusCallback = new GnssStatus.Callback() {
        @Override
        public void onSatelliteStatusChanged(GnssStatus status) {
            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            //ComUtil.outputDebug("[onSatelliteStatusChanged]");

            //TmpRecieveDataに受信イベントデータを一時保管
            mTmpReceiveData.setOnSatelliteStatusChanged(status);

            //マトリクスコール
            mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED,
                    param1, param2);

            super.onSatelliteStatusChanged(status);
        }
    };

    /**
     * onNmeaMessage受信関数.
     *
     * @param message [in] NMEA
     * @param timestamp [in] TimeStamp
     * @see            "-"
     */
    @SuppressWarnings("unused")
    public void internalOnNmeaMessage(String message, long timestamp) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //ComUtil.outputDebug("[onNmeaMessage]");

        //noinspection PointlessBooleanExpression,ConstantConditions
        if (mDbgOnNmeaMessage != false) {
            //受信内容出力
            ComUtil.outputDebug("[onNmeaMessage] message : " + message);
        }

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnNmeaMessage(message);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);

    }

    /**
     * DiagHMI表示(起動)完了.
     *
     * @see            "-"
     */
    public void onHmiCreate() {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        //noinspection UnusedAssignment
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("DiagHMI Create");

        //DiagSystemマトリクスへ通知
        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
    }

    /**
     * DiagHMIボタン(Left)押下.
     *
     * @param result [in]result
     * @see            "-"
     */
    public void onClickChangeButtonLeft(Byte result) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        //noinspection UnusedAssignment
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("set result:" + result);

        //param1にresultを設定
        param1 = (int)result;

        //DiagSystemマトリクスへ通知
        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
    }

    /**
     * DiagHMIボタン(Right)押下.
     *
     * @param result [in]result
     * @see            "-"
     */
    public void onClickChangeButtonRight(Byte result) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        //noinspection UnusedAssignment
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("set result:" + result);

        //param1にresultを設定
        param1 = result.intValue();

        //DiagSystemマトリクスへ通知
        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
    }

    /**
     * 内部onRadioConnected.
     *
     * @see            "-"
     */
    private void internalOnRadioConnected() {
        ComUtil.outputDebug("[onRadioConnected]");
        if (mThreadId != android.os.Process.myTid()) {
            ComUtil.outputDebug("call over handler : " + android.os.Process.myTid() + " --> " + mThreadId);
            if (mHandler == null) {
                ComUtil.outputDebug(" Handler is null");
                return;
            }
            //noinspection Anonymous2MethodRef,Convert2Lambda
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    internalOnRadioConnected();
                }
            });
            return;
        }
        try {
            mRadioServiceInterface.addRadioDeviceInfoCallback(
                    RadioConstants.DiagMode.DIAG_MODE_DIAG, mRadioDeviceCallBack);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public final ExtPopupNotificationListener mExtPopupNotificationListener = new ExtPopupNotificationListener() {
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
            ComUtil.outputDebug(
                    "position: " + position + " receiptNumber:" + receiptNumber + " resourceId:" + resourceId);
            return null;
        }

        @Override
        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {
            ComUtil.outputDebug(
                    "progress:" + progress + " receiptNumber:" + receiptNumber + " resourceId:" + resourceId);
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            ComUtil.outputDebug(
                    "displayStatus:" + displayStatus + " extInfo:" + extInfo + " receiptNumber:" + receiptNumber);
        }
    };

    public final IUpdateStatusListener mUpdateStatusListener = new IUpdateStatusListener.Stub() {
        @Override
        public void onResult(UPDATE_STATUS type) {
            //ComUtil.outputDebug("UPDATE_STATUS type: " + type);  // ログはこの先の関数で出すので、ここでは出さない
            //ComUtil.outputDebug("GetValue: " + type.getValue());  // ログはこの先の関数で出すので、ここでは出さない
        
            int localType = type.getValue();

            internalFotaOnResult((byte)localType);
        }
    };

    // -------------------------------------------------------------------------
    /*!
        BroadcastReceiver
        @param          -
        @return         なし
        @note           ExtendedServiceManagerからのBroadCastを受ける。
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        // ブロードキャスト受信時にこのメソッドが動く
        @Override
        public void onReceive(Context context, Intent intent) {
            // ブロードキャスト受信時の処理
            IBinder binder;

            // Check CPUComManager
            binder = intent.getExtras().getBinder(Const.CPU_COM_SERVICE);
            if (binder != null) {
                mCpuBinder = binder;
                ComUtil.outputDebug("@@CPUComManager is disconnected. Recoonection.");
                connectToCpuComService();
            }

            // Check AudioModeManager
            binder = intent.getExtras().getBinder(Const.AUDIO_MODE_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@AudioModeManager is disconnected. Recoonection.");
                AudioModeManager.setBinder(binder);
                mComResidentDataInfo.setAudioCallback(mAudioCallBack);
            }

            // Check VehicleConfigManager(Read)
            binder = intent.getExtras().getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@VehicleConfigManager(Read) is disconnected. Recoonection.");
                VehicleConfigManager.setReaderBinder(binder);
            }

            // Check VehicleConfigManager(Write)
            binder = intent.getExtras().getBinder(Const.VEHICLE_CONFIG_WRITER_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@VehicleConfigManager(Write) is disconnected. Recoonection.");
                VehicleConfigManager.setWriterBinder(binder);
            }

            // Check VehiclePowerService
            binder = intent.getExtras().getBinder(Const.VEHICLE_POWER_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@VehiclePowerService is disconnected. Recoonection.");
                VehiclePowerServiceManager.setBinder(binder);
                try {
                    VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener, mClassName);
                } catch (RemoteException e) {
                    ComUtil.outputDebug("Could not subscripe App(service) to VehiclePowerService");
                }
            }

            // Check PopupService
            binder = intent.getExtras().getBinder(Const.POPUP_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@PopupService is disconnected. Recoonection.");
                PopupManager.setBinder(binder);
            }

            // Check KeyInstallDiagService
            binder = intent.getExtras().getBinder(Const.KEYMASTERWRAPPER_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@KeyInstallDiagService is disconnected. Recoonection.");
                KeyInstallDiagServiceManager.setBinder(binder);
            }

            // Check ECUCedrtDiagServiceManager
            binder = intent.getExtras().getBinder(Const.ECUCERT_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@ECUCedrtDiagServiceManager is disconnected. Recoonection.");
                ECUCertDiagServiceManager.setBinder(binder);
            }

            // Check ConnectionManagementServiceManager(CMS)
            binder = intent.getExtras().getBinder(Const.CMS_SERVICE);
            if (binder != null) {
                ComUtil.outputDebug("@@ConnectionManagementServiceManager(CMS) is disconnected. Reconnection.");
                ConnectionManagementServiceManager.setBinder(binder);
                mCmsManager = ConnectionManagementServiceManager.getInstance();
            }
        }
    };

    /**
     * 画面情報取得処理.
     *
     * @see            "-"
     */
    public void getScreenInfo() {
        //・インスタンス取得
        WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);

        //・画面情報取得
        DisplayMetrics displayMetrics = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(displayMetrics);

        //画面サイズ情報
        int[] screenSizeInfo = new int[ComDefine.COM_SCREEN_ELEMENT_NUM];

        //・画面幅設定
        //  画面情報->画面幅 = dMetrics.widthPixels
        screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_WIDTH] = displayMetrics.widthPixels;

        //・画面高さ設定
        //  画面情報->画面高さ = dMetrics.heightPixels
        screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_HEIGHT] = displayMetrics.heightPixels;

        ComUtil.outputDebug("ScreenInfo Width:" + displayMetrics.widthPixels
                + " Height:" + displayMetrics.heightPixels);

        //・画面サイズ設定
        if (Arrays.equals(screenSizeInfo, ComDefine.COM_SCREEN_WH_7INCH)) {
            //  ・[画面幅=1280 && 画面高さ=768]
            //    ・画面情報->画面サイズ = 0 (7inch)
            //幅
            ComResidentDataInfo.getInstance().setDiagScreenInfoForWidth(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_WIDTH]);
            //高さ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForHeight(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_HEIGHT]);
            //画面サイズ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForSize(ComDefine.COM_SCREENSIZE_7INCH);
        } else if (Arrays.equals(screenSizeInfo, ComDefine.COM_SCREEN_WH_8_4INCH)) {
            //  ・[画面幅=1024 && 画面高さ=768]
            //    ・画面情報->画面サイズ = 1 (8.4inch)
            //幅
            ComResidentDataInfo.getInstance().setDiagScreenInfoForWidth(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_WIDTH]);
            //高さ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForHeight(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_HEIGHT]);
            //画面サイズ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForSize(ComDefine.COM_SCREENSIZE_8_4INCH);
        } else if (Arrays.equals(screenSizeInfo, ComDefine.COM_SCREEN_WH_10_25INCH)) {
            //  ・[画面幅=1920 && 画面高さ=720]
            //    ・画面情報->画面サイズ = 2 (10.25inch)
            //幅
            ComResidentDataInfo.getInstance().setDiagScreenInfoForWidth(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_WIDTH]);
            //高さ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForHeight(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_HEIGHT]);
            //画面サイズ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForSize(ComDefine.COM_SCREENSIZE_10_25INCH);
        } else if (Arrays.equals(screenSizeInfo, ComDefine.COM_SCREEN_WH_10_1INCH)) {
            //  ・[画面幅=1920 && 画面高さ=1200]
            //    ・画面情報->画面サイズ = 3 (10.1inch)
            //幅
            ComResidentDataInfo.getInstance().setDiagScreenInfoForWidth(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_WIDTH]);
            //高さ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForHeight(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_HEIGHT]);
            //画面サイズ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForSize(ComDefine.COM_SCREENSIZE_10_1INCH);
        } else if (Arrays.equals(screenSizeInfo, ComDefine.COM_SCREEN_WH_10_1INCH_PORTRAIT)) {
            //  ・[画面幅=1200 && 画面高さ=1920]
            //    ・画面情報->画面サイズ = 4 (10.1inch(portrait))
            //幅
            ComResidentDataInfo.getInstance().setDiagScreenInfoForWidth(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_WIDTH]);
            //高さ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForHeight(
                    screenSizeInfo[ComDefine.COM_SCREEN_ELEMENT_HEIGHT]);
            //画面サイズ
            ComResidentDataInfo.getInstance().setDiagScreenInfoForSize(ComDefine.COM_SCREENSIZE_10_1INCH_PORTRAIT);
        } else {
            //  ・[上記以外]
            //    ・画面情報->画面サイズ = -1(未取得)
            //初期化処理で画面サイズ-1を設定
            ComResidentDataInfo.getInstance().initDiagScreenInfo();
        }

        ComUtil.outputDebug("ScreenInfo Size:" + ComResidentDataInfo.getInstance().getDiagScreenInfoForSize());
    }

    /**
     * (外)Pellet通知.
     *
     * @param pellet [in] pelletデータ
     * @see            "-"
     */
    private void internalOnNotifyPellet(int[] pellet) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onNotifyPellet]");
        ComUtil.outputDebug("Pellet:" + Arrays.toString(pellet));

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnNotifyPellet(pellet);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
    }

    /**
     * (外)IndicationCode通知.
     *
     * @param indicationCode [in] indicationCodeデータ
     * @see            "-"
     */
    private void internalOnNotifyIndicationCode(int indicationCode) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[onNotifyIndicationCode]");
        ComUtil.outputDebug("IndicationCode:" + indicationCode);

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setOnNotifyIndicationCode(indicationCode);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
    }

    /**
     *  (外)VSMのnotifyStatus
     *
     * @param value [in] value(status)データ
     * @see            "-"
     */
    private void internalVsmNotifyStatus(int value) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[VSM_notifyStatus] value = " + value);

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setVsmNotifyStatus(value);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_VSMNOTIFY_STATUS, param1, param2);
    }

    /**
     *  (外)FOTAのonResultコールバック
     *
     * @param type [in] FOTA(UPDATE_STATUS)データ
     * @see            "-"
     */
    private void internalFotaOnResult(byte type) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        ComUtil.outputDebug("[FOTA_onResult] type = " + (type&0xFF));

        //TmpRecieveDataに受信イベントデータを一時保管
        mTmpReceiveData.setFotaOnResult(type);

        //マトリクスコール
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_FOTAONRESULT, param1, param2);
    }

    /*------------------------------------------------------------------------------------------------*/

    // -------------------------------------------------------------------------
    /*!
        PROXI_SDARS_PRESENCE/ME_SDARS_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private boolean checkSdarsPresence() {
        boolean result; //チェック結果

        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            PROCESSBLOCK:
            {
                //・VehicleConfig取得(ME_SDARS_PRESENCE)←→VehicleConfigManager
                //  VehicleConfigManager.getInstance().getByte(key="ME_SDARS_PRESENCE", Byte& value)
                int ret; //戻り値
                VCByte vcByte = new VCByte(); //取得情報
                ret = VehicleConfigManager.getInstance().getByte("ME_SDARS_PRESENCE", vcByte);
                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                        + " vcByte=" + vcByte.value);

                //戻り値チェック
                if (ret == VehicleConfigManager.ERR_FAILED) {
                    //  ・[戻り値=ERR_FAILED]
                    ComUtil.outputDebug("getByte error");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //取得値チェック
                if ((vcByte.value == 1) || (vcByte.value == 2)) {
                    //  ・[value = 1(X40) or 2(X28)]
                    ComUtil.outputDebug("getByte value Present");
                    //チェック結果にエラーを設定
                    result = true;
                    break PROCESSBLOCK;
                }

                //チェック結果にエラーを設定
                result = false;
            }
        } else {
            // Atl系の場合
            PROCESSBLOCK:
            {
                //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                int ret; //戻り値
                VCByte vcByte = new VCByte(); //取得情報
                ret = VehicleConfigManager.getInstance().getByte("PROXI_SDARS_PRESENCE", vcByte);
                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                        + " vcByte=" + vcByte.value);

                //戻り値チェック
                if (ret == VehicleConfigManager.ERR_FAILED) {
                    //  ・[戻り値=ERR_FAILED]
                    ComUtil.outputDebug("getByte error");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //取得値チェック
                if (vcByte.value == DIAG_PROXI_SDARS_PRESENCE_ABSENT) {
                    //  ・[value = 0(Absent)]
                    ComUtil.outputDebug("getByte value absent");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //チェック結果に正常設定
                result = true;
            }
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_NAV_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/10/29      K.Matsuo
    */
    @SuppressWarnings("deprecation")
    private boolean checkNavPresence() {
        boolean result; //チェック結果

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_NAV_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_NAV_PRESENCE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte("PROXI_NAV_PRESENCE", vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_NAV_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        TBM取得
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo         https://developer.android.com/reference/android/net/NetworkCapabilities#hasCapability(int)
    */
    public boolean checkTbmNetwork() {
        boolean result = false;
        int tbmLatestConnectionStatus = ComDefine.COM_DIAG_DTC_NOT_TESTED;               // 今回判定したTBM接続状態
        int tbmCurrentConnectionStatus = mComResidentDataInfo.getTbmConnectionStatus();  // 現在のTBM接続状態
        
        ConnectivityManager connectivityManager =
             (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        
        Network[] networks = connectivityManager.getAllNetworks();
        Network tbmNetwork = null;
        for (Network network : networks) {
            NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(network);
            if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_TCU)
                    && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                tbmNetwork = network;
                //ComUtil.outputDebug("found NetworkCapabilities info = " + caps.toString());
                tbmLatestConnectionStatus = ComDefine.COM_DIAG_DTC_RESTORE;
                break;
            }
        }
        
        if(tbmNetwork == null){
            //ComUtil.outputDebug("NetworkCapabilities not found");
            tbmLatestConnectionStatus = ComDefine.COM_DIAG_DTC_OCCUR;
        }
        
        if(tbmLatestConnectionStatus != tbmCurrentConnectionStatus){
            // 状態が変化している場合は、Trueを返し、TBMの状態を更新する。
            result = true;
            ComUtil.outputDebug("ConnectionStatus : Current = " + tbmCurrentConnectionStatus + ", Latest = " + tbmLatestConnectionStatus);
            tbmCurrentConnectionStatus = tbmLatestConnectionStatus;
            mComResidentDataInfo.setTbmConnectionStatus(tbmCurrentConnectionStatus);
        }
        
        return result;
    }

    // -------------------------------------------------------------------------
    /*! 
        MediaHUB情報取得
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/09/09      K.Matsuo        CMSから情報を取得する。
    */
    public void getMediaHubInfo() {
        if( mCmsManager != null ){
            MediaHubInfoResult result = mCmsManager.getMediaHubInformation();
            if( result == null ){
                // 情報が取れていないのでここで終了する。
                ComUtil.outputDebug("MediaHUB information could not be obtained.");
                return;
            }
            
            // MediaHubInfoのチェック処理
            checkMediaHubInfo(result);
            
            // MediaHubInfo Log /////////////////
            //outputMediaHubInfo(result);
                
        } else {
            ComUtil.outputDebug("mCmsManager is null.");
        }
    }
        
    // -------------------------------------------------------------------------
    /*! 
        MediaHUB情報チェック処理
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/09/09      K.Matsuo        CMSから情報をチェックする。
    */
    private void checkMediaHubInfo(MediaHubInfoResult info){
        int latestUmhPortDtcStatus = ComDefine.COM_DIAG_DTC_NOT_TESTED;        // この関数内で判定した最新のDTC情報
        int setPort = 0;                                                       // 設定するPort番号(0固定(Port1のみ))
        int usbAvailableNum = mComResidentDataInfo.getUmhPortAvailableNum();   // 有効USBポート数(USB_PRESENCE)
        boolean flgOccur = false;                                              // OCCURが取得情報に存在した
        boolean flgRestore = false;                                            // RESTOREが取得情報に存在した

        if(info == null){
            // 情報が取れていないため処理するものがないのでここで終了する。
            ComUtil.outputDebug("info is null.");
            return;
        }
        
        PROCESSBLOCK: {
            ErrorCode errorCode = info.getErrorCode();
            if(errorCode == ErrorCode.OK){
                
                boolean isExpectedHub = info.isExpectedHub();
                if(isExpectedHub == false){
                    // 期待のHUBではないのでOCCURとする。
                    flgOccur = true;
                    if(mUmhLogControl != UMH_LOG_CONTROL_ERROR_B){
                        ComUtil.outputDebug("OCCUR infoB: isExpectedHUB = " + isExpectedHub);
                        mUmhLogControl = UMH_LOG_CONTROL_ERROR_B;
                    }
                    break PROCESSBLOCK;
                }
                
                int groupSize = info.getGroups().size();
                //ComUtil.outputDebug("Groups num = " + groupSize);
            
                int groupNumber;
                for(int i = 0; i < groupSize; i++){
                    groupNumber = info.getGroups().get(i).getGroupNumber();
                    if( (groupNumber > usbAvailableNum ) || ( groupNumber <= 0 ) ) {
                        // 設定されているGroup番号が、あり得ない数字のため、ここでContinueする。
                        //  - Group番号が0以下：Group番号的にあり得ない(Group番号は1始まり)
                        //  - Group番号が有効範囲より大きい：DTCで通知するポート番号(USB_PRESENCE）を超えている。
                        continue;
                    }
                    
                    for(int j = 0; j < info.getGroups().get(i).getPorts().size(); j++){
                        
                        if(!info.getGroups().get(i).getPorts().get(j).isExpected()){
                            // 期待外のものであり判定不要のため、ここでContinueする。
                            continue;
                        }
                        
                        if(info.getGroups().get(i).getPorts().get(j).isActual()){
                            // 割り当てが期待されているポートである。
                            flgRestore = true;
                        } else {
                            // 割り当てが期待されていないポートであるためOCCURとする。
                            flgOccur = true;
                            if(mUmhLogControl != UMH_LOG_CONTROL_ERROR_C){
                                ComUtil.outputDebug("OCCUR infoC: groupNumber = " + groupNumber + 
                                                    ", PortsNumber = " + info.getGroups().get(i).getPorts().get(j).getPortNumber() +
                                                    ", isActual = false");
                                mUmhLogControl = UMH_LOG_CONTROL_ERROR_C;
                            }
                            break PROCESSBLOCK;
                        }
                    }
                }
            } else {
                // CMS取得状態が正常でないためOCCURとする。
                flgOccur = true;
                if(mUmhLogControl != UMH_LOG_CONTROL_ERROR_A){
                    ComUtil.outputDebug("OCCUR infoA: errorCode = " + errorCode);
                    mUmhLogControl = UMH_LOG_CONTROL_ERROR_A;
                }
            }
        }
        
        if( !flgOccur ){
            // ここまででエラーが発生していなければ、「正常」扱いとする。
            if(mUmhLogControl != UMH_LOG_CONTROL_SUCCESS){
                ComUtil.outputDebug("USB Media HUB Status is OK");
                mUmhLogControl = UMH_LOG_CONTROL_SUCCESS;
            }
        }

        // OCCUR/RESTORE/NOT_TESTED判定
        if( flgOccur ){
            // OCCURが存在する。
            latestUmhPortDtcStatus = ComDefine.COM_DIAG_DTC_OCCUR;
        } else if( flgRestore ){
            // RESTOREが存在する。
            latestUmhPortDtcStatus = ComDefine.COM_DIAG_DTC_RESTORE;
        } else {
            // どちらも存在しない（CMSから情報を取得している場合、あり得ないはず。
            latestUmhPortDtcStatus = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        }

            
        // 現在の情報と最新の情報の比較(Port1(0)のみ)
        if(latestUmhPortDtcStatus != mComResidentDataInfo.getUmhPortDtcStatus(setPort)){
            // 情報が異なるので最新の情報に書き換え、送信フラグも立てる。
            mComResidentDataInfo.setUmhPortDtcStatus(setPort, latestUmhPortDtcStatus);
            mComResidentDataInfo.setUmhPortDtcSendFlg(setPort, true);
        }
        
        // 最初から15秒間はOCCURを検知してもNOT_TESTEDをDiagService内部で記憶し、送信フラグも立てない(Port1(0)のみ)
        if(mDiagSystem.mUmhIgnoreOccurCnt < ComDefine.COM_DIAG_UMH_IGNORE_OCCUR_CNT){
            // 15秒経過していない
            if(latestUmhPortDtcStatus == ComDefine.COM_DIAG_DTC_OCCUR){
                // OCCURが設定されている
                mComResidentDataInfo.setUmhPortDtcStatus(setPort, ComDefine.COM_DIAG_DTC_NOT_TESTED);
                mComResidentDataInfo.setUmhPortDtcSendFlg(setPort, false);
            }
        }
        
        return;
    }
    
    private void outputMediaHubInfo(MediaHubInfoResult info){
        if(info == null){
            ComUtil.outputDebug("info is null.");
            return;
        }
        
        StringBuffer strBuf = new StringBuffer();
        
        // ログ出力回数を減らすために、ログ取得後の改行目印として"@"を使用する。
        /// MediaHubInfoResult
        strBuf.append("MediaHubInfoResult : " + 
            "ErrorCode["       + info.getErrorCode() + 
            "], isExpHUB["     + info.isExpectedHub() + 
            "], ExpVendorID["  + info.getExpectedVendorId() + 
            "], ExpProductID[" + info.getExpectedProductId() + 
            "], ActVendorID["  + info.getActualVendorId() + 
            "], ActProductID[" + info.getActualProductId() + 
            "]@");
            
        // MediahubPortGroupInfo
        int i = 0;
        int j = 0;
        strBuf.append("Groups num = " + info.getGroups().size() + "@");
        for(i=0; i < info.getGroups().size(); i++){
            strBuf.append("Ports num  ="  + info.getGroups().get(i).getPorts().size() + "@");
            strBuf.append("PortGroupInfo No." + i + " : GroupNumber [" + info.getGroups().get(i).getGroupNumber() +"]@");
            for(j=0; j < info.getGroups().get(i).getPorts().size(); j++){
                strBuf.append(" - PortInfo No." + j + "@");
                strBuf.append("  -- PortNumber[" + info.getGroups().get(i).getPorts().get(j).getPortNumber() + 
                    "], Location["   + info.getGroups().get(i).getPorts().get(j).getLocation() +
                    "], isExpected[" + info.getGroups().get(i).getPorts().get(j).isExpected() + 
                    "], isActual["   + info.getGroups().get(i).getPorts().get(j).isActual() +
                    "]@");
            }
        }
        
        ComUtil.outputDebug(strBuf.toString());

    }

    // -------------------------------------------------------------------------
    /*!
        PNetかどうかをチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/11/19      K.Matsuo
    */
    @SuppressWarnings("deprecation")
    private void getVehicleConfigCanArchiPnet() {
        boolean result; //チェック結果

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(CAN_ARCHI)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="CAN_ARCHI", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value != 0x03) {
                //  ・[value = 0x03(PNet以外)]
                ComUtil.outputDebug("getByte value NOT PNet");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常(PNetだった)設定
            result = true;
        }
    
        // DiagService内で記憶する。
        mComResidentDataInfo.setVcCanArchiPnet(result);

        return;
    }
    
    // -------------------------------------------------------------------------
    /*!
    テストコード Matrix実行
    This function is used for debugging on PC of DiagService.
    Do not use this source code in other purposes.
    @param            -
    @return            -
    @see            -
    @history        Date            Name            Note
                    2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_MtxRun_System() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_START, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_START, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_START, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_START, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_STARTUP_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_STARTUP_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_STARTUP_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_STARTUP_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_SHUTDOWN_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_SHUTDOWN_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_SHUTDOWN_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_SHUTDOWN_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_RESTART_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_RESTART_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_RESTART_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_RESTART_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_END, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_END, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_END, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_PROCESS_END, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTART, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTOP, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTOP, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTOP, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPSTOP, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESUME, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESUME, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESUME, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESUME, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONAPPRESTART, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_8580, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_8580, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_8580, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_8580, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28D, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28D, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28D, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28D, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28E, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28E, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28E, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D28E, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D289_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D289_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D289_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D289_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D288_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D288_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D288_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D288_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODESTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODESTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODESTART, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODESTART, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODEEND, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODEEND, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODEEND, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONMODEEND, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_ANS, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_ANS, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D283_NOTIFY, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D283_NOTIFY, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D283_NOTIFY, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D283_NOTIFY, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONLOCATIONCHANGED, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONLOCATIONCHANGED, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONLOCATIONCHANGED, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONLOCATIONCHANGED, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRESPONSE, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);

        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_IDLE);        //アイドル
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);        //運用中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);    //運用中(DIAG要求中)
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        mDiagSystem.setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);        //System停止中
        mDiagSystem.matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);

    }

}
