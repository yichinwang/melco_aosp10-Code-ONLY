/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice;

import android.os.IBinder;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.TmpReceiveData;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogDiagManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

@SuppressWarnings({"FieldCanBeLocal", "unused", "ConstantConditions"})
public class LoggerServiceMtx extends StateTransitionMatrix {
    // *****************************************************************************
    // 定数定義
    //開始準備情報
    public enum ReadyInfo {
        INCOMPLETE,     //準備未完了
        READY,          //準備完了
    }

    //subscribe状態
    private enum SubscribeStatus {
        NOT_IMPLEMENTED,    //未実施
        IN_PROGRESS,        //実施中
    }

    //Popup情報
    private enum PopupInfo {
        NONE,               //NONE
        SUCCESSFUL,         //成功
        FAILURE,            //失敗
    }

    //ClassName
    @SuppressWarnings("CanBeFinal")
    String mClassName = LoggerService.class.getCanonicalName();

    // *****************************************************************************
    // メンバ変数
    /* プロセス起動情報 */
    public ReadyInfo mExtendedServiceManagerReady = ReadyInfo.INCOMPLETE;      //ExtendedServiceManager準備状態
    public ReadyInfo mVehiclePowerServiceManagerReady = ReadyInfo.INCOMPLETE;  //VehiclePowerServiceManager準備状態
    public ReadyInfo mVehicleConfigReadManagerReady = ReadyInfo.INCOMPLETE;    //VehicleConfigReadManager準備状態
    public ReadyInfo mCpuComServiceReady = ReadyInfo.INCOMPLETE;               //CpuComService準備状態
    public ReadyInfo mLogdogServiceReady = ReadyInfo.INCOMPLETE;               //LogdogService準備状態
    public ReadyInfo mExtInputKeyServiceReady = ReadyInfo.INCOMPLETE;          //ExternalInputKeyService準備状態
    public ReadyInfo mPopupServiceReady = ReadyInfo.INCOMPLETE;                //PopupService準備状態
    
    /* Restart/Resume判別フラグ */
    public byte mRestartResumeFlag = 0;         // onAppRestart/onAppResume判別フラグ (0:初期値, 1:onAppRestart, 2: onAppResume)

    /* HOLD Mode情報 */
    private SubscribeStatus mExtInputKeyServiceSubscribe = SubscribeStatus.NOT_IMPLEMENTED; //subscribe状態

    /* Logging情報 */
    //実行出力先メディア
    private int mOutputMedia = LogdogConstants.OUTPUT_KIND_USB_MEMORY;
    //Popup情報
    private PopupInfo mScreenCapture = PopupInfo.NONE; //ScreenCapture Popup情報
    private PopupInfo mEmmc = PopupInfo.NONE; //eMMC Popup情報
    private PopupInfo mUsb = PopupInfo.NONE; //USB memory Popup情報
    private PopupInfo mSd = PopupInfo.NONE; //SD Card Popup情報
    private PopupInfo mExLogger = PopupInfo.NONE; //external logger Popup情報
    private String  mFileName = "";  // R1Lでは「mDirectoryName」である。
    //USB挿入Log種別
    private int mExtLogInfo = LogdogConstants.EXT_KIND_SNAPSHOT;

    /* Popup表示有無情報 */
    //Popup表示有無
    private boolean mShowPopup = false;

    private int mReceiptNumber = ComDefine.COM_LOG_INV_RECEIPT_NUM; //Popup受付番号

    private CpuComManager mCpuComManager;   //CpuComManagerインスタンス
    private IBinder mCpuBinder;             //CpuComService Binder

    //HOLD Mode遷移待機タイマー
    private Timer mStandbyTimer = null;
    //HOLD Modeタイマー
    private Timer mHoldModeTimer = null;

    //共通クラス
    private final TmpReceiveData mTmpReceiveData = TmpReceiveData.getInstance();    //TmpReceiveDataクラス

    //実行出力先メディアリスト
    private final List<Integer> mOutputMediaList = new ArrayList<>();
    
    // ComResidentDataInfoクラス Instance取得
    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance(); //System停止時未初期化データ管理
    
    // ISMへの送信必要フラグ
    public boolean mSendLoggingStatusISM = false;


    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final LoggerServiceMtx M_THISINSTANCE = new LoggerServiceMtx();

    // *****************************************************************************
    //
    //
    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    public static LoggerServiceMtx getInstance() {
        return M_THISINSTANCE;
    }

    //ILL
    class MtxIll extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //NOP
    class MtxNop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    /* 基本機能 */
    //起動
    class MtxProcessStartUp extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・プロセス起動処理
            processStartUp();
        }
    }

    //開始
    class MtxProcessStart extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・プロセス開始処理
            processStart();
        }
    }

    //停止(Idle)
    class MtxAppStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・[VehiclePowerManager手続き]
            //    ・アプリ停止通知
            //      VehiclePowerServiceManager.getInstance().stopCompleteApp()
            try {
                VehiclePowerServiceManager.getInstance().stopCompleteApp(mClassName);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    //停止(Working, Logging)
    class MtxProcessStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・プロセス停止処理
            //・状態：Stop
            processStop();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        }
    }

    //停止(HOLD Mode遷移待機中)
    class MtxProcessStopHoldModeStandby extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_終了処理
            //・プロセス停止処理
            //・状態：Stop
            holdModeStandbyEnd();
            processStop();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        }
    }

    //停止(HOLD Mode)
    class MtxProcessStopHoldMode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode_終了処理
            //・プロセス停止処理
            //・状態：Stop
            holdModeEnd();
            processStop();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_STOP);
        }
    }

    //再開
    class MtxProcessReStart extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・プロセス再開処理
            //・状態：Working
            processReStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //終了
    class MtxProcessEnd extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・プロセス終了処理
            processEnd();
        }
    }

    /* HOLD Mode遷移 */
    //Screen offキーPush(Working)
    class MtxScreenOffPush extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_開始処理
            //・状態：HOLD Mode遷移待機中
            holdModeStandbyStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE_STANDBY);
        }
    }

    //Screen offキーPush(HOLD Mode遷移待機中)
    class MtxScreenOffPushHoldModeStandby extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_終了処理
            //・状態：Working
            holdModeStandbyEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Screen offキーRelease(HOLD Mode遷移待機中)
    class MtxScreenOffReleaseHoldModeStandby extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_終了処理
            //・状態：Working
            holdModeStandbyEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Screen offキーRelease(HOLD Mode)
    class MtxScreenOffReleaseHoldMode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・[HOLD Modeタイマー(3秒)未実施]
            //    ・HOLD Modeタイマー(3秒)開始
            //・[その他]
            //    NOP
            //noinspection StatementWithEmptyBody
            if (null == mHoldModeTimer) {
                TimerOutTask timeOutTaskStandby
                        = new TimerOutTask(ComDefine.COM_LOG_TIMER_SEQNO_2); //HOLD Modeタイムアウトタスク
                mHoldModeTimer = new Timer();    //タイマー生成

                mHoldModeTimer.schedule(timeOutTaskStandby, ComDefine.COM_LOG_TIME_3S);
            } else {
                //NOP
            }
        }
    }

    //Browse/EnterキーPush
    class MtxBrowseEnterPush extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_終了処理
            //・状態：Working
            holdModeStandbyEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Browse/EnterキーRelease
    class MtxBrowseEnterRelease extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_終了処理
            //・状態：Working
            holdModeStandbyEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //上記以外のキー操作(HOLD Mode遷移待機中)
    class MtxOtherOperationHoldModeStandby extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode遷移待機_終了処理
            //・状態：Working
            holdModeStandbyEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //上記以外のキー操作(HOLD Mode)
    class MtxOtherOperationHoldMode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode_終了処理
            //・状態：Working
            holdModeEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //HOLD Mode遷移待機タイムアウト
    class MtxHoldModeStandbyTimeout extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            // ・HOLD Mode遷移待機_終了処理
            // ・HOLD Mode_開始処理
            // ・状態：HOLD Mode
            holdModeStandbyEnd();
            holdModeStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_HOLDMODE);
        }
    }

    //HOLD Modeタイムアウト
    class MtxHoldModeTimeout extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode_終了処理
            //・状態：Working
            holdModeEnd();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    /* Logging要求(LogBackup,ScreenShot)開始(from V-CPU) */
    //LogBackup要求
    class MtxLoggingReqLogBackup extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Logging(LogBackup)_開始処理
            //・状態：Logging(LogBackup)
        	ComUtil.outputDebug("@@Start LogBackup from V-CPU(mtx)");
            logBackupStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        }
    }

    //ScreenShot要求
    class MtxLoggingReqScreenShot extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Logging(Screenshot)_開始処理
            //・状態：Logging(Screenshot
        	ComUtil.outputDebug("@@Start ScreenShot from V-CPU(mtx)");
            screenshotStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        }
    }

    //SAM Status通知
    class MtxLoggingNotifySAMStatus extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComUtil.outputDebug("@@Notify SAM Status");
            //・SAM Status通知 / V-CPUへLogging可否通知を送信
            sendLoggingAvailabilitySatus();
        }
    }

    /* Logging(LogBackup,Screenshot)開始 */
    //Screen offキーPush
    class MtxExtScreenOffPush extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode_終了処理
            //・Logging(LogBackup)_開始処理
            //・状態：Logging(LogBackup)
            holdModeEnd();
            logBackupStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_LOGBACKUP);
        }
    }

    //Browse/EnterキーPush
    class MtxExtBrowseEnterPush extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HOLD Mode_終了処理
            //・Logging(Screenshot)_開始処理
            //・状態：Logging(Screenshot)
            holdModeEnd();
            screenshotStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_SCREENSHOT);
        }
    }

    //上記以外のキー操作
    class MtxExtOtherOperation extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //NOP
        }
    }

    /* Logging(LogBackup) */
    //Logging(LogBackup)開始成功
    class MtxLogBackupStartSuccess extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            // PopupはLogdogで出力するため、ここでは何もしない。
        }
    }

    //Logging(LogBackup)開始失敗(継続可)
    class MtxLogBackupStartFailureContinue extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・[次出力先メディアあり]
            //    ・Logging情報-実行出力先メディア：次の出力先メディア設定
            //    ・requestBackup(Logging情報-実行出力先メディア)→LogdogService
            //・[次出力先メディアなし]
            //    ・Logging(LogBackup)_終了処理(開始失敗)
            //    ・状態：Working
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputMedia:%d", mOutputMedia));

            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            mOutputMedia = getNextOutputMedia(mOutputMedia);
            if (mOutputMedia != ComDefine.COM_LOG_OUTPUT_MEDIA_INVALID) {
                try {
                    LogdogDiagManager.getInstance().requestSnapshotLog(mOutputMedia, ComDefine.COM_LOG_LOGDOG_PRIORITY_LOW, false, "" );
                } catch (IllegalArgumentException | RemoteException e) {
                    if (e instanceof IllegalArgumentException) {
                        e.printStackTrace();
                    }
                    if (e instanceof RemoteException) {
                        e.printStackTrace();
                    }
                }
            } else {
                logBackupEndStartFailure();
                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
            }
        }
    }

    //Logging(LogBackup)開始失敗(継続不可)
    class MtxLogBackupStartFailureNoContinue extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・Logging(LogBackup)_終了処理(開始失敗)
            //・状態：Working
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            logBackupEndStartFailure();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Logging(LogBackup)実施(成功/失敗)
    class MtxLogBackup extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_EXTERNALLOGGER]
            //    ・[outputKind=OUTPUT_KIND_EXTERNALLOGGER]
            //        ・Popup情報-Write to external logger：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(LogBackup)_終了処理(実施終了)
            //        ・状態：Working
            //
            //    ・[outputKind=OUTPUT_KIND_UFS]
            //        ・Popup情報-eMMC：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(LogBackup)_終了処理(実施終了)
            //      ・状態：Working
            //
            //    ・[outputKind=その他]
            //        NOP
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_USB_MEMORY]
            //
            //    ・[outputKind=OUTPUT_KIND_UFS]
            //        ・Popup情報-eMMC：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //
            //    ・[outputKind=OUTPUT_KIND_USB_MEMORY]
            //        ・Popup情報-Write to USB memory：isSuccess
            //        ・Logging(LogBackup)_終了処理(実施終了)
            //        ・状態：Working
            //
            //    ・[outputKind=その他]
            //        NOP
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_SD_CARD]
            //
            //    ・[outputKind=OUTPUT_KIND_UFS]
            //        ・Popup情報-eMMC：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //
            //    ・[outputKind=OUTPUT_KIND_SD_CARD]
            //        ・Popup情報-Write to SD memory：isSuccess
            //        ・Logging(LogBackup)_終了処理(実施終了)
            //        ・状態：Working
            //
            //    ・[outputKind=その他]
            //        NOP
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_UFS]
            //    ・[outputKind=OUTPUT_KIND_UFS]
            //        ・Popup情報-eMMC：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(LogBackup)_終了処理(実施終了)
            //        ・状態：Working
            //
            //    ・[outputKind=その他]
            //        NOP
            //・[Logging情報-実行出力先メディア=その他]
            //    NOP
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputMedia:%d", mOutputMedia));
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputKind:%d", mTmpReceiveData.getOnNotifyLogEndResult().mOutputKind));

            switch (mOutputMedia) {
                case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                    switch (mTmpReceiveData.getOnNotifyLogEndResult().mOutputKind) {
                        case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mExLogger = PopupInfo.SUCCESSFUL;
                            } else {
                                mExLogger = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyLogEndResult().mFileName;
                            logBackupEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        case LogdogConstants.OUTPUT_KIND_UFS:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mEmmc = PopupInfo.SUCCESSFUL;
                            } else {
                                mEmmc = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyLogEndResult().mFileName;
                            logBackupEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        default:
                            //NOP
                            break;
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                    switch (mTmpReceiveData.getOnNotifyLogEndResult().mOutputKind) {
                        case LogdogConstants.OUTPUT_KIND_UFS:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mEmmc = PopupInfo.SUCCESSFUL;
                            } else {
                                mEmmc = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyLogEndResult().mFileName;
                            break;
                        case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mUsb = PopupInfo.SUCCESSFUL;
                            } else {
                                mUsb = PopupInfo.FAILURE;
                            }
                            logBackupEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        default:
                            //NOP
                            break;
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_SD_CARD:
                    switch (mTmpReceiveData.getOnNotifyLogEndResult().mOutputKind) {
                        case LogdogConstants.OUTPUT_KIND_UFS:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mEmmc = PopupInfo.SUCCESSFUL;
                            } else {
                                mEmmc = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyLogEndResult().mFileName;
                            break;
                        case LogdogConstants.OUTPUT_KIND_SD_CARD:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mSd = PopupInfo.SUCCESSFUL;
                            } else {
                                mSd = PopupInfo.FAILURE;
                            }
                            logBackupEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        default:
                            //NOP
                            break;
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_UFS:
                    switch (mTmpReceiveData.getOnNotifyLogEndResult().mOutputKind) {
                        case LogdogConstants.OUTPUT_KIND_UFS:
                            if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                                mEmmc = PopupInfo.SUCCESSFUL;
                            } else {
                                mEmmc = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyLogEndResult().mFileName;
                            logBackupEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        default:
                            //NOP
                            break;
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_STANDARD:  // Standardの場合、Logdogで勝手に判断するため、更にメディア判定不要
                    if (mTmpReceiveData.getOnNotifyLogEndResult().mLogResult) {
                        mEmmc = PopupInfo.SUCCESSFUL;
                    } else {
                        mEmmc = PopupInfo.FAILURE;
                    }
                    mFileName = mTmpReceiveData.getOnNotifyLogEndResult().mFileName;
                    logBackupEnd();
                    setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                    break;
                default:
                    //NOP
                    break;
            }
        }
    }

    /* Logging(Screenshot) */
    //Logging(Screenshot)実施成功
    class MtxScreenshotStartSuccess extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_EXTERNALLOGGER]
            //    ・[outputKind=OUTPUT_KIND_EXTERNALLOGGER]
            //    ・[outputKind=OUTPUT_KIND_UFS]
            //        ・Popup情報-実行出力先メディアの情報：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(Screenshot)_終了処理(実施終了)
            //        ・状態：Working
            //    ・[その他]
            //        NOP
            //
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_USB_MEMORY]
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_SD_CARD]
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_UFS]
            //    ・[outputKind = Logging情報-実行出力先メディア]
            //        ・Popup情報-実行出力先メディアの情報：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(Screenshot)_終了処理(実施終了)
            //        ・状態：Working
            //    ・[その他]
            //        NOP
            //
            //・[Logging情報-実行出力先メディア=その他]
            //    NOP
            //
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputMedia:%d", mOutputMedia));
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputKind:%d", mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mOutputKind));

            mShowPopup = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mIsShowPopup;
            switch (mOutputMedia) {
                case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                    switch (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mOutputKind) {
                        case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                            if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                mExLogger = PopupInfo.SUCCESSFUL;
                            } else {
                                mExLogger = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                            screenshotEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        case LogdogConstants.OUTPUT_KIND_UFS:
                            if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                mEmmc = PopupInfo.SUCCESSFUL;
                            } else {
                                mEmmc = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                            screenshotEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        default:
                            //NOP
                            break;
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                case LogdogConstants.OUTPUT_KIND_SD_CARD:
                case LogdogConstants.OUTPUT_KIND_UFS:
                    //noinspection StatementWithEmptyBody
                    if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mOutputKind == mOutputMedia) {
                        switch (mOutputMedia) {
                            case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mUsb = PopupInfo.SUCCESSFUL;
                                } else {
                                    mUsb = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            case LogdogConstants.OUTPUT_KIND_SD_CARD:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mSd = PopupInfo.SUCCESSFUL;
                                } else {
                                    mSd = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            case LogdogConstants.OUTPUT_KIND_UFS:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mEmmc = PopupInfo.SUCCESSFUL;
                                } else {
                                    mEmmc = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            /*
                            case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mExLogger = PopupInfo.SUCCESSFUL;
                                } else {
                                    mExLogger = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            */
                            default:
                                //NOP
                                break;
                        }
                    } else {
                        //NOP
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_STANDARD:  // Standardの場合、Logdogで勝手に判断するため、更にメディア判定不要
                   if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                       mEmmc = PopupInfo.SUCCESSFUL;
                   } else {
                       mEmmc = PopupInfo.FAILURE;
                   }
                   mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                   screenshotEnd();
                   setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                   break;
                default:
                    //NOP
                    break;

            }
        }
    }

    //Logging(Screenshot)実施失敗(継続可)
    class MtxScreenshotStartFailureContinue extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・[次出力先メディアあり]
            //    ・Logging情報-実行出力先メディア：次の出力先メディア設定
            //    ・requestScreenshot(Logging情報-実行出力先メディア)→LogdogService
            //・[次出力先メディアなし]
            //    ・Popup情報-実行出力先メディアの情報：isSuccess
            //    ・Popup情報-directoryName：directoryName
            //    ・Logging(Screenshot)_終了処理(実施終了)
            //    ・状態：Working
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputMedia:%d", mOutputMedia));

            mShowPopup = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mIsShowPopup;
            mOutputMedia = getNextOutputMedia(mOutputMedia);
            if (mOutputMedia != ComDefine.COM_LOG_OUTPUT_MEDIA_INVALID) {
                try {
                    LogdogDiagManager.getInstance().requestScreenCapture(mOutputMedia);
                } catch (IllegalArgumentException | RemoteException e) {
                    if (e instanceof IllegalArgumentException) {
                        e.printStackTrace();
                    }
                    if (e instanceof RemoteException) {
                        e.printStackTrace();
                    }
                }
            } else {
                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                    mEmmc = PopupInfo.SUCCESSFUL;
                } else {
                    mEmmc = PopupInfo.FAILURE;
                }
                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                screenshotEnd();
                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
            }
        }
    }

    //Logging(Screenshot)実施失敗(継続不可)
    class MtxScreenshotStartFailureNoContinue extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_EXTERNALLOGGER]
            //    ・[outputKind=OUTPUT_KIND_EXTERNALLOGGER]
            //    ・[outputKind=OUTPUT_KIND_UFS]
            //        ・Popup情報-実行出力先メディアの情報：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(Screenshot)_終了処理(実施終了)
            //        ・状態：Working
            //    ・[その他]
            //        NOP
            //
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_USB_MEMORY]
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_SD_CARD]
            //・[Logging情報-実行出力先メディア=OUTPUT_KIND_UFS]
            //    ・[outputKind = Logging情報-実行出力先メディア]
            //        ・Popup情報-実行出力先メディアの情報：isSuccess
            //        ・Popup情報-directoryName：directoryName
            //        ・Logging(Screenshot)_終了処理(実施終了)
            //        ・状態：Working
            //    ・[その他]
            //        NOP
            //
            //・[Logging情報-実行出力先メディア=その他]
            //    NOP
            //
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputMedia:%d", mOutputMedia));
            ComUtil.outputDebug(String.format(Locale.US,
                    "OutputKind:%d", mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mOutputKind));

            mShowPopup = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mIsShowPopup;
            switch (mOutputMedia) {
                case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                    switch (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mOutputKind) {
                        case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                            if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                mExLogger = PopupInfo.SUCCESSFUL;
                            } else {
                                mExLogger = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                            screenshotEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        case LogdogConstants.OUTPUT_KIND_UFS:
                            if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                mEmmc = PopupInfo.SUCCESSFUL;
                            } else {
                                mEmmc = PopupInfo.FAILURE;
                            }
                            mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                            screenshotEnd();
                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                            break;
                        default:
                            //NOP
                            break;
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                case LogdogConstants.OUTPUT_KIND_SD_CARD:
                case LogdogConstants.OUTPUT_KIND_UFS:
                    //noinspection StatementWithEmptyBody
                    if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mOutputKind == mOutputMedia) {
                        switch (mOutputMedia) {
                            case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mUsb = PopupInfo.SUCCESSFUL;
                                } else {
                                    mUsb = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            case LogdogConstants.OUTPUT_KIND_SD_CARD:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mSd = PopupInfo.SUCCESSFUL;
                                } else {
                                    mSd = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            case LogdogConstants.OUTPUT_KIND_UFS:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mEmmc = PopupInfo.SUCCESSFUL;
                                } else {
                                    mEmmc = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            /*
                            case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                                if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                                    mExLogger = PopupInfo.SUCCESSFUL;
                                } else {
                                    mExLogger = PopupInfo.FAILURE;
                                }
                                mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                                screenshotEnd();
                                setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                                break;
                            */
                            default:
                                //NOP
                                break;
                        }
                    } else {
                        //NOP
                    }
                    break;
                case LogdogConstants.OUTPUT_KIND_STANDARD:  // Standardの場合、Logdogで勝手に判断するため、更にメディア判定不要
                   if (mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mResult) {
                       mEmmc = PopupInfo.SUCCESSFUL;
                   } else {
                       mEmmc = PopupInfo.FAILURE;
                   }
                   mFileName = mTmpReceiveData.getOnNotifyScreenCaptureEndResult().mFileName;
                   screenshotEnd();
                   setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
                    break;
                default:
                    //NOP
                    break;
            }
        }
    }

    /* Logging(UsbInsertion) */
    //Logging(UsbInsertion)開始成功(Working)
    class MtxUsbInsertionStartSuccess extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・Logging(UsbInsertion)_開始処理
            //・状態：Logging(UsbInsertion)
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            usbInsertionStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        }
    }

    //Logging(UsbInsertion)開始成功(HOLD Mode遷移待機中)
    class MtxUsbInsertionStartSuccessHoldModeStandby extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・HOLD Mode遷移待機_終了処理
            //・Logging(UsbInsertion)_開始処理
            //・状態：Logging(UsbInsertion)
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            holdModeStandbyEnd();
            usbInsertionStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        }
    }

    //Logging(UsbInsertion)開始成功(HOLD Mode)
    class MtxUsbInsertionStartSuccessHoldMode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・HOLD Mode_終了処理
            //・Logging(UsbInsertion)_開始処理
            //・状態：Logging(UsbInsertion)
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            holdModeEnd();
            usbInsertionStart();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_USBINSERTION);
        }
    }

    //Logging(UsbInsertion)開始失敗(Working)
    class MtxUsbInsertionStartFailure extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・Logging(UsbInsertion)_終了処理(開始失敗)
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            usbInsertionEndStartFailure();
        }
    }

    //Logging(UsbInsertion)開始失敗(HOLD Mode遷移待機中)
    class MtxUsbInsertionStartFailureHoldModeStandby extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・HOLD Mode遷移待機_終了処理
            //・Logging(UsbInsertion)_終了処理(開始失敗)
            //・状態：Working
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            holdModeStandbyEnd();
            usbInsertionEndStartFailure();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Logging(UsbInsertion)開始失敗(HOLD Mode)
    class MtxUsbInsertionStartFailureHoldMode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・HOLD Mode_終了処理
            //・Logging(UsbInsertion)_終了処理(開始失敗)
            //・状態：Working
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            holdModeEnd();
            usbInsertionEndStartFailure();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Logging(UsbInsertion)開始失敗(Logging(UsbInsertion))
    class MtxUsbInsertionStartFailureUsbInsertion extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Popup表示有無-showPopup：showPopup
            //・Logging(UsbInsertion)_終了処理(開始失敗)
            //・状態：Working
            mShowPopup = mTmpReceiveData.getOnNotifyLogStartResult().mIsShowPopup;
            usbInsertionEndStartFailure();
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    }

    //Logging(UsbInsertion)実施(成功/失敗)
    class MtxUsbInsertion extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        // R1L-Rでは使用しないが一応おいておく。
//            //・[Logging情報-USB挿入Log種別=EXT_KIND_SNAPSHOT]
//            //
//            //    ・[outputKind=OUTPUT_KIND_UFS]
//            //        ・Popup情報-eMMC：isSuccess
//            //        ・Popup情報-directoryName：directoryName
//            //        ・Logging(UsbInsertion)_終了処理(実施終了)
//            //        ・状態：Working
//            //
//            //    ・[outputKind=OUTPUT_KIND_EXTERNALLOGGER]
//            //        ・Popup情報-Write to external logger：isSuccess
//            //        ・Popup情報-directoryName：directoryName
//            //        ・Logging(UsbInsertion)_終了処理(実施終了)
//            //        ・状態：Working
//            //
//            //    ・[outputKind=OUTPUT_KIND_USB_MEMORY]
//            //        ・Popup情報-Write to USB memory ：isSuccess
//            //        ・Popup情報-directoryName：directoryName
//            //        ・Logging(UsbInsertion)_終了処理(実施終了)
//            //        ・状態：Working
//            //
//            //    ・[outputKind=OUTPUT_KIND_SD_CARD]
//            //        ・Popup情報-Write to SD Card ：isSuccess
//            //        ・Popup情報-directoryName：directoryName
//            //        ・Logging(UsbInsertion)_終了処理(実施終了)
//            //        ・状態：Working
//            //
//            //    ・[outputKind=その他]
//            //        NOP
//            //・[Logging情報-USB挿入Log種別=EXT_KIND_LOGGET]
//            //
//            //    ・[outputKind=OUTPUT_KIND_USB_MEMORY]
//            //        ・Popup情報-Write to USB memory：isSuccess
//            //        ・Logging(UsbInsertion)_終了処理(実施終了)
//            //        ・状態：Working
//            //
//            //    ・[outputKind=その他]
//            //        NOP
//            //・[Logging情報-USB挿入Log種別=EXT_KIND_SNAPSHOTANDLOGGET]
//            //    ・[outputKind=OUTPUT_KIND_UFS]
//            //        ・Popup情報-eMMC：isSuccess
//            //        ・Popup情報-directoryName：directoryName
//            //
//            //    ・[outputKind=OUTPUT_KIND_EXTERNALLOGGER]
//            //        ・Popup情報-Write to external logger：isSuccess
//            //        ・Popup情報-directoryName：directoryName
//            //
//            //    ・[outputKind=OUTPUT_KIND_USB_MEMORY]
//            //        ・Popup情報-Write to USB memory：isSuccess
//            //        ・Logging(UsbInsertion)_終了処理(実施終了)
//            //        ・状態：Working
//            //
//            //    ・[outputKind=その他]
//            //        NOP
//            //・[Logging情報-USB挿入Log種別=その他]
//            //    NOP
//            ComUtil.outputDebug(String.format(Locale.US,
//                    "ExtLogInfo:%d", mExtLogInfo));
//            ComUtil.outputDebug(String.format(Locale.US,
//                    "OutputKind:%d", mTmpReceiveData.getOnNotifyBackupResult().mOutputKind));
//
//            switch (mExtLogInfo) {
//                case LogdogConstants.EXT_KIND_SNAPSHOT:
//                    switch (mTmpReceiveData.getOnNotifyBackupResult().mOutputKind) {
//                        case LogdogConstants.OUTPUT_KIND_UFS:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mEmmc = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mEmmc = PopupInfo.FAILURE;
//                            }
//                            mDirectoryName = mTmpReceiveData.getOnNotifyBackupResult().mDirectoryName;
//                            usbInsertionEnd();
//                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
//                            break;
//                        case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mExLogger = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mExLogger = PopupInfo.FAILURE;
//                            }
//                            mDirectoryName = mTmpReceiveData.getOnNotifyBackupResult().mDirectoryName;
//                            usbInsertionEnd();
//                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
//                            break;
//                        case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mUsb = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mUsb = PopupInfo.FAILURE;
//                            }
//                            mDirectoryName = mTmpReceiveData.getOnNotifyBackupResult().mDirectoryName;
//                            usbInsertionEnd();
//                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
//                            break;
//                        case LogdogConstants.OUTPUT_KIND_SD_CARD:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mSd = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mSd = PopupInfo.FAILURE;
//                            }
//                            mDirectoryName = mTmpReceiveData.getOnNotifyBackupResult().mDirectoryName;
//                            usbInsertionEnd();
//                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
//                            break;
//                        default:
//                            //NOP
//                            break;
//                    }
//                    break;
//                case LogdogConstants.EXT_KIND_LOGGET:
//                    switch (mTmpReceiveData.getOnNotifyBackupResult().mOutputKind) {
//                        case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mUsb = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mUsb = PopupInfo.FAILURE;
//                            }
//                            usbInsertionEnd();
//                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
//                            break;
//                        default:
//                            //NOP
//                            break;
//                    }
//                    break;
//                case LogdogConstants.EXT_KIND_SNAPSHOTANDLOGGET:
//                    switch (mTmpReceiveData.getOnNotifyBackupResult().mOutputKind) {
//                        case LogdogConstants.OUTPUT_KIND_UFS:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mEmmc = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mEmmc = PopupInfo.FAILURE;
//                            }
//                            mDirectoryName = mTmpReceiveData.getOnNotifyBackupResult().mDirectoryName;
//                            break;
//                        case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mExLogger = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mExLogger = PopupInfo.FAILURE;
//                            }
//                            mDirectoryName = mTmpReceiveData.getOnNotifyBackupResult().mDirectoryName;
//                            break;
//                        case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
//                            if (mTmpReceiveData.getOnNotifyBackupResult().mIsSuccess) {
//                                mUsb = PopupInfo.SUCCESSFUL;
//                            } else {
//                                mUsb = PopupInfo.FAILURE;
//                            }
//                            usbInsertionEnd();
//                            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
//                            break;
//                        default:
//                            //NOP
//                            break;
//                    }
//                    break;
//                default:
//                    //NOP
//                    break;
//            }
        }
    }

    private final MtxProcessStartUp mMtxProcessStartUp;
    private final MtxProcessStart mMtxProcessStart;
    private final MtxAppStop mMtxAppStop;
    private final MtxProcessStop mMtxProcessStop;
    private final MtxProcessStopHoldModeStandby mMtxProcessStopHoldModeStandby;
    private final MtxProcessStopHoldMode mMtxProcessStopHoldMode;
    private final MtxProcessReStart mMtxProcessReStart;
    private final MtxProcessEnd mMtxProcessEnd;
    private final MtxScreenOffPush mMtxScreenOffPush;
    private final MtxScreenOffPushHoldModeStandby mMtxScreenOffPushHoldModeStandby;
    private final MtxScreenOffReleaseHoldModeStandby mMtxScreenOffReleaseHoldModeStandby;
    private final MtxScreenOffReleaseHoldMode mMtxScreenOffReleaseHoldMode;
    private final MtxBrowseEnterPush mMtxBrowseEnterPush;
    private final MtxBrowseEnterRelease mMtxBrowseEnterRelease;
    private final MtxOtherOperationHoldModeStandby mMtxOtherOperationHoldModeStandby;
    private final MtxOtherOperationHoldMode mMtxOtherOperationHoldMode;
    private final MtxHoldModeStandbyTimeout mMtxHoldModeStandbyTimeout;
    private final MtxHoldModeTimeout mMtxHoldModeTimeout;
	private final MtxLoggingReqLogBackup mMtxLoggingReqLogBackup;
    private final MtxLoggingReqScreenShot mMtxLoggingReqScreenShot;
    private final MtxLoggingNotifySAMStatus mMtxLoggingNotifySAMStatus;
    private final MtxExtScreenOffPush mMtxExtScreenOffPush;
    private final MtxExtBrowseEnterPush mMtxExtBrowseEnterPush;
    private final MtxExtOtherOperation mMtxExtOtherOperation;
    private final MtxLogBackupStartSuccess mMtxLogBackupStartSuccess;
    private final MtxLogBackupStartFailureContinue mMtxLogBackupStartFailureContinue;
    private final MtxLogBackupStartFailureNoContinue mMtxLogBackupStartFailureNoContinue;
    private final MtxLogBackup mMtxLogBackup;
    private final MtxScreenshotStartSuccess mMtxScreenshotStartSuccess;
    private final MtxScreenshotStartFailureContinue mMtxScreenshotStartFailureContinue;
    private final MtxScreenshotStartFailureNoContinue mMtxScreenshotStartFailureNoContinue;
    private final MtxUsbInsertionStartSuccess mMtxUsbInsertionStartSuccess;
    private final MtxUsbInsertionStartSuccessHoldModeStandby mMtxUsbInsertionStartSuccessHoldModeStandby;
    private final MtxUsbInsertionStartSuccessHoldMode mMtxUsbInsertionStartSuccessHoldMode;
    private final MtxUsbInsertionStartFailure mMtxUsbInsertionStartFailure;
    private final MtxUsbInsertionStartFailureHoldModeStandby mMtxUsbInsertionStartFailureHoldModeStandby;
    private final MtxUsbInsertionStartFailureHoldMode mMtxUsbInsertionStartFailureHoldMode;
    private final MtxUsbInsertionStartFailureUsbInsertion mMtxUsbInsertionStartFailureUsbInsertion;
    private final MtxUsbInsertion mMtxUsbInsertion;
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    private MatrixCell[][] mJumpTable;

    LoggerServiceMtx() {
        mMtxProcessStartUp = new MtxProcessStartUp();
        mMtxProcessStart = new MtxProcessStart();
        mMtxAppStop = new MtxAppStop();
        mMtxProcessStop = new MtxProcessStop();
        mMtxProcessStopHoldModeStandby = new MtxProcessStopHoldModeStandby();
        mMtxProcessStopHoldMode = new MtxProcessStopHoldMode();
        mMtxProcessReStart = new MtxProcessReStart();
        mMtxProcessEnd = new MtxProcessEnd();
        mMtxScreenOffPush = new MtxScreenOffPush();
        mMtxScreenOffPushHoldModeStandby = new MtxScreenOffPushHoldModeStandby();
        mMtxScreenOffReleaseHoldModeStandby = new MtxScreenOffReleaseHoldModeStandby();
        mMtxScreenOffReleaseHoldMode = new MtxScreenOffReleaseHoldMode();
        mMtxBrowseEnterPush = new MtxBrowseEnterPush();
        mMtxBrowseEnterRelease = new MtxBrowseEnterRelease();
        mMtxOtherOperationHoldModeStandby = new MtxOtherOperationHoldModeStandby();
        mMtxOtherOperationHoldMode = new MtxOtherOperationHoldMode();
        mMtxHoldModeStandbyTimeout = new MtxHoldModeStandbyTimeout();
        mMtxHoldModeTimeout = new MtxHoldModeTimeout();
    	mMtxLoggingReqLogBackup = new MtxLoggingReqLogBackup();
    	mMtxLoggingReqScreenShot = new MtxLoggingReqScreenShot();
    	mMtxLoggingNotifySAMStatus = new MtxLoggingNotifySAMStatus();
        mMtxExtScreenOffPush = new MtxExtScreenOffPush();
        mMtxExtBrowseEnterPush = new MtxExtBrowseEnterPush();
        mMtxExtOtherOperation = new MtxExtOtherOperation();
        mMtxLogBackupStartSuccess = new MtxLogBackupStartSuccess();
        mMtxLogBackupStartFailureContinue = new MtxLogBackupStartFailureContinue();
        mMtxLogBackupStartFailureNoContinue = new MtxLogBackupStartFailureNoContinue();
        mMtxLogBackup = new MtxLogBackup();
        mMtxScreenshotStartSuccess = new MtxScreenshotStartSuccess();
        mMtxScreenshotStartFailureContinue = new MtxScreenshotStartFailureContinue();
        mMtxScreenshotStartFailureNoContinue = new MtxScreenshotStartFailureNoContinue();
        mMtxUsbInsertionStartSuccess = new MtxUsbInsertionStartSuccess();
        mMtxUsbInsertionStartSuccessHoldModeStandby = new MtxUsbInsertionStartSuccessHoldModeStandby();
        mMtxUsbInsertionStartSuccessHoldMode = new MtxUsbInsertionStartSuccessHoldMode();
        mMtxUsbInsertionStartFailure = new MtxUsbInsertionStartFailure();
        mMtxUsbInsertionStartFailureHoldModeStandby = new MtxUsbInsertionStartFailureHoldModeStandby();
        mMtxUsbInsertionStartFailureHoldMode = new MtxUsbInsertionStartFailureHoldMode();
        mMtxUsbInsertionStartFailureUsbInsertion = new MtxUsbInsertionStartFailureUsbInsertion();
        mMtxUsbInsertion = new MtxUsbInsertion();
        mMtxIll = new MtxIll();
        mMtxNop = new MtxNop();

        // ジャンプテーブル
        MatrixCell[][] jumpTable = {
                //{Idle, Stop, Working, HOLD Mode遷移待機中,
                // HOLD Mode, Logging(LogBackup), Logging(Screenshot), Logging(UsbInsertion)},
                /* 基本機能 */
                //起動
                {mMtxProcessStartUp, mMtxIll, mMtxIll, mMtxIll,
                 mMtxIll, mMtxIll, mMtxIll, mMtxIll},
                //開始
                {mMtxProcessStart, mMtxIll, mMtxIll, mMtxIll,
                 mMtxIll, mMtxIll, mMtxIll, mMtxIll},
                //停止
                {mMtxAppStop, mMtxIll, mMtxProcessStop, mMtxProcessStopHoldModeStandby,
                 mMtxProcessStopHoldMode, mMtxProcessStop, mMtxProcessStop, mMtxProcessStop},
                //再開
                {mMtxIll, mMtxProcessReStart, mMtxIll, mMtxIll,
                 mMtxIll, mMtxIll, mMtxIll, mMtxIll},
                //終了
                {mMtxIll, mMtxProcessEnd, mMtxProcessEnd, mMtxProcessEnd,
                 mMtxProcessEnd, mMtxProcessEnd, mMtxProcessEnd, mMtxProcessEnd},

                /* HOLD Mode遷移 */
                //Screen offキーPush
                {mMtxNop, mMtxNop, mMtxScreenOffPush, mMtxScreenOffPushHoldModeStandby,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},
                //Screen offキーRelease
                {mMtxNop, mMtxNop, mMtxNop, mMtxScreenOffReleaseHoldModeStandby,
                 mMtxScreenOffReleaseHoldMode, mMtxNop, mMtxNop, mMtxNop},
                //Browse/EnterキーPush
                {mMtxNop, mMtxNop, mMtxNop, mMtxBrowseEnterPush,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},
                //Browse/EnterキーRelease
                {mMtxNop, mMtxNop, mMtxNop, mMtxBrowseEnterRelease,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},
                //上記以外のキー操作
                {mMtxNop, mMtxNop, mMtxNop, mMtxOtherOperationHoldModeStandby,
                 mMtxOtherOperationHoldMode, mMtxNop, mMtxNop, mMtxNop},
                //HOLD Mode遷移待機タイムアウト
                {mMtxNop, mMtxNop, mMtxNop, mMtxHoldModeStandbyTimeout,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},
                //HOLD Modeタイムアウト
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxHoldModeTimeout, mMtxNop, mMtxNop, mMtxNop},
        	
        	    /* Logging要求(LogBackup,ScreenShot)開始(from V-CPU) */
                //LogBackup要求
                {mMtxNop, mMtxNop, mMtxLoggingReqLogBackup, mMtxNop,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},
                //ScreenShot要求
                {mMtxNop, mMtxNop, mMtxLoggingReqScreenShot, mMtxNop,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},
                //SAM Status通知
                {mMtxNop, mMtxNop, mMtxLoggingNotifySAMStatus, mMtxLoggingNotifySAMStatus,
                 mMtxLoggingNotifySAMStatus, mMtxLoggingNotifySAMStatus, mMtxLoggingNotifySAMStatus, mMtxLoggingNotifySAMStatus},

                /* Logging(LogBackup,Screenshot)開始 */
                //Screen offキーPush
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxExtScreenOffPush, mMtxNop, mMtxNop, mMtxNop},
                //Browse/EnterキーPush
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxExtBrowseEnterPush, mMtxNop, mMtxNop, mMtxNop},
                //上記以外のキー操作
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxNop, mMtxNop, mMtxNop},

                /* Logging(LogBackup) */
                //Logging(LogBackup)開始成功
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxLogBackupStartSuccess, mMtxNop, mMtxNop},
                //Logging(LogBackup)開始失敗(継続可)
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxLogBackupStartFailureContinue, mMtxNop, mMtxNop},
                //Logging(LogBackup)開始失敗(継続不可)
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxLogBackupStartFailureNoContinue, mMtxNop, mMtxNop},
                //Logging(LogBackup)実施(成功/失敗)
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxLogBackup, mMtxNop, mMtxNop},

                /* Logging(LogBackup) */
                //Logging(Screenshot)実施成功
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxNop, mMtxScreenshotStartSuccess, mMtxNop},
                //Logging(Screenshot)実施失敗(継続可)
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxNop, mMtxScreenshotStartFailureContinue, mMtxNop},
                //Logging(Screenshot)実施失敗(継続不可)
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxNop, mMtxScreenshotStartFailureNoContinue, mMtxNop},

                /* Logging(LogBackup) */
                //Logging(UsbInsertion)開始成功
                {mMtxNop, mMtxNop, mMtxUsbInsertionStartSuccess, mMtxUsbInsertionStartSuccessHoldModeStandby,
                 mMtxUsbInsertionStartSuccessHoldMode, mMtxNop, mMtxNop, mMtxNop},
                //Logging(UsbInsertion)開始失敗
                {mMtxNop, mMtxNop, mMtxUsbInsertionStartFailure, mMtxUsbInsertionStartFailureHoldModeStandby,
                 mMtxUsbInsertionStartFailureHoldMode, mMtxNop, mMtxNop, mMtxNop},
                //Logging(UsbInsertion)実施(成功/失敗)
                {mMtxNop, mMtxNop, mMtxNop, mMtxNop,
                 mMtxNop, mMtxNop, mMtxNop, mMtxUsbInsertion},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(false);       //イベントキュー使用

        initTimer(); //タイマ初期化
        ComUtil.logdogInitialize();     //Logdog(CyclicLog)

        createPriorityOrderOurputMediaList(); //優先度順実行出力先メディアリスト生成
    }

    // この機能動作マトリックスにイベントを投げるための関数
    public boolean matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateLoggerServiceMatrix matrixStateId) {
        int newState = matrixStateId.ordinal();
        super.SetState(newState);
    }

    // ログ出力のための関数
    @SuppressWarnings("SameReturnValue")
    protected boolean outputLog(String logString) {
        // Logdog class libを使ってログ出力するコードを実装する
        return true;
    }

    // -------------------------------------------------------------------------
    /*!
        HOLD Mode情報初期化
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void initHoldModeInfo() {
        mExtInputKeyServiceSubscribe = SubscribeStatus.NOT_IMPLEMENTED; //subscribe状態
    }

    // -------------------------------------------------------------------------
    /*!
        Logging情報初期化
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void initLoggingInfo() {
        //実行出力先メディア
        mOutputMedia = getFirstOutputMedia();

        //Popup情報
        mScreenCapture = PopupInfo.NONE;
        mEmmc = PopupInfo.NONE;
        mUsb = PopupInfo.NONE;
        mSd = PopupInfo.NONE;
        mExLogger = PopupInfo.NONE;
        mFileName = "";

        //USB挿入Log種別
        mExtLogInfo = LogdogConstants.EXT_KIND_SNAPSHOT;

    }

    // -------------------------------------------------------------------------
    /*!
        Popup表示有無情報初期化
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void initShowPopup() {
        //Popup表示有無情報
        mShowPopup = false;
    }

    // -------------------------------------------------------------------------
    /*!
        タイマ初期化
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void initTimer() {
        //HOLD Mode遷移待機タイマー停止
        if (null != mStandbyTimer) {
            mStandbyTimer.cancel();
            mStandbyTimer = null;
        }
        //HOLD Modeタイマー停止
        if (null != mHoldModeTimer) {
            mHoldModeTimer.cancel();
            mHoldModeTimer = null;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        タイムアウト
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    class TimerOutTask extends TimerTask {
        @SuppressWarnings("UnusedAssignment")
        int mTimerSeqNo = 0;    //タイマーシーケンスNo(複数のタイマー使用する場合に設定)

        //コンストラクタ
        @SuppressWarnings("unused")     //将来拡張用
        TimerOutTask(int segno) {
            mTimerSeqNo =    segno;
        }

        //タイムアウト処理
        public void run() {
            ComUtil.outputDebug("ERROR TIMEOUT SegNo:" + mTimerSeqNo);

            int param1;             //マトリクス第一引数
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param1 = 0;
            param2 = new ArrayList<>();

            switch (mTimerSeqNo) {
                case ComDefine.COM_LOG_TIMER_SEQNO_1:    //HOLD Mode遷移待機タイムアウト
                    //マトリクスコール(HOLD Mode遷移待機タイムアウト)
                    matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                            .MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT, param1, param2);
                    break;
                case ComDefine.COM_LOG_TIMER_SEQNO_2:    //HOLD Modeタイムアウト
                    //マトリクスコール(HOLD Modeタイムアウト)
                    matrixFunc(ComMtxDefine.MtxEventLoggerServiceMatrix
                            .MTX_EVENT_HOLDMODE_TIMEOUT, param1, param2);
                    break;
                case ComDefine.COM_LOG_TIMER_SEQNO_3:
                    break;
                default: //上記以外
                    break;
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        プロセス起動処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void processStartUp() {
    	//・SAMProxy接続処理
    	UserInterface.getInstance().registerSamListener();
    	
        //・[ExtendedServiceManager手続き]
        //         ・VehiclePowerServiceManager手続き処理
        vehiclePowerServiceManagerProcess();
    	
    	//         ・VehicleConfigManager(Read)手続き処理
    	vehicleConfigReadProcess();
    }

    // -------------------------------------------------------------------------
    /*!
        VehiclePowerServiceManager手続き処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void vehiclePowerServiceManagerProcess() {
        //・[VehiclePowerServiceManager手続き]
        //    ・vehiclePowerService =
        //        ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE)
        //    ・VehiclePowerServiceManager.setBinder(vehiclePowerService)
        //    ・IVehiclePowerServiceListener mVehiclePowerServiceListener =
        //        new IVehiclePowerServiceListener.Stub()
        //    ・VehiclePowerServiceManager準備状態：完了
        //    ・アプリ起動通知
        //       VehiclePowerServiceManager.getInstance().subscribeApp(
        //                                                           mVehiclePowerServiceListener)
        IBinder vehiclePowerService = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        if (null == vehiclePowerService) {
            ComUtil.outputDebug("Could not connect to VehiclePowerService");
        } else {
            VehiclePowerServiceManager.setBinder(vehiclePowerService);
            mVehiclePowerServiceManagerReady = ReadyInfo.READY;
            try {
                VehiclePowerServiceManager.getInstance()
                        .subscribeApp(UserInterface.getInstance().mVehiclePowerServiceListener, mClassName);
            } catch (RemoteException e) {
                ComUtil.outputDebug("Could not subscribe service to VehiclePowerService");
            }
        }
    }
	
    // -------------------------------------------------------------------------
    /*!
    	VehicleConfigManager(Read)手続き処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    private void vehicleConfigReadProcess() {
        //・[VehicleConfig(Read)接続手続き]
        //       VehiclePowerServiceManager.getInstance().subscribeApp(
        //                                                           mVehiclePowerServiceListener)
        IBinder vehicleConfigRead = ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (null == vehicleConfigRead) {
            ComUtil.outputDebug("Could not connect to VehicleConfig(Read)");
        } else {
            ComUtil.outputDebug("VehicleConfig(Read) connected");
            mVehicleConfigReadManagerReady = ReadyInfo.READY;
            VehicleConfigManager.setReaderBinder(vehicleConfigRead);
            
        }
    }

    // -------------------------------------------------------------------------
    /*!
        VehicleConfigManager(Read)手続き処理2
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    private void vehicleConfigReadProcess2() {
        int ret; // 戻り値
        VCByte vcByte = new VCByte(); // 取得情報

        // EOLReset実施状態を取得する。
        ret = VehicleConfigManager.getInstance().getByte("EOL_NON_RESET_FLAG", vcByte);
        ComUtil.outputDebug("VehicleConfigManager::getByte(EOL_NON_RESET_FLAG) ret=" + ret + " vcByte=" + vcByte.value);
        if( ret == VehicleConfigManager.ERR_FAILED ){
            vcByte.value = 0x00;
        }
        
        // EOLReset実施状態を設定する。
        mComResidentDataInfo.setEOLStatus(vcByte.value);
        
        // V-CPUへ通知する。
        sendLoggingAvailabilitySatus();
       
        // CAN Archi情報を取得する。
        byte pnet;
        ret = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", vcByte);
        ComUtil.outputDebug("VehicleConfigManager::getByte(CAN_ARCHI) ret=" + ret + " vcByte=" + vcByte.value);
        if( ret == VehicleConfigManager.ERR_FAILED ){
            vcByte.value = 0x00;
        }
        
        if( vcByte.value == 0x03 ){
            pnet = 0x01;
        } else {
            pnet = 0x00;
        }
        
        // PNet情報を設定する。
        mComResidentDataInfo.setPNetInfo(pnet);
        
    }

    // -------------------------------------------------------------------------
    /*!
        V-CPU/ISMへログ取得可否状態を送信処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    private void sendLoggingAvailabilitySatus() {

        byte loggingStatus = 0x02; // (0x00: Logging不可、 0x01: Logging可、 0x02: 判定前)
        // EOLReset実施状態を取得する。
        byte eolResetStatus = mComResidentDataInfo.getEOLStatus();
        if( eolResetStatus == 0x02 ) {
            // まだ設定されていないため送信しない
            ComUtil.outputDebug("EOL Reset Status has not set yet.");
            return;
        }
        
        // SAM有効／無効状態を取得する。
        byte samStatus = mComResidentDataInfo.getSAMStatus();
        
        // ログ取得可否判定
        if( eolResetStatus == 0x00 ){
            // EOLReset未実行の場合SAM状態に関わらずLogging可能
            loggingStatus = 0x01;
        } else if( eolResetStatus == 0x01 ){
            // EOLReset実行後、
            if( samStatus == 0x01 ){
                // SAM有効時のみLogging可能
                loggingStatus = 0x01;
            }
        }

        // 判定後もloggingStatusが判定前状態ならば、不可とする。
        if( loggingStatus != 0x01 ){
            // Failsafe処理
            loggingStatus = 0x00;
            ComUtil.outputDebug("loggingStatus is set 0x00 because logging status is not 0x01.");
        }
        
        // loggingStatusを記憶する。
        mComResidentDataInfo.setLoggingAvaStatus(loggingStatus);
        ComUtil.outputDebug("loggingStatus = " + loggingStatus );
        
        // ISMへ送信する。
        sendLoggingAvailabilitySatusToISM(); //★
        
        // PNetの場合、V-CPUへ通知を送らない。（V-CPUはデフォルトでLoggingStatus = 0x00であるため、PNetの場合送る必要が無い)
        if( mComResidentDataInfo.getPNetInfo() == 0x01 ){
            ComUtil.outputDebug("logginStatus is not sent to V-CPU.(PNetInfo=0x01)");
            return;
        }
        
        // V-CPUへ通知する。
        List<Byte> sendData = new ArrayList<>();    //送信データ
        sendData.clear();
        sendData.add(loggingStatus);
        UserInterface.getInstance().sendCmd(0xD386, sendData);
        
        return;
    }
    
    public void sendLoggingAvailabilitySatusToISM() {
        byte loggingStatus = 0x00;

        mSendLoggingStatusISM = false;
        loggingStatus = mComResidentDataInfo.getLoggingAvaStatus();
        
        if( mComResidentDataInfo.getIsmInterface() != null ){
            ELoggingFeasibilityState state = ELoggingFeasibilityState.NOT_VALID;
            if( loggingStatus == 0x01 ){
                state = ELoggingFeasibilityState.VALID;
            }

            try {
                mComResidentDataInfo.getIsmInterface().loggingCombinationFeasibilityChanged(state);
                ComUtil.outputDebug("loggingCombinationFeasibilityChanged() state = " + state);
            } catch (RemoteException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("loggingCombinationFeasibilityChanged() remoteException");
            }
        }else{
            // ISMより先に実行された場合は、送信をいったん保留しISMとの接続完了後に送信する。
            ComUtil.outputDebug("mComResidentDataInfo.getIsmInterface() is null. LoggingStatus will be sent after connecting to ISM.");
            mSendLoggingStatusISM = true;
        }
        
        return;
    }    
    
    // -------------------------------------------------------------------------
    /*!
        プロセス開始処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void processStart() {
        //CpuComService手続き
        cpuComSrvProc();

        //ExternalInputKeyService手続き
        extInputKeySrvProc();

        //PopupService手続き
        popupSrvProc();
    
        //LogdogService手続き
        logdogSrvProc();

        //プロセス開始準備完了チェック処理
        processReadinessCheck();
        
        // VehicleConfigから必要情報を収集＆V-CPUにLogging可否情報送信
        vehicleConfigReadProcess2();
    
        //・[VehiclePowerManager手続き]
        //    ・アプリ開始通知
        //      VehiclePowerServiceManager.getInstance().startComplete()
        try {
            VehiclePowerServiceManager.getInstance().startComplete(mClassName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    /*!
        プロセス停止処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void processStop() {
        //・[Logging用Popup表示されている場合]
        //    ・Popup消去
        //        開始(成功)Popup
        //        開始(失敗)Popup
        //        結果Popup
        if (0 <= mReceiptNumber) {
            try {
                PopupManager.getInstance().cancel(mReceiptNumber, false);
                mReceiptNumber = ComDefine.COM_LOG_INV_RECEIPT_NUM;
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }

        //・[VehiclePowerManager手続き]
        //    ・アプリ停止通知
        //      VehiclePowerServiceManager.getInstance().stopCompleteApp()
        try {
            VehiclePowerServiceManager.getInstance().stopCompleteApp(mClassName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    /*!
        プロセス再開処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    @SuppressWarnings("EmptyMethod")
    private void processReStart() {
        //V-CPUへログ取得可否状態を送信する。
        sendLoggingAvailabilitySatus();
        
        if(mRestartResumeFlag == 1){
            //・[VehiclePowerManager手続き]
            //    ・アプリ再開通知
            //      VehiclePowerServiceManager.getInstance().restartCompleteApp()
            try {
                VehiclePowerServiceManager.getInstance().restartCompleteApp(mClassName);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else if(mRestartResumeFlag == 2){
            //・[VehiclePowerManager手続き]
            //    ・アプリレジューム通知
            //      VehiclePowerServiceManager.getInstance().resumeCompleteApp()
            try {
                VehiclePowerServiceManager.getInstance().resumeCompleteApp(mClassName);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            // 想定外
        }
        
        //Restart/Resume判別フラグを初期化
        mRestartResumeFlag = 0;
        
    }

    // -------------------------------------------------------------------------
    /*!
        プロセス終了処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    @SuppressWarnings("EmptyMethod")
    private void processEnd() {
        //NOP
    }

    // -------------------------------------------------------------------------
    /*!
        HOLD Mode遷移待機_開始処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void holdModeStandbyStart() {
        // SAM無効の場合、HOLD Modeに遷移させない。
        if( mComResidentDataInfo.getLoggingAvaStatus() == 0x00 ){
            ComUtil.outputDebug("No transit to HOLD mode.(LoggingAvaStatus=0x00)");
            return;
        }
        
        // PNetでない場合、HOLD Modeに遷移させない
        if( mComResidentDataInfo.getPNetInfo() == 0x00 ){
            ComUtil.outputDebug("No transit to HOLD mode.(PNetInfo=0x00)");
            return;
        }
        
        //・HOLD Mode情報初期化
        //・HOLD Mode遷移待機タイマー(1秒)開始
        TimerOutTask timeOutTaskStandby
                = new TimerOutTask(ComDefine.COM_LOG_TIMER_SEQNO_1); //HOLD Mode遷移待機タイムアウトタスク
        mStandbyTimer = new Timer();    //タイマー生成

        initHoldModeInfo();
        mStandbyTimer.schedule(timeOutTaskStandby, ComDefine.COM_LOG_TIME_1S);
    }

    // -------------------------------------------------------------------------
    /*!
        HOLD Mode遷移待機_終了処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void holdModeStandbyEnd() {
        //・HOLD Mode遷移待機タイマー(1秒)停止
        initTimer();
    }

    // -------------------------------------------------------------------------
    /*!
        HOLD Mode_開始処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void holdModeStart() {
        //・ExternalInputKeyService subscribe処理
        extInputKeyServiceSubscribe();
    }

    // -------------------------------------------------------------------------
    /*!
        HOLD Mode_終了処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void holdModeEnd() {
        //・HOLD Modeタイマー(3秒)停止
        //・ExternalInputKeyService unsubscribe処理
        initTimer();
        extInputKeyServiceUnSubscribe();
    }

    // -------------------------------------------------------------------------
    /*!
        ExternalInputKeyService subscribe処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void extInputKeyServiceSubscribe() {
        //・[ExternalInputKeyService_subscribe状態 = 未実施]
        //     ・SCREEN_OFF登録→ExternalInputKeyService
        //        int subscribeKeyPress( KeyPriorityPair keyprio, IExternalInputKeyServiceListener* listener)
        //                Key:SCREEN_OFF
        //                Priority:PRIORITY_MAX
        //    ・BROWSE_ENTER登録→ExternalInputKeyService
        //         int subscribeKeyPress( KeyPriorityPair keyprio, IExternalInputKeyServiceListener* listener)
        //                Key:BROWSE_ENTER
        //                Priority:PRIORITY_MAX
        //    ・ExternalInputKeyService_subscribe状態：実施中
        ComUtil.outputDebug(String.format(Locale.US,
                "ExtInputKeyServiceSubscribe:%s", mExtInputKeyServiceSubscribe));

        //noinspection UnusedAssignment
        int result = Error.ERR_FAILED;

        if (SubscribeStatus.NOT_IMPLEMENTED == mExtInputKeyServiceSubscribe) {
            KeyPriorityPair keyPriorityPair = new KeyPriorityPair();

            keyPriorityPair.setKeyCode(EKey.SCREEN_OFF);
            keyPriorityPair.setKeyPrio(EKeyPriority.PRIORITY_MAX);
            result = ExternalInputKeyManager.getInstance()
                    .subscribeKeyPress(keyPriorityPair, UserInterface.getInstance().mExternalInputKeyServiceListener);
            if (Error.ERR_SUCCESS != result) {
                ComUtil.outputDebug(String.format(Locale.US,
                        "subscribeKeyPress(Code;%d, Prio:%d) err:%d",
                        keyPriorityPair.getKeyCode(), keyPriorityPair.getKeyPrio(), result));
            }

            keyPriorityPair.setKeyCode(EKey.BROWSE_ENTER);
            keyPriorityPair.setKeyPrio(EKeyPriority.PRIORITY_MAX);
            result = ExternalInputKeyManager.getInstance()
                    .subscribeKeyPress(keyPriorityPair, UserInterface.getInstance().mExternalInputKeyServiceListener);
            if (Error.ERR_SUCCESS != result) {
                ComUtil.outputDebug(String.format(Locale.US,
                        "subscribeKeyPress(Code;%d, Prio:%d) err:%d",
                        keyPriorityPair.getKeyCode(), keyPriorityPair.getKeyPrio(), result));
            }

            mExtInputKeyServiceSubscribe = SubscribeStatus.IN_PROGRESS;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        ExternalInputKeyService unsubscribe処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void extInputKeyServiceUnSubscribe() {
        //・[ExternalInputKeyService_subscribe状態 = 実施中]
        //    ・全キー登録解除→ExternalInputKeyService
        //        void unsubscribeAllKeys()
        //    ・ExternalInputKeyService_subscribe状態：未実施
        ComUtil.outputDebug(String.format(Locale.US,
                "ExtInputKeyServiceSubscribe:%s", mExtInputKeyServiceSubscribe));

        if (SubscribeStatus.IN_PROGRESS == mExtInputKeyServiceSubscribe) {
            ExternalInputKeyManager.getInstance().unsubscribeAllKeys();
            mExtInputKeyServiceSubscribe = SubscribeStatus.NOT_IMPLEMENTED;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(LogBackup)_開始処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void logBackupStart() {
        //・Logging情報初期化
        //・requestSnapshotLog(Logging情報-実行出力先メディア, ログ取得優先度, 割り込み有無, タグ)→LogdogService
        initLoggingInfo();
        try {
            LogdogDiagManager.getInstance().requestSnapshotLog(mOutputMedia, ComDefine.COM_LOG_LOGDOG_PRIORITY_LOW, false, "" );
        } catch (IllegalArgumentException | RemoteException e) {
            if (e instanceof IllegalArgumentException) {
                e.printStackTrace();
            }
            if (e instanceof RemoteException) {
                e.printStackTrace();
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(LogBackup)_終了処理(開始失敗)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void logBackupEndStartFailure() {
        //・開始(失敗)Popup表示処理
        //・Logging情報初期化
        //・Popup表示有無情報初期化
        // PopupはLogdogで出力するため、ここでは何もしない。
        //startFailurePopup();
        initLoggingInfo();
        //initShowPopup();
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(LogBackup)_終了処理(実施終了)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void logBackupEnd() {
        //・結果Popup表示処理
        //・Logging情報初期化
        //・Popup表示有無情報初期化
        // PopupはLogdogで出力するため、ここでは何もしない。
        //resultPopup();
        initLoggingInfo();
        //initShowPopup();
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(Screenshot)_開始処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void screenshotStart() {
        //・Logging情報初期化
        //・requestScreenshot(Logging情報-実行出力先メディア)→LogdogService
        initLoggingInfo();
        try {
            LogdogDiagManager.getInstance().requestScreenCapture(mOutputMedia);
        } catch (IllegalArgumentException | RemoteException e) {
            if (e instanceof IllegalArgumentException) {
                e.printStackTrace();
            }
            if (e instanceof RemoteException) {
                e.printStackTrace();
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(Screenshot)_終了処理(実施終了)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void screenshotEnd() {
        //・結果Popup表示処理
        //・Logging情報初期化
        //・Popup表示有無情報初期化
        // PopupはLogdogで出力するため、ここでは何もしない。
        // resultPopup();
        initLoggingInfo();
        // initShowPopup();
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(UsbInsertion)_開始処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void usbInsertionStart() {
        //・Logging情報初期化
        //・Logging情報-USB挿入Log種別：kindExtraInfo
        //・Popup情報-ScreenCapture
        //    ・[enabledExtraInfo=ENABLE_INFO_SCREENSHOT_FAILED]
        //          ・Failure設定
        //    ・[enabledExtraInfo=その他]
        //          ・Successful設定
        //・開始(成功)Popup表示処理
        initLoggingInfo();
        mExtLogInfo = mTmpReceiveData.getOnNotifyLogStartResult().mKindExtraInfo;

        ComUtil.outputDebug(String.format(Locale.US,
                "ExtLogInfo:%s", mExtLogInfo));

        //if (LogdogConstants.ENABLE_INFO_SCREENSHOT_FAILED
        //        == mTmpReceiveData.getOnNotifyLogStartResult().mEnabledExtraInfo) {
        //    mScreenCapture = PopupInfo.FAILURE;
        //} else {
        //    mScreenCapture = PopupInfo.SUCCESSFUL;
        //}
        // PopupはLogdogで出力するため、ここでは何もしない。
        //startSuccessPopup();
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(UsbInsertion)_終了処理(開始失敗)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void usbInsertionEndStartFailure() {
        //・開始(失敗)Popup表示処理
        //・Logging情報初期化
        //・Popup表示有無情報初期化
        // PopupはLogdogで出力するため、ここでは何もしない。
        //startFailurePopup();
        initLoggingInfo();
        //initShowPopup();
    }

    // -------------------------------------------------------------------------
    /*!
        Logging(UsbInsertion)_終了処理(実施終了)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private void usbInsertionEnd() {
        //・結果Popup表示処理
        //・Logging情報初期化
        //・Popup表示有無情報初期化
        // PopupはLogdogで出力するため、ここでは何もしない。
        //resultPopup();
        initLoggingInfo();
        //initShowPopup();
    }

    // -------------------------------------------------------------------------
    /*!
        開始(成功)Popup表示処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya          R1L-RefreshではPopupを出さないので、コール元で止める。
    */
    private void startSuccessPopup() {
        //・[Popup表示有無情報=表示無しの場合]
        //　以降の処理を実施せず終了
        //
        //・[他Logging用Popup表示中の場合]
        //    ・表示中Logging用Popup消去 → PopupService
        //        boolean PopupManager::cancel (int receiptNumber, boolean needReply)
        //
        //・開始（成功)Popup表示→PopupService
        //    ・Popup表示情報(PopupReqInfo)設定　※右記詳細参照
        //    ・Popup表示
        //        int PopupManager::show (ExtPopupReqInfo popupReqInfo ,
        //                                           ExtPopupNotificationListener mPopupServiceListener)
        //【Memo：Popupレイアウト仕様】
        //・Popupタイプ：ボタンなし型
        //・自動非表示：なし
        //・本文メッセージ：
        //    ・ScreenCapture
        //            "タイトル：" + "Successful" or "Failure"
        //    ・固定"Writing logs...Please wait for completion"
        //
        //【Memo：Popup表示情報設定 詳細】
        //・RemoteViews views = new RemoteViews(getPackageName(), R.layout.logger_popup);
        //・views.setTextViewText(R.id.Title, "LoggerService");
        //・views.setTextViewText(R.id.Message, 上記本文メッセージ);
        //
        //・setShowPriority:9
        //・setRemovalType:REMOVAL_TYPE_REMAIN
        //・setDisplayTime:0
        //・setContent(views)
        //・setUserOperation(false)
        if (!mShowPopup) {
            ComUtil.outputDebug("isShowPopup:false");
        } else {
            StringBuilder msg = new StringBuilder();    //Popup表示文字列作成用変数

            //Popup表示文字列作成
            if (PopupInfo.SUCCESSFUL == mScreenCapture) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_SCREENCAPTURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_SUCCESS)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else if (PopupInfo.FAILURE == mScreenCapture) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_SCREENCAPTURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_FAILURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            }
            //固定表示
            msg.append(ComDefine.COM_LOG_POPUP_MSG_WAIT_MSG);

            ComUtil.outputDebug(String.format(Locale.US,
                    "TITLE:%s", ComDefine.COM_LOG_POPUP_MSG_TITLE));
            ComUtil.outputDebug(String.format(Locale.US,
                    "MESSAGE:\n%s", msg.toString()));

            ExtPopupReqInfo popupReqInfo = new ExtPopupReqInfo();

            RemoteViews views = new RemoteViews(UserInterface.getInstance().getPackageName(), R.layout.logger_popup);
            views.setTextViewText(R.id.Title, ComDefine.COM_LOG_POPUP_MSG_TITLE);
            views.setTextViewText(R.id.Message, msg.toString());

            popupReqInfo.setShowPriority(ComDefine.COM_LOG_POPUP_SHOW_PRIORITY_9);
            popupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
            popupReqInfo.setDisplayTime(ComDefine.COM_LOG_POPUP_DISPLAY_TIME_0S);
            popupReqInfo.setContent(views);
            popupReqInfo.setUserOperation(false);

            if (0 <= mReceiptNumber) {
                try {
                    ComUtil.outputDebug(String.format(Locale.US,
                            "PopupManager.cancel(ReceiptNumber:%d, false)", mReceiptNumber));
                    PopupManager.getInstance().cancel(mReceiptNumber, false);
                    mReceiptNumber = ComDefine.COM_LOG_INV_RECEIPT_NUM;
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            try {
                mReceiptNumber = PopupManager.getInstance().show(popupReqInfo,
                        UserInterface.getInstance().mExtPopupNotificationListener);
                ComUtil.outputDebug(String.format(Locale.US,
                        "PopupManager.show() Return ReceiptNumber:%d", mReceiptNumber));
            } catch (IllegalArgumentException | RemoteException e) {
                if (e instanceof IllegalArgumentException) {
                    e.printStackTrace();
                }
                if (e instanceof RemoteException) {
                    e.printStackTrace();
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        開始(失敗)Popup表示処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya          R1L-RefreshではPopupを出さないので、コール元で止める。
    */
    private void startFailurePopup() {
        //・[Popup表示有無情報=表示無しの場合]
        //　以降の処理を実施せず終了
        //
        //・[他Logging用Popup表示中の場合]
        //    ・表示中Logging用Popup消去 → PopupService
        //        boolean PopupManager::cancel (int receiptNumber, boolean needReply)
        //
        //・開始(失敗)Popup表示→PopupService
        //    ・Popup表示情報(PopupReqInfo)設定　※右記詳細参照
        //    ・Popup表示
        //        int PopupManager::show (ExtPopupReqInfo popupReqInfo ,
        //                                           ExtPopupNotificationListener mPopupServiceListener)
        //【Memo：Popupレイアウト仕様】
        //・Popupタイプ：ボタンなし型
        //・自動非表示：表示から8秒後に非表示
        //・本文メッセージ：
        //    ・固定"Writing logs failure."
        //
        //    ※開始(失敗)Popup時はScreenCapture結果の表示は不要
        //
        //【Memo：Popup表示情報設定 詳細】
        //・RemoteViews views = new RemoteViews(getPackageName(), R.layout.logger_popup);
        //・views.setTextViewText(R.id.Title, "LoggerService");
        //・views.setTextViewText(R.id.Message, 上記本文メッセージ);
        //
        //・setShowPriority:9
        //・setRemovalType:REMOVAL_TYPE_REMAIN
        //・setDisplayTime:8
        //・setContent(views)
        //・setUserOperation(false)
        if (!mShowPopup) {
            ComUtil.outputDebug("isShowPopup:false");
        } else {
            ComUtil.outputDebug(String.format(Locale.US,
                    "TITLE:%s", ComDefine.COM_LOG_POPUP_MSG_TITLE));
            ComUtil.outputDebug(String.format(Locale.US,
                    "MESSAGE:\n%s", ComDefine.COM_LOG_POPUP_MSG_FAILURE_MSG));

            ExtPopupReqInfo popupReqInfo = new ExtPopupReqInfo();
            RemoteViews views = new RemoteViews(UserInterface.getInstance().getPackageName(), R.layout.logger_popup);
            views.setTextViewText(R.id.Title, ComDefine.COM_LOG_POPUP_MSG_TITLE);
            views.setTextViewText(R.id.Message, ComDefine.COM_LOG_POPUP_MSG_FAILURE_MSG);

            popupReqInfo.setShowPriority(ComDefine.COM_LOG_POPUP_SHOW_PRIORITY_9);
            popupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
            popupReqInfo.setDisplayTime(ComDefine.COM_LOG_POPUP_DISPLAY_TIME_8S);
            popupReqInfo.setContent(views);
            popupReqInfo.setUserOperation(false);

            if (0 <= mReceiptNumber) {
                try {
                    ComUtil.outputDebug(String.format(Locale.US,
                            "PopupManager.cancel(ReceiptNumber:%d, false)", mReceiptNumber));
                    PopupManager.getInstance().cancel(mReceiptNumber, false);
                    mReceiptNumber = ComDefine.COM_LOG_INV_RECEIPT_NUM;
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            try {
                mReceiptNumber = PopupManager.getInstance().show(popupReqInfo,
                        UserInterface.getInstance().mExtPopupNotificationListener);
                ComUtil.outputDebug(String.format(Locale.US,
                        "PopupManager.show() Return ReceiptNumber:%d", mReceiptNumber));
            } catch (IllegalArgumentException | RemoteException e) {
                if (e instanceof IllegalArgumentException) {
                    e.printStackTrace();
                }
                if (e instanceof RemoteException) {
                    e.printStackTrace();
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        結果Popup表示処理
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya          R1L-RefreshではPopupを出さないので、コール元で止める。
    */
    @SuppressWarnings({"IfCanBeSwitch", "StatementWithEmptyBody"})
    private void resultPopup() {
        //・[Popup表示有無情報=表示無しの場合]
        //　以降の処理を実施せず終了
        //
        //・[他Logging用Popup表示中の場合]
        //    ・表示中Logging用Popup消去 → PopupService
        //        boolean PopupManager::cancel (int receiptNumber, boolean needReply)
        //
        //・結果Popup表示→PopupService
        //    ・Popup表示情報(PopupReqInfo)設定　※右記詳細参照
        //    ・Popup表示
        //        int PopupManager::show (ExtPopupReqInfo popupReqInfo ,
        //                                           ExtPopupNotificationListener mPopupServiceListener)
        //【Memo：Popupレイアウト仕様】
        //・Popupタイプ：ボタンなし型
        //・自動非表示：表示から8秒後に非表示
        //・本文メッセージ
        //        ・ScreenCapture
        //        ・eMMC
        //        ・Write to external logger
        //        ・Write to USB memory
        //        ・Write to SD Card
        //                        "タイトル：" + "Successful" or "Failure"
        //        ・directoryName
        //                        "<" + 文字列 + ">"
        //
        //【Memo：Popup表示情報設定 詳細】
        //・RemoteViews views = new RemoteViews(getPackageName(), R.layout.logger_popup);
        //・views.setTextViewText(R.id.Title, "LoggerService");
        //・views.setTextViewText(R.id.Message, 上記本文メッセージ);
        //
        //・setShowPriority:9
        //・setRemovalType:REMOVAL_TYPE_REMAIN
        //・setDisplayTime:8
        //・setContent(views)
        //・setUserOperation(false)
        if (!mShowPopup) {
            ComUtil.outputDebug("isShowPopup:false");
        } else {
            StringBuilder msg = new StringBuilder();    //Popup表示文字列作成用変数

            //Popup表示文字列作成
            if (PopupInfo.SUCCESSFUL == mScreenCapture) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_SCREENCAPTURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_SUCCESS)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else if (PopupInfo.FAILURE == mScreenCapture) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_SCREENCAPTURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_FAILURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else {
                //上記以外
                //文字列未設定
            }
            if (PopupInfo.SUCCESSFUL == mEmmc) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_EMMC)
                        .append(ComDefine.COM_LOG_POPUP_MSG_SUCCESS)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else if (PopupInfo.FAILURE == mEmmc) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_EMMC)
                        .append(ComDefine.COM_LOG_POPUP_MSG_FAILURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else {
                //上記以外
                //文字列未設定
            }
            if (PopupInfo.SUCCESSFUL == mExLogger) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_EX_LOGGER)
                        .append(ComDefine.COM_LOG_POPUP_MSG_SUCCESS)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else if (PopupInfo.FAILURE == mExLogger) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_EX_LOGGER)
                        .append(ComDefine.COM_LOG_POPUP_MSG_FAILURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else {
                //上記以外
                //文字列未設定
            }
            if (PopupInfo.SUCCESSFUL == mUsb) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_USB)
                        .append(ComDefine.COM_LOG_POPUP_MSG_SUCCESS)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else if (PopupInfo.FAILURE == mUsb) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_USB)
                        .append(ComDefine.COM_LOG_POPUP_MSG_FAILURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else {
                //上記以外
                //文字列未設定
            }
            if (PopupInfo.SUCCESSFUL == mSd) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_SD)
                        .append(ComDefine.COM_LOG_POPUP_MSG_SUCCESS)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else if (PopupInfo.FAILURE == mSd) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_SD)
                        .append(ComDefine.COM_LOG_POPUP_MSG_FAILURE)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LF);
            } else {
                //上記以外
                //文字列未設定
            }
            if (!((null == mFileName) || mFileName.isEmpty())) {
                msg.append(ComDefine.COM_LOG_POPUP_MSG_LF)
                        .append(ComDefine.COM_LOG_POPUP_MSG_LESS_SIGN)
                        .append(mFileName)
                        .append(ComDefine.COM_LOG_POPUP_MSG_GREATER_SIGN);
            }

            ComUtil.outputDebug(String.format(Locale.US,
                    "TITLE:%s", ComDefine.COM_LOG_POPUP_MSG_TITLE));
            ComUtil.outputDebug(String.format(Locale.US,
                    "MESSAGE:\n%s", msg.toString()));

            ExtPopupReqInfo popupReqInfo = new ExtPopupReqInfo();

            RemoteViews views = new RemoteViews(UserInterface.getInstance().getPackageName(), R.layout.logger_popup);
            views.setTextViewText(R.id.Title, ComDefine.COM_LOG_POPUP_MSG_TITLE);
            views.setTextViewText(R.id.Message, msg.toString());

            popupReqInfo.setShowPriority(ComDefine.COM_LOG_POPUP_SHOW_PRIORITY_9);
            popupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
            popupReqInfo.setDisplayTime(ComDefine.COM_LOG_POPUP_DISPLAY_TIME_8S);
            popupReqInfo.setContent(views);
            popupReqInfo.setUserOperation(false);

            if (0 <= mReceiptNumber) {
                try {
                    ComUtil.outputDebug(String.format(Locale.US,
                            "PopupManager.cancel(ReceiptNumber:%d, false)", mReceiptNumber));
                    PopupManager.getInstance().cancel(mReceiptNumber, false);
                    mReceiptNumber = ComDefine.COM_LOG_INV_RECEIPT_NUM;
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            try {
                mReceiptNumber = PopupManager.getInstance().show(popupReqInfo,
                        UserInterface.getInstance().mExtPopupNotificationListener);
                ComUtil.outputDebug(String.format(Locale.US,
                        "PopupManager.show() Return ReceiptNumber:%d", mReceiptNumber));
            } catch (IllegalArgumentException | RemoteException e) {
                if (e instanceof IllegalArgumentException) {
                    e.printStackTrace();
                }
                if (e instanceof RemoteException) {
                    e.printStackTrace();
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        CpuComService手続き
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    public void cpuComSrvProc() {
        //・[CpuComService手続き]
        //    ・mCpuBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE)
        //    ・CpuComManager.setBinder(mCpuBinder)
        //    ・mComDiagCmdInfo.setCpuComCbList(cpuCommandList)
        //        ※登録CpuCommand:HWキーマップ状態通知(1180h)
        //    ・mCpuComManager.subscribeListCB(cpuCommandList, mCpuComServiceCallBack)
        //    ・mCpuComManager.subscribeErrorCB(new ICpuComServiceErrorListener.Stub())
        //    ・CpuComService準備状態：完了
        if (null == mCpuBinder) {
            mCpuBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        }
        if (null == mCpuBinder) {
            ComUtil.outputDebug("Could not connect to CpuComService");
        } else {
            List<CpuCommand> cpuCommandList = new ArrayList<>();    //CpuComManager登録リスト
            CpuCommand command_keymap = new CpuCommand();           //CpuCommandクラス for HW Keymap
            CpuCommand command_reqLogger = new CpuCommand();        //CpuCommandクラス for Logger要求
            

            ComUtil.outputDebug("CpuComService connected");
        
            //cmdとsubCmdを設定
            command_keymap.cmd = ComDefine.COM_LOG_HW_KEY_MAP_STATE_ANS >> 8;
            command_keymap.subCmd = ComDefine.COM_LOG_HW_KEY_MAP_STATE_ANS & 0xFF;
            cpuCommandList.add(command_keymap);
            
            // Logger要求CPU間通信登録
            command_reqLogger.cmd = ComDefine.COM_LOG_REQUEST_LOGGING_ANS >> 8;
            command_reqLogger.subCmd = ComDefine.COM_LOG_REQUEST_LOGGING_ANS & 0xFF;
            cpuCommandList.add(command_reqLogger);

            CpuComManager.setBinder(mCpuBinder);

            //インスタンス取得
            mCpuComManager = CpuComManager.getInstance();

            //コールバック登録
            mCpuComManager.subscribeListCB(cpuCommandList, UserInterface.getInstance().mCpuComServiceCallBack);

            //エラー受信コールバック登録
            mCpuComManager.subscribeErrorCB(UserInterface.getInstance().mCpuComServiceErrCallBack);

            //CpuComService準備状態：完了
            mCpuComServiceReady = ReadyInfo.READY;
        }
    }

    public void cpuComSrvProc_reconnection(IBinder iBinder) {
        //・[CpuComService手続き]
        //    ・CpuComManager.setBinder(mCpuBinder)
        //    ・mComDiagCmdInfo.setCpuComCbList(cpuCommandList)
        //        ※登録CpuCommand:HWキーマップ状態通知(1180h)
        //    ・mCpuComManager.subscribeListCB(cpuCommandList, mCpuComServiceCallBack)
        //    ・mCpuComManager.subscribeErrorCB(new ICpuComServiceErrorListener.Stub())
        if (null != iBinder) {
            List<CpuCommand> cpuCommandList = new ArrayList<>();    //CpuComManager登録リスト
            CpuCommand command_keymap = new CpuCommand();           //CpuCommandクラス for HW Keymap
            CpuCommand command_reqLogger = new CpuCommand();        //CpuCommandクラス for Logger要求

            //cmdとsubCmdを設定
            command_keymap.cmd = ComDefine.COM_LOG_HW_KEY_MAP_STATE_ANS >> 8;
            command_keymap.subCmd = ComDefine.COM_LOG_HW_KEY_MAP_STATE_ANS & 0xFF;
            cpuCommandList.add(command_keymap);
            
            // Logger要求CPU間通信登録
            command_reqLogger.cmd = ComDefine.COM_LOG_REQUEST_LOGGING_ANS >> 8;
            command_reqLogger.subCmd = ComDefine.COM_LOG_REQUEST_LOGGING_ANS & 0xFF;
            cpuCommandList.add(command_reqLogger);


            CpuComManager.setBinder(iBinder);

            //インスタンス取得
            mCpuComManager = CpuComManager.getInstance();

            //コールバック登録
            mCpuComManager.subscribeListCB(cpuCommandList, UserInterface.getInstance().mCpuComServiceCallBack);

            //エラー受信コールバック登録
            mCpuComManager.subscribeErrorCB(UserInterface.getInstance().mCpuComServiceErrCallBack);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        ExternalInputKeyService手続き
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    public void extInputKeySrvProc() {
        //・[ExternalInputKeyService手続き]
        //    ・ExtSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE)
        //    ・ExternalInputKeyManager.setBinder(ibinder)
        //    ・IExternalInputKeyListener mExternalInputKeyServiceListener =
        //           new ExternalInputKeyManager.IExternalInputKeyListener.Stub()
        //    ・ExternalInputKeyService準備状態：完了
        //
        //  ※subscribe/unsubscribeは機能実施毎に実施
        IBinder extInputKeyService = ExtSrvManager.getInstance().getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        if (null == extInputKeyService) {
            ComUtil.outputDebug("Could not connect to ExternalInputKeyService");
        } else {
            ExternalInputKeyManager.setBinder(extInputKeyService);
            //ExternalInputKeyService準備状態：完了
            mExtInputKeyServiceReady = ReadyInfo.READY;
        }
    }

    public void extInputKeySrvProc_reconnection(IBinder iBinder) {
        //・[ExternalInputKeyService手続き]
        //    ・ExternalInputKeyManager.setBinder(ibinder)
        if (null != iBinder) {
            ComUtil.outputDebug("@@setBinder");
            ExternalInputKeyManager.setBinder(iBinder);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        PopupService手続き
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    public void popupSrvProc() {
        //・[PopupService手続き]
        //    ・ExtSrvManager.getService(Const.POPUP_SERVICE)
        //    ・PopupManager.setBinder(ibinder)
        //    ・IPopupNotificationListener mPopupServiceListener =
        //            new PopupManager.IPopupNotificationListener.Stub()
        //    ・PopupService準備状態：完了
        IBinder popupService = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
        if (null == popupService) {
            ComUtil.outputDebug("Could not connect to PopupService");
        } else {
            PopupManager.setBinder(popupService);
            //PopupService準備状態：完了
            mPopupServiceReady = ReadyInfo.READY;
        }
    }
    
    public void popupSrvProc_reconnection(IBinder iBinder) {
        //・[PopupService手続き]
        //    ・PopupManager.setBinder(ibinder)
        if (null != iBinder) {
            ComUtil.outputDebug("@@setBinder");
            PopupManager.setBinder(iBinder);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        LogdogService手続き
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2021/05/10      K.Matsuo
    */
    public void logdogSrvProc() {
        //・[LogdogService手続き]
        //    ・ExtSrvManager.getService(Const.LOGDOG_DIAG_SERVICE)
        //    ・PopupManager.setBinder(ibinder)
        //    ・IPopupNotificationListener mPopupServiceListener =
        //            new PopupManager.IPopupNotificationListener.Stub()
        //    ・PopupService準備状態：完了
        IBinder logdogService = ExtSrvManager.getInstance().getService(Const.LOGDOG_DIAG_SERVICE);
        if (null == logdogService) {
            ComUtil.outputDebug("Could not connect to LogdogService");
        } else {
            LogdogDiagManager.setBinder(logdogService);
        
            //コールバック登録
            try {
                LogdogDiagManager.getInstance().registerListener(UserInterface.getInstance().mLogdogDiagNotificationListener);
            } catch (RemoteException e){
                e.printStackTrace();
            }

            //LogdogService準備状態：完了
            mLogdogServiceReady = LoggerServiceMtx.ReadyInfo.READY;
        }
    }
    
    public void logdogSrvProc_reconnection(IBinder iBinder) {
        //・[LogdogService手続き]
        //    ・LogdogDiagManager.setBinder(ibinder)
        if (null != iBinder) {
            ComUtil.outputDebug("@@setBinder");
            LogdogDiagManager.setBinder(iBinder);
            //コールバック登録
            try {
                LogdogDiagManager.getInstance().registerListener(UserInterface.getInstance().mLogdogDiagNotificationListener);
            } catch (RemoteException e){
                e.printStackTrace();
            }
        }
    }



    // -------------------------------------------------------------------------
    /**
     * プロセス開始準備完了チェック処理.
     *
     * @see     "-"
     */
    public void processReadinessCheck() {
        //・[開始準備情報 = 全Service完了時]
        //    ・状態：Working
        //
        //・[その他]
        //    ・NOP
        if ((ReadyInfo.READY == mExtendedServiceManagerReady)
                && (ReadyInfo.READY == mVehiclePowerServiceManagerReady)
                && (ReadyInfo.READY == mVehicleConfigReadManagerReady)
                && (ReadyInfo.READY == mCpuComServiceReady)
                && (ReadyInfo.READY == mLogdogServiceReady)
                && (ReadyInfo.READY == mExtInputKeyServiceReady)
                && (ReadyInfo.READY == mPopupServiceReady)) {
            setState(ComMtxDefine.MtxStateLoggerServiceMatrix.MTX_STATE_WORKING);
        }
    
        /////// ★★ WorkingCheck
        String readyStatus = "";
        
        readyStatus = readyStatus + "@@mExtendedServiceManagerReady=" + mExtendedServiceManagerReady + "\r\n";
        readyStatus = readyStatus + "@@mVehiclePowerServiceManagerReady=" + mVehiclePowerServiceManagerReady + "\r\n";
        readyStatus = readyStatus + "@@mVehicleConfigReadManagerReady=" + mVehicleConfigReadManagerReady + "\r\n";
        readyStatus = readyStatus + "@@mCpuComServiceReady=" + mCpuComServiceReady + "\r\n";
        readyStatus = readyStatus + "@@mLogdogServiceReady=" + mLogdogServiceReady + "\r\n";
        readyStatus = readyStatus + "@@mExtInputKeyServiceReady=" + mExtInputKeyServiceReady + "\r\n";
        readyStatus = readyStatus + "@@mPopupServiceReady=" + mPopupServiceReady + "\r\n";
        ComUtil.outputDebug(readyStatus);
    }

    // -------------------------------------------------------------------------
    /*!
        優先度順実行出力先メディアリスト生成
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        201p/xx/xx      H.Kawabata
    */
    private void createPriorityOrderOurputMediaList() {
        //初期化
        mOutputMediaList.clear();
        //優先度の高いものから順にListへ追加 → STANDARDに一旦集約させる。
//★        //優先度1
//★        mOutputMediaList.add(LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER); //External logger
//★        //優先度2
//★        mOutputMediaList.add(LogdogConstants.OUTPUT_KIND_USB_MEMORY); //USB memory
//★        //優先度3
//★        mOutputMediaList.add(LogdogConstants.OUTPUT_KIND_SD_CARD); //SD card
//★        //優先度4
//★        mOutputMediaList.add(LogdogConstants.OUTPUT_KIND_UFS); //UFS
            //優先度5
            mOutputMediaList.add(LogdogConstants.OUTPUT_KIND_STANDARD); //Standard
    }

    // -------------------------------------------------------------------------
    /*!
        次の実行出力先メディア取得
        @param          outputmedia    現在の実行出力先メディア
        @return         次の実行出力先メディア
        @note           次の実行出力先メディアがない場合、戻り値として「-1」を返す
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private int getNextOutputMedia(int outputmedia) {
        int ret = ComDefine.COM_LOG_OUTPUT_MEDIA_INVALID; //戻り値

        PROCESSEND: {
            for (int i = 0; i < mOutputMediaList.size(); i++) {
                if (outputmedia == mOutputMediaList.get(i)) {
                    //現在の実行出力先メディアと一致
                    if ((i + 1) >= mOutputMediaList.size()) { //件数チェック
                        //次のインデックスが件数を超えている
                        ret = ComDefine.COM_LOG_OUTPUT_MEDIA_INVALID; //無効値
                    } else {
                        //次の実行出力先メディアを取得
                        ret = mOutputMediaList.get(i + 1);
                    }
                    break PROCESSEND; //処理終了
                }
            }
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        最初の実行出力先メディア取得
        @param          -
        @return         最初の実行出力先メディア
        @note           実行出力先メディアがない場合、戻り値として「-1」を返す
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期値の明示化
    private int getFirstOutputMedia() {
        int ret = ComDefine.COM_LOG_OUTPUT_MEDIA_INVALID; //戻り値

        if (mOutputMediaList.size() <= 0) {
            //0件以下
            ret = ComDefine.COM_LOG_OUTPUT_MEDIA_INVALID; //無効値
        } else {
            //1件以上存在するので、最初の実行出力先メディアを戻り値に設定
            ret = mOutputMediaList.get(0);
        }

        return ret;
    }
}
