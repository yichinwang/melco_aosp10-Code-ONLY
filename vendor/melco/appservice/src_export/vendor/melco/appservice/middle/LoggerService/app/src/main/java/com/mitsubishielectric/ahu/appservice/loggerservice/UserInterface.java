/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.TmpReceiveData;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogDiagManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("RedundantThrows")
public class UserInterface extends Service {
    // *****************************************************************************
    // 定数定義
    /* Key Map Mask */
    private static final byte   MASK_BROWS_ENTER    = (0x01);   //Browse/Enter pressed
    private static final byte   MASK_SCREEN_OFF     = (0x08);   //Screen OFF pressed
    
    //ClassName
    @SuppressWarnings("CanBeFinal")
    String mClassName = LoggerService.class.getCanonicalName();


    // *****************************************************************************
    // メンバ変数
    @SuppressWarnings("UnusedAssignment")
    private byte[] mPrevKeyMap = null;     //前回通知されたHWキーマップ状態
    private SamNotificationCallback mSamNotificationCallback = new SamNotificationCallback();  // SAMProxy
    private SecurityNotificationReceiver mSamNotificationReceiver = null;
    private long mLastSamSeqId = -1;

    //InfotainmentStateManagerService IF
    @SuppressWarnings("WeakerAccess")
    protected IInfotainmentStateManagerService mIsmService;


    //共通クラス
    private final LoggerServiceMtx mLoggerService = LoggerServiceMtx.getInstance(); //LoggerServiceMtxクラス
    private final TmpReceiveData mTmpReceiveData = TmpReceiveData.getInstance();    //TmpReceiveDataクラス
	private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance(); //System停止時未初期化データ管理

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final UserInterface M_THISINSTANCE = new UserInterface();

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param          -
        @return         -
        @see
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    public static UserInterface getInstance() {
        return M_THISINSTANCE;
    }

    public final ServiceConnection mExtendedServiceManagerConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            //・[ExtendedServiceManager手続き]
            //    ・[onServiceConnected受信時]
            //         ・setBinder
            //         ・ExtendedServiceManager準備状態：完了
            //         ・VehiclePowerServiceManager手続き処理
            if (null == service) {
                ComUtil.outputDebug("ExtendedServiceManager binder is null");
                return;
            }

            ComUtil.outputDebug("ExtendedServiceManager connected");
            ExtSrvManager.setBinder(service);

            mLoggerService.mExtendedServiceManagerReady = LoggerServiceMtx.ReadyInfo.READY;

            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            //マトリクスコール(起動)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            ComUtil.outputDebug("ExtendedServiceManager disconnected");
        }
    };

    public final ServiceConnection mIsmConnection = new ServiceConnection() {          //★
        @Override                                                                      //★
        public void onServiceConnected(ComponentName name, IBinder service) {          //★
            if (null == service) {                                                     //★
                ComUtil.outputDebug("ISM binder is null");                             //★
                mComResidentDataInfo.setIsmInterface(null);                            //★
                return;                                                                //★
            }                                                                          //★
            ComUtil.outputDebug("ISM connected");                                      //★
            mIsmService = IInfotainmentStateManagerService.Stub.asInterface(service);  //★
            mComResidentDataInfo.setIsmInterface(mIsmService);                         //★
            if( mLoggerService.mSendLoggingStatusISM ){                                //★
                // 未送信であるため、ISMとの接続後に送信する。                         //★
                mLoggerService.sendLoggingAvailabilitySatusToISM();                    //★
            }                                                                          //★
        }                                                                              //★
                                                                                       //★
        @Override                                                                      //★
        public void onServiceDisconnected(ComponentName componentName) {               //★
            ComUtil.outputDebug("ISM disconnected");                                   //★
            mComResidentDataInfo.setIsmInterface(null);                                //★
        }                                                                              //★
    };                                                                                 //★


    @Override
    public void onCreate() {
        mPrevKeyMap = new byte[ComDefine.COM_LOG_KEY_MAP_DATA_LENGTH];
        
        // ESM Broadcast notification register
        registerReceiver(mBroadcastReceiver, new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT), Const.ACCESS_MELCO_SERVICES, null);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        //・[ExtendedServiceManager手続き]
        //    ・[onStartCommand受信時]
        //　　    ・M_THISINSTANCE.attachBaseContext(getApplicationContext());
        ComUtil.outputDebug("onStartCommand start");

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
            //　　    ・[bindService実施済]
            //            ・setBinder
            //            ・ExtendedServiceManager準備状態：完了
            //            ・VehiclePowerServiceManager手続き処理
            try {
                int param1;             //マトリクス第一引数
                List<Byte> param2;      //マトリクス第二引数

                //初期化
                param1 = 0;
                param2 = new ArrayList<>();

                IBinder binder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                //noinspection ConstantConditions
                ExtSrvManager.setBinder(binder);

                //マトリクスコール(起動)
                mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                        .MTX_EVENT_PROCESS_STARTUP, param1, param2);
            } catch (IllegalArgumentException ex) {
                ComUtil.outputDebug("onStartCommand setBinder error");
            }
        } else {
            //　　    ・[bindService未実施]
            //            ・bindService
            Intent intentEsm = new Intent();
            intentEsm.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(intentEsm, mExtendedServiceManagerConnection, BIND_AUTO_CREATE);
        }

        return START_STICKY;
    }

    //Process終了
    @Override
    public void onDestroy() {
        ComUtil.outputDebug("onDestroy start");

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //マトリクスコール(終了)
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

//    public final ILogdogNotificationListener mLogdogNotificationListener = new LogdogNotificationListener() {
//        @Override
//        public void notifyLogStartResult(boolean isStarted, int enabledExtraInfo, int outputKind,
//                                      int kindExtraInfo, int triggerKind, boolean isShowPopup) {
//            ComUtil.outputDebug("notifyLogStartResult");
//            internalNotifyLogStartResult(isStarted, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, isShowPopup);
//        }
//
//        @Override
//        public void notifyBackupResult(boolean isSuccess, int enabledExtraInfo, int outputKind, int kindExtraInfo,
//                                       int triggerKind, String directoryName,
//                                       boolean isShowPopup) {
//            ComUtil.outputDebug("notifyBackupResult");
//            internalNotifyBackupResult(isSuccess, enabledExtraInfo, outputKind, kindExtraInfo,
//                    triggerKind, directoryName, isShowPopup);
//        }
//
//        @Override
//        public void NotifyScreenCaptureEndResult(boolean isSuccess, int enabledExtraInfo, int outputKind,
//                                              String directoryName, boolean isShowPopup) {
//            ComUtil.outputDebug("NotifyScreenCaptureEndResult");
//            internalNotifyScreenCaptureEndResult(isSuccess, enabledExtraInfo, outputKind, directoryName, isShowPopup);
//        }
//
//        @Override
//        public void notifyConfigChangeResult(String configKind, boolean isEnabled) {
//            ComUtil.outputDebug("notifyConfigChangeResult");
//        }
//
//        @Override
//        public void notifyExtLoggingEnabled(boolean enabled) {
//            ComUtil.outputDebug("notifyExtLoggingEnabled");
//        }
//    };
//

    public final ILogdogDiagNotificationListener mLogdogDiagNotificationListener = new ILogdogDiagNotificationListener.Stub() {
        @Override
        public void notifyLogStartResult(boolean result, int kindExtraInfo, boolean isShowPopup) throws RemoteException {
            ComUtil.outputDebug("notifyLogStartResult");
            internalNotifyLogStartResult(result, kindExtraInfo, isShowPopup);
        }
    
        @Override
        public void notifyLogEndResult(boolean logResult, boolean moveResult, int outputKind, int kindExtraInfo, String fileName, boolean isShowPopup) throws RemoteException {
            ComUtil.outputDebug("notifyLogEndResult");
            internalNotifyLogEndResult(logResult, moveResult, outputKind, kindExtraInfo, fileName, isShowPopup);
        }
        
        @Override
        public void notifyScreenCaptureEndResult(boolean result, int outputKind, String fileName, boolean isShowPopup) throws RemoteException {
            ComUtil.outputDebug("NotifyScreenCaptureEndResult");
            internalNotifyScreenCaptureEndResult(result, outputKind, fileName, isShowPopup);
        }

        @Override
        public void notifyExtLoggingEnabled(boolean enabled) throws RemoteException {
            ComUtil.outputDebug("notifyExtLoggingEnabled");
        }

    };

    public final IExternalInputKeyServiceListener mExternalInputKeyServiceListener
            = new IExternalInputKeyServiceListener.Stub() {
                @Override
                public void onKeyCB(int key, int value, int priority) throws RemoteException {
                    ComUtil.outputDebug("onKeyCB");
                    internalOnKeyCb(key, value, priority);
                }

                @Override
                public void onKeyShortPressCB(int key) throws RemoteException {
                    ComUtil.outputDebug("onKeyShortPressCB");
                }
            
                @Override
                public void onKeyLongPressCB(int key) throws RemoteException {
                    ComUtil.outputDebug("onKeyLongPressCB");
                }
            };

    public final ICpuComServiceListener mCpuComServiceCallBack = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand command) throws RemoteException {
            ComUtil.outputDebug("onReceiveCmd callback");
            internalOnReceiveCmd(command);
        }
    };

    public final ICpuComServiceErrorListener mCpuComServiceErrCallBack = new ICpuComServiceErrorListener.Stub() {
        @Override
        public void onError(int errors, CpuCommand command) throws RemoteException {
            ComUtil.outputDebug("onError callback");
        }
    };

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread.
     */
    public final IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {
        @Override
        public void onAppStart() throws RemoteException {
            ComUtil.outputDebug("[onReceiveEvent] onAppStart");

            //・[LogdogService手続き]
            //    ・Intent service = new Intent("com.mitsubishielectric.ahu.fw.logdogservice.BIND");
            //    ・service.setPackage("com.mitsubishielectric.ahu.fw.logdogservice");
            //    ・bindService(service, mServiceConnection, Service.BIND_AUTO_CREATE);
            //      ※非同期API(onServiceConnected受信)
            
            //・ISMService手続き処理
            Intent intentIsm = new Intent();                                  //★
            intentIsm.setClassName(Const.ISM_PACKAGE, Const.ISM_SERVICE);     //★
            if ((null != intentIsm) && (null != mIsmConnection)) {            //★
                bindService(intentIsm, mIsmConnection, BIND_AUTO_CREATE);     //★
            }else{                                                            //★
                ComUtil.outputDebug("@@@intent or callback = NULL@@@");       //★
            }                                                                 //★

            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            //マトリクスコール(開始)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_PROCESS_START, param1, param2);
        }

        @Override
        public void onAppRestart() throws RemoteException {
            ComUtil.outputDebug("[onReceiveEvent] onAppRestart");

            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            //onAppRestart()受信設定
            mLoggerService.mRestartResumeFlag = 1;

            //マトリクスコール(再開)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_PROCESS_RESTART, param1, param2);
        }

        @Override
        public void onAppStop() throws RemoteException {
            ComUtil.outputDebug("[onReceiveEvent] onAppStop");

            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            //マトリクスコール(停止)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_PROCESS_STOP, param1, param2);
        }

        @Override
        public void onAppResume() throws RemoteException {
            ComUtil.outputDebug("[onReceiveEvent] onAppResume");
            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            //onAppResume()受信設定
            mLoggerService.mRestartResumeFlag = 2;

            //マトリクスコール(再開)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_PROCESS_RESTART, param1, param2);
        }
    };

    public final ExtPopupNotificationListener mExtPopupNotificationListener = new ExtPopupNotificationListener() {
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
            ComUtil.outputDebug("onListViewGetView");
            return null;
        }

        @Override
        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {
            ComUtil.outputDebug("onSeekBarProgressChanged");
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            ComUtil.outputDebug("onStateChanged");
        }
    };

    /**
     * SAM Proxy
     */
    public final void registerSamListener() {
        if (mSamNotificationCallback != null && mSamNotificationReceiver == null) {
            mSamNotificationReceiver = new SecurityNotificationReceiver(mSamNotificationCallback);
            mSamNotificationReceiver.start();
        }
    }
    
    public void terminateSamListener() {
        if (mSamNotificationReceiver != null) {
            mSamNotificationReceiver.stop();
            mSamNotificationReceiver = null;
        }
    }

    class SamNotificationCallback implements ISecurityNotificationCallback {
        public void onNotify(boolean enabled, long seqId) {
            internalSAMonNotify(enabled, seqId);
        }
    }
  
    /**
     * SAM受信通知.
     * void ISAMNotificationCallback.onNotoify(boolean enabled, long seqId).
     *
     * @param   enabled    [in] データの有効／無効.
     * @param   seqId      [in] シーケンスID
     * @see     "-"
     */
    private void internalSAMonNotify(boolean enabled, long seqId) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();
    
        if(seqId <= mLastSamSeqId){
            // 通知されたseqIdが前回以下の値の場合、無視する。(ログはガンガン通知されるなら出さない）
            ComUtil.outputDebug("Notified seqId(" + seqId + ") is not larger than current seqId(" + mLastSamSeqId + ")");
            return;
        }

        // seqId 更新
        mLastSamSeqId = seqId;

        byte samStatus = 0x00;
        if(enabled){
            // trueとして扱う
            samStatus = 0x01;
        } else {
            // falseとして扱う
            samStatus = 0x00;
        }
        
        mComResidentDataInfo.setSAMStatus(samStatus);
        ComUtil.outputDebug("enabled = " + enabled + ", seqId = " + seqId + ", samStatus = " + samStatus);
            
        // マトリクスコール(SAM Status通知)
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
         .MTX_EVENT_NOTIFY_SAM_STATUS, param1, param2);
    }
            
            
    /**
     * バックアップ開始通知.
     * void ILogdogNotificationListener.notifyLogStartResult(boolean isStarted, int enabledExtraInfo,
     * int outputKind, int kindExtraInfo, int triggerKind).
     *
     * @param   isStarted           [in] バックアップ開始可否.
     * @param   enabledExtraInfo    [in] バックアップ可否付随情報.
     * @param   outputKind          [in] ログの出力先種別.
     * @param   kindExtraInfo       [in] バックアップ種別付随情報.
     * @param   triggerKind         [in] バックアップトリガ種別.
     * @see     "-"
     */
    private void internalNotifyLogStartResult(boolean result, int kindExtraInfo, boolean isShowPopup) {
        ComUtil.outputDebug("[notifyLogStartResult]");
        ComUtil.outputDebug(String.format(Locale.US,
                "result:%s kindExtraInfo:%d isShowPopup:%s",
                 result, kindExtraInfo, isShowPopup));

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //TmpReceiveDataに受信イベントデータを一時保管
        TmpReceiveData.NotifyLogStartResult rcvInfo = new TmpReceiveData.NotifyLogStartResult();
        rcvInfo.mResult = result;
        rcvInfo.mKindExtraInfo = kindExtraInfo;
        rcvInfo.mIsShowPopup = isShowPopup;
        mTmpReceiveData.setOnNotifyLogStartResult(rcvInfo);

        if (result) {
            //・triggerKind:TRIGGER_TYPE_DIAG
            //・isStarted:true
            //マトリクスコール(Logging(LogBackup)開始成功)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        } else {
        
            // 「未挿入でエラーか」どうかわからないため、エラーの場合は、とりあえず次のメディアに遷移する。
            //マトリクスコール(Logging(LogBackup)開始失敗(継続可))
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        
            //if ((LogdogConstants.ENABLE_INFO_NOT_INSERTED == enabledExtraInfo)
            //        || (LogdogConstants.ENABLE_INFO_EXTERNALLOGGER_DISABLED == enabledExtraInfo)) {
            //    //・triggerKind:TRIGGER_TYPE_DIAG
            //    //・isStarted:false
            //    //・enabledExtraInfo：ENABLE_INFO_NOT_INSERTED or
            //    //   ENABLE_INFO_EXTERNALLOGGER_DISABLED
            //    //マトリクスコール(Logging(LogBackup)開始失敗(継続可))
            //    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
            //            .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
            //} else {
            //    //・triggerKind:TRIGGER_TYPE_DIAG
            //    //・isStarted:false
            //    //・enabledExtraInfo：ENABLE_INFO_NOT_INSERTED,
            //    //   ENABLE_INFO_EXTERNALLOGGER_DISABLED以外すべて
            //    //マトリクスコール(Logging(LogBackup)開始失敗(継続不可))
            //    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
            //            .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
            //}
        }
    }

    /**
     * ログバックアップ要求結果通知.
     * void ILogdogNotificationListener.notifyBackupResult(boolean isSuccess, int enabledExtraInfo,
     * int outputKind, int kindExtraInfo, int triggerKind, String directoryName).
     *
     * @param   isSuccess           [in] バックアップ成否.
     * @param   enabledExtraInfo    [in] バックアップ可否付随情報.
     * @param   outputKind          [in] ログの出力先種別.
     * @param   kindExtraInfo       [in] バックアップ種別付随情報.
     * @param   triggerKind         [in] バックアップトリガ種別.
     * @param   directoryName       [in] 取得したログのディレクトリ名.
     * @see     "-"
     */
    private void internalNotifyLogEndResult(boolean logResult, boolean moveResult, int outputKind,
                                            int kindExtraInfo, String fileName, boolean isShowPopup) {
        ComUtil.outputDebug("[notifyLogEndResult]");
        ComUtil.outputDebug(String.format(Locale.US,
                "logResult:%s moveResult:%s outputKind:%d kindExtraInfo:%d "
                        + "fileName:%s isShowPopup:%s",
                logResult, moveResult, outputKind, kindExtraInfo, fileName, isShowPopup));

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //TmpReceiveDataに受信イベントデータを一時保管
        TmpReceiveData.NotifyLogEndResult rcvInfo = new TmpReceiveData.NotifyLogEndResult();
        rcvInfo.mLogResult = logResult;
        rcvInfo.mMoveResult = moveResult;
        rcvInfo.mOutputKind = outputKind;
        rcvInfo.mKindExtraInfo = kindExtraInfo;
        rcvInfo.mFileName = fileName;
        rcvInfo.mIsShowPopup = isShowPopup;
        mTmpReceiveData.setOnNotifyLogEndResult(rcvInfo);

        //・triggerKind:TRIGGER_TYPE_DIAG
        //マトリクスコール(Logging(LogBackup)実施(成功/失敗))
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        
        // USB挿入の通知は来ないはずだが念のため置いておく
        //} else if (LogdogConstants.TRIGGER_TYPE_USB == triggerKind) {
        //    //・triggerKind:TRIGGER_TYPE_USB
        //    //マトリクスコール(Logging(UsbInsertion)実施(成功/失敗))
        //    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
        //            .MTX_EVENT_USBINSERTION, param1, param2);
        //}
    }

    /**
     * screenshot取得要求結果通知.
     * void ILogdogNotificationListener.NotifyScreenCaptureEndResult(boolean isSuccess,
     * int enabledExtraInfo, int outputKind, String directoryName).
     *
     * @param   isSuccess           [in] screenshot取得要求結果.
     * @param   enabledExtraInfo    [in] screenshot取得可否付随情報.
     * @param   outputKind          [in] ログの出力先種別.
     * @param   directoryName       [in] 取得したログのディレクトリ名.
     * @see     "-"
     */
    private void internalNotifyScreenCaptureEndResult(boolean result, int outputKind, String fileName, boolean isShowPopup) {
        ComUtil.outputDebug("[NotifyScreenCaptureEndResult]");
        ComUtil.outputDebug(String.format(Locale.US,
                "result:%s outputKind:%d fileName:%s isShowPopup:%s",
                result,  outputKind, fileName, isShowPopup));

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        //TmpReceiveDataに受信イベントデータを一時保管
        TmpReceiveData.NotifyScreenCaptureEndResult rcvInfo = new TmpReceiveData.NotifyScreenCaptureEndResult();
        rcvInfo.mResult = result;
        rcvInfo.mOutputKind = outputKind;
        rcvInfo.mFileName = fileName;
        rcvInfo.mIsShowPopup = isShowPopup;
        mTmpReceiveData.setOnNotifyScreenCaptureEndResult(rcvInfo);

        if (result) {
            //・isSuccess:true
            //マトリクスコール(Logging(Screenshot)実施成功)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        } else {
            // 「未挿入でエラーか」どうかわからないため、エラーの場合は終了する。
            //マトリクスコール(Logging(Screenshot)実施失敗(継続不可))
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
            
            //if ((LogdogConstants.ENABLE_INFO_NOT_INSERTED == enabledExtraInfo)
            //        || (LogdogConstants.ENABLE_INFO_EXTERNALLOGGER_DISABLED == enabledExtraInfo)) {
            //    //・isSuccess:false
            //    //・enabledExtraInfo：ENABLE_INFO_NOT_INSERTED　or
            //    //   ENABLE_INFO_EXTERNALLOGGER_DISABLED
            //    //マトリクスコール(Logging(Screenshot)実施失敗(継続可))
            //    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
            //            .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
            //} else {
            //    //・isSuccess:false
            //    //・enabledExtraInfo：ENABLE_INFO_NOT_INSERTED,
            //    //   ENABLE_INFO_EXTERNALLOGGER_DISABLED以外すべて
            //    //マトリクスコール(Logging(Screenshot)実施失敗(継続不可))
            //    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
            //            .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
            //}
        }
    }

    /**
     * onKeyCB.
     * void IExternalInputKeyServiceListener.onKeyCB(int key, int value, int priority).
     *
     * @param   key         [in] key.
     * @param   value       [in] value.
     * @param   priority    [in] priority.
     * @see     "-"
     */
    private void internalOnKeyCb(int key, int value, int priority) {
        ComUtil.outputDebug("[onKeyCB]");
        ComUtil.outputDebug(String.format(Locale.US,"key:%d value:%d priority:%d", key, value, priority));

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();

        if ((EKey.SCREEN_OFF == key) && (EKeyAction.PRESS == value)) {
            //・key：SCREEN_OFF
            //・value：PRESS
            //マトリクスコール(Screen offキーPush)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        } else if ((EKey.BROWSE_ENTER == key) && (EKeyAction.PRESS == value)) {
            //・key：BROWSE_ENTER
            //・value：PRESS
            //マトリクスコール(Browse/EnterキーPush)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        } else {
            //上記以外
            //マトリクスコール(上記以外のキー操作)
            mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                    .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        }
    }

    /**
     * HWキーマップ状態通知(1180h).
     * void ICpuComServiceListener.onReceiveCmd(CpuCommand cpuCommand).
     *
     * @param   cpuCommand  [in] CpuCommandデータ.
     * @see     "-"
     */
    @SuppressWarnings("UnusedAssignment")
    private void internalOnReceiveCmd(CpuCommand cpuCommand) {
        List<Byte> arrayData = new ArrayList<>();
    	int paramLen;

        //ログ出力
    	//受信コマンドログ出力(最大 ComDefine.COM_LOG_KEY_MAP_DATA_LENGTH byteまでバッファに溜める）
    	if( cpuCommand.data.length < ComDefine.COM_LOG_KEY_MAP_DATA_LENGTH ){
    		paramLen = cpuCommand.data.length;
    	} else {
    		paramLen = ComDefine.COM_LOG_KEY_MAP_DATA_LENGTH;
    	}
    	
        int i = 0;
        for (i = 0; i < paramLen; i++) {
            arrayData.add(cpuCommand.data[i]);
        }
        ComUtil.outputDebug("START" + String.format(" mCmdId:0x%02x%02x", cpuCommand.cmd, cpuCommand.subCmd));
        ComUtil.outputDebugHexDump(arrayData);

        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数
        int cmdId;              //コマンドID
        byte keyMap;            //キーマップ

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();
        cmdId = 0;

        cmdId = (((cpuCommand.cmd & 0xFF) << 8) | (cpuCommand.subCmd & 0xFF));  //cmd+mSubCmd

        switch (cmdId) {
            case ComDefine.COM_LOG_HW_KEY_MAP_STATE_ANS:    //HWキーマップ状態通知(1180h)
                if (null == mPrevKeyMap) {
                    mPrevKeyMap = new byte[ComDefine.COM_LOG_KEY_MAP_DATA_LENGTH];
                }
                //noinspection ConstantConditions
                if (null == mPrevKeyMap) {
                    ComUtil.outputDebug("PrevKeyMap Initialize error");
                } else {
                    keyMap = arrayData.get(ComDefine.COM_LOG_KEY_MAP_DATA_1);
                    if ((((keyMap & MASK_SCREEN_OFF) >> 3) == ComDefine.COM_LOG_PRESSED)
                            && ((keyMap & ~MASK_SCREEN_OFF) == ComDefine.COM_LOG_NOT_PRESSED)
                            && (((mPrevKeyMap[ComDefine.COM_LOG_KEY_MAP_DATA_1] & MASK_SCREEN_OFF) >> 3)
                            == ComDefine.COM_LOG_NOT_PRESSED)) {
                        //Key Map：
                        //・Screen OFFキー(Data1 bit3)：Pressed(1)
                        //・その他全データ：All 0
                        //マトリクスコール(Screen offキーPush)
                        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
                    } else if ((((keyMap & MASK_SCREEN_OFF) >> 3) == ComDefine.COM_LOG_NOT_PRESSED)
                            && (((mPrevKeyMap[ComDefine.COM_LOG_KEY_MAP_DATA_1] & MASK_SCREEN_OFF) >> 3)
                            == ComDefine.COM_LOG_PRESSED)) {
                        //Key Map：
                        //・Screen OFFキー(Data1 bit3)：Not Pressed(0)
                        //マトリクスコール(Screen offキーRelease)
                        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
                    } else if (((keyMap & MASK_BROWS_ENTER) == ComDefine.COM_LOG_PRESSED)
                            && ((keyMap & ~MASK_BROWS_ENTER) == ComDefine.COM_LOG_NOT_PRESSED)
                            && ((mPrevKeyMap[ComDefine.COM_LOG_KEY_MAP_DATA_1] & MASK_BROWS_ENTER)
                            == ComDefine.COM_LOG_NOT_PRESSED)) {
                        //Key Map：
                        //・Browse/Enterキー(Data1 bit0)：Pressed(1)
                        //・その他全データ：All 0
                        //マトリクスコール(Browse/EnterキーPush)
                        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
                    } else if (((keyMap & MASK_BROWS_ENTER) == ComDefine.COM_LOG_NOT_PRESSED)
                            && ((mPrevKeyMap[ComDefine.COM_LOG_KEY_MAP_DATA_1] & MASK_BROWS_ENTER)
                            == ComDefine.COM_LOG_PRESSED)) {
                        //Key Map：
                        //・Browse/Enterキー(Data1 bit0)：Not Pressed(0)
                        //マトリクスコール(Browse/EnterキーRelease)
                        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
                    } else {
                        //上記以外
                        //マトリクスコール(上記以外のキー操作)
                        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                .MTX_EVENT_OTHER_OPERATION, param1, param2);
                    }
                    //HWキーマップ状態の保持
                    for (i = 0; i < arrayData.size(); i++) {
                        mPrevKeyMap[i] = arrayData.get(i);
                    }
                }
                break;

            case ComDefine.COM_LOG_REQUEST_LOGGING_ANS:    //Logging要求通知(D387h)
                byte loggingType;
                
                loggingType = arrayData.get(0);
                mComResidentDataInfo.setLoggingType(loggingType);
                ComUtil.outputDebug(String.format(Locale.US, ">>> logging Type:%d", loggingType));
                
                if(loggingType == 0x00){
                    //マトリクスコール(LogBackup要求)
                    ComUtil.outputDebug("@@Request LogBackup from V-CPU");
                    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                  .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);            
                } else if(loggingType == 0x01){
                    //マトリクスコール(ScreenShot要求)
                    ComUtil.outputDebug("@@Request ScreenShot from V-CPU");
                    mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                                  .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);    
                } else {
                    ComUtil.outputDebug(String.format(Locale.US,
                                "parameter error:%d", loggingType));
                }
                break;
            default:
                break;
        }
    }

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
        	IBinder iBinder;
            
        	// Check CPUComManager
            iBinder = intent.getExtras().getBinder(Const.CPU_COM_SERVICE);
            if(iBinder != null){
                ComUtil.outputDebug("@@CPUComManager is disconnected. Recoonection.");
                mLoggerService.cpuComSrvProc_reconnection(iBinder);
            }
            
        	// Check ExternalInputKeyServuce
            iBinder = intent.getExtras().getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
            if(iBinder != null){
                ComUtil.outputDebug("@@ExternalInputKeyService is disconnected. Recoonection.");
                mLoggerService.extInputKeySrvProc_reconnection(iBinder);
            }

        	// Check PopupService
            iBinder = intent.getExtras().getBinder(Const.POPUP_SERVICE);
            if(iBinder != null){
                ComUtil.outputDebug("@@PopupService is disconnected. Recoonection.");
                mLoggerService.popupSrvProc_reconnection(iBinder);
            }
        	
        	// Check LogdogService
            iBinder = intent.getExtras().getBinder(Const.LOGDOG_DIAG_SERVICE);
            if(iBinder != null){
                ComUtil.outputDebug("@@LogdogService is disconnected. Recoonection.");
                mLoggerService.logdogSrvProc_reconnection(iBinder);
            }

        }
    };

    // -------------------------------------------------------------------------
    /*!
        コマンド送信(配列).
        @param          -
        @return         なし
        @note           CPU間通信でV-CPUにデータを送る
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    @SuppressWarnings({"ConstantConditions", "UnusedReturnValue", "UnusedAssignment"})
    //将来拡張用
    public static synchronized boolean sendCmd(int cmdId, List<Byte> data) {
        boolean    ret         =    false;

        //ログ出力
        ComUtil.outputDebug("cmdId:" + String.format("%04x ", cmdId));
        ComUtil.outputDebugHexDump(data);

        //sizeチェック
        if (data.size() < 0 || data.size() > 248) {   // 最大送信サイズ248byte
            ComUtil.outputDebug("ERROR mSize NG ");
            return ret;
        }

        //送信データ変換
        //CpuCommand型へ変換
        CpuCommand command = new CpuCommand(); //CpuCommand
        command.cmd    =    (cmdId >> 8);
        command.subCmd        =    cmdId & 0xFF;
        command.data = new byte[data.size()];

        int i = 0; //ループカウンタ
        for (i = 0; i < data.size(); i++) {
            command.data[i] = data.get(i);
        }

        //コマンド送信
        CpuComManager.getInstance().sendCmd(command);
        ret = true;

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
    テストコード Matrix実行
    This function is used for debugging on PC of LoggerService.
    Do not use this source code in other purposes.
    @param          -
    @return         -
    @see            -
    @history        Date            Name            Note
                    2018/xx/xx      K.Geya
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_MtxRun_LoggerService() {
        int         param1  = 0;
        List<Byte>  param2  = new ArrayList<>();

        /* 基本機能 */
        //起動
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STARTUP, param1, param2);

        //開始
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_START, param1, param2);

        //停止
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_STOP, param1, param2);

        //再開
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_RESTART, param1, param2);

        //終了
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_PROCESS_END, param1, param2);

        /* HOLD Mode遷移 */
        //Screen offキーPush
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_PUSH, param1, param2);

        //Screen offキーRelease
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREEN_OFF_RELEASE, param1, param2);

        //Browse/EnterキーPush
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_PUSH, param1, param2);

        //Browse/EnterキーRelease
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_BROWSE_ENTER_RELEASE, param1, param2);

        //上記以外のキー操作
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_OTHER_OPERATION, param1, param2);

        //HOLD Mode遷移待機タイムアウト
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);

        //HOLD Modeタイムアウト
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);

        /* Logging要求(LogBackup,ScreenShot)開始(from V-CPU) */
        //LogBackup
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_LOG_BACKUP, param1, param2);

        //ScreenShot
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGGING_REQ_SCREEN_SHOT, param1, param2);

        /* Logging(LogBackup,Screenshot)開始 */
        //Screen offキーPush
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_SCREEN_OFF_PUSH, param1, param2);

        //Browse/EnterキーPush
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_BROWSE_ENTER_PUSH, param1, param2);

        //上記以外のキー操作
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_EXT_OTHER_OPERATION, param1, param2);

        /* Logging(LogBackup) */
        //Logging(LogBackup)開始成功
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_SUCCESS, param1, param2);

        //Logging(LogBackup)開始失敗(継続可)
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE, param1, param2);

        //Logging(LogBackup)開始失敗(継続不可)
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE, param1, param2);

        //Logging(LogBackup)実施(成功/失敗)
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_LOGBACKUP, param1, param2);

        /* Logging(Screenshot) */
        //Logging(Screenshot)実施成功
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_SUCCESS, param1, param2);

        //Logging(Screenshot)実施失敗(継続可)
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE, param1, param2);

        //Logging(Screenshot)実施失敗(継続不可)
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE, param1, param2);

        /* Logging(UsbInsertion) */
        //Logging(UsbInsertion)開始成功
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_SUCCESS, param1, param2);

        //Logging(UsbInsertion)開始失敗
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION_START_FAILURE, param1, param2);

        //Logging(UsbInsertion)実施(成功/失敗)
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_IDLE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
        mLoggerService.setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        mLoggerService.matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                .MTX_EVENT_USBINSERTION, param1, param2);
    }
}
