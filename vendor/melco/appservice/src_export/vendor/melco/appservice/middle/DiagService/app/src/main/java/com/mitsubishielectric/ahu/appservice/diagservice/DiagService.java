/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
//import android.os.RemoteCallbackList;
import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubCpu;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.diagservice.diagsystem.UserInterface;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
//import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

@SuppressWarnings({"WeakerAccess", "RedundantThrows"})
public class DiagService extends Service {
    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    private final UserInterface mUserInterface = UserInterface.getInstance();

    /*
    public void onCreate() {
        mUserInterface.onCreate();
    }
    */

    @Override
    public void onDestroy() {
        mUserInterface.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        //return mStub;
        return null;
    }

    @Override
    public void onCreate() {
        startUserInterface();
    }

    @SuppressWarnings("EmptyMethod")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    // Intent でLocation
    private void startUserInterface() {
        Intent intent = new Intent(DiagService.this, UserInterface.class);
        startService(intent);
    }

    /*
     * This function is used for debugging on PC of DiagService.
     * Do not use this source code in other purposes.
    private final IDiagService.Stub mStub = new IDiagService.Stub() {
        @SuppressWarnings("Convert2Diamond")
        private final RemoteCallbackList<IDiagCallback> mCallbacks = new RemoteCallbackList<IDiagCallback>();

        //@SuppressWarnings("RedundantThrows")        //将来拡張用
        //@Override
        //public void basicTypes(
        //        int anInt, long aLong, boolean aBoolean, float aFloat, double aDouble, String aString)
        //        throws RemoteException {
        //}

        @SuppressWarnings("RedundantThrows")        //将来拡張用
        @Override
        public void registerCallback(IDiagCallback callback) {
            mCallbacks.register(callback);
        }

        @SuppressWarnings("RedundantThrows")        //将来拡張用
        @Override
        public void unregisterCallback(IDiagCallback callback) throws RemoteException {
            mCallbacks.unregister(callback);
        }

        @SuppressWarnings("RedundantThrows")        //将来拡張用
        @Override
        public void sendDiagCmdTest() throws RemoteException {
            //擬似Diagコマンド送信
            sendDiagCmd();

            //送信完了コールバック
            int num = mCallbacks.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    mCallbacks.getBroadcastItem(i).sendResult();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }

            //Broadcast終了
            mCallbacks.finishBroadcast();
        }

        @SuppressWarnings("RedundantThrows")        //将来拡張用
        @Override
        public void sendEventTest(int kind) throws RemoteException {
            //擬似Event送信
            sendEvent(kind);

        }
    };
    */

    /**
     * Diagコマンド送信(テスト)用.
     * This function is used for debugging on PC of DiagService.
     * Do not use this source code in other purposes.
     *
     * @see            "-"
     */
    @SuppressWarnings("unused")
    public void sendDiagCmd() {
        //activity_main.xml
        //"SEND CMD"ボタン押下時処理
        //Diagコマンド単発送信テスト用

        //Diagコマンド送信
        if (ComDefine.COM_DIAG_DEBUG_PC) {
            //Diagコマンドテスト
            //要求シーケンス開始
            test_DiagCmd_DammyTester();
            //test_DiagCmd_DammyTester2();
        }
    }

    /**
     * Event送信(テスト)用.
     * This function is used for debugging on PC of DiagService.
     * Do not use this source code in other purposes.
     *
     * @see            "-"
     */
    @SuppressWarnings("unused")
    public void sendEvent(int kind) {
        //ComUtil.outputDebug("sendEvent[" + kind + "]");
        ComponentName componentName = new ComponentName("","");

        //Diagコマンド送信
        if (ComDefine.COM_DIAG_DEBUG_PC) {
            switch (kind) {
                case 0:
                    //activity_main.xml
                    //"SEND EVENT1"ボタン押下時処理
                    //起動時手続き処理(起動シーケンス)
                    //※起動シーケンス変更時以外、変更不可

                    //Event送信テスト
                    IBinder binder = new Binder();
                    ExtSrvManager.setBinder(binder);
                    ExtSrvManager.getInstance().addService(Const.VEHICLE_POWER_SERVICE, binder);
                    mUserInterface.mExtendedServiceManagerConnection.onServiceConnected(componentName,binder);
                    try {
                        mUserInterface.mVehiclePowerServiceListener.onAppStart();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    mUserInterface.mRadioSyncConnection.onServiceConnected(componentName,binder);
                    mUserInterface.mMediaSyncConnection.onServiceConnected(componentName,binder);
                    mUserInterface.mPhoneServiceConnection.onServiceConnected(componentName,binder);
                    mUserInterface.mDeviceManagerServiceConnection.onServiceConnected(componentName,binder);
                    mUserInterface.mSxmServiceConnection.onServiceConnected(componentName, binder);

                    try {
                        mUserInterface.mRadioConnectionCallback.onRadioConnected();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    //mUserInterface.mEcuCertDiagMgr.onServiceConnected(componentName,binder);
                    break;
                case 1:
                    //activity_main.xml
                    //"SEND EVENT2"ボタン押下時処理
                    //終了シーケンス
                    //※終了シーケンス変更時以外、変更不可

                    //Event送信テスト
                    try {
                        mUserInterface.mVehiclePowerServiceListener.onAppStop();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    //mUserInterface.mEcuCertDiagMgr.onServiceDisconnected(componentName);
                    break;
                case 2:
                    //activity_main.xml
                    //"SEND EVENT3"ボタン押下時処理
                    //再開シーケンス
                    //※再開シーケンス変更時以外、変更不可

                    //Event送信テスト
                    try {
                        mUserInterface.mVehiclePowerServiceListener.onAppResume();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    break;
                case 3:
                    //activity_main.xml
                    //"SEND EVENT4"ボタン押下時処理
                    //再開シーケンス
                    //※再開シーケンス変更時以外、変更不可

                    //Event送信テスト
                    try {
                        mUserInterface.mVehiclePowerServiceListener.onAppRestart();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                    break;
                case 4:
                    //activity_main.xml
                    //"SEND EVENT5"ボタン押下時処理
                    //自由に変更して使用可

                    //Event送信テスト
                    sendDiagCmdTest2();

                    //ECU情報テスト用
                    //test_EcuNumber_DammyVcpu();

                    break;
                case 5:
                    //activity_main.xml
                    //"SEND EVENT6"ボタン押下時処理
                    //自由に変更して使用可

                    //sendDiagCmdTest1();

                    //CPU間データ補正(PROXI DATA)テスト用
                    //test_Proxy_DammyVcpu();
                    
                    //int ptn = 2;
                    //testSsnFileWrite(ptn);

                    break;
                default:
                    break;
            }
        }
    }

    /**
     * This function is used for debugging on PC of DiagService.
     * Do not use this source code in other purposes.
     *
     * @see            "-"
     */
    @SuppressWarnings({"UnusedAssignment", "unused"})
    private void test_onNmeaMessage() {
        String message;
        long timestamp;

        //初期化
        message = "";
        timestamp = 0;

        //設定
        message = "$GPGSA,A,3,29,26,05,10,02,27,08,15,,,,,1.8,1.0,1.5*3E";
        timestamp = System.currentTimeMillis();

        mUserInterface.internalOnNmeaMessage(message, timestamp);
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド テストコード(ダミーTester)
       This function is used for debugging on PC of DiagService.
       Do not use this source code in other purposes.
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("unused")
    private void test_DiagCmd_DammyTester() {
        List<Byte>    dataList    = new ArrayList<>();
        int            i            =    0;

        /*
        //■221234コマンド(Readコマンドサンプル)
        //DiagID
        mDataList.add((byte)0x22);
        mDataList.add((byte)0x12);
        mDataList.add((byte)0x34);

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();

        //■2E1234コマンド(Writeコマンドサンプル)
        //DiagID
        mDataList.add((byte)0x2E);
        mDataList.add((byte)0x12);
        mDataList.add((byte)0x34);

        //付加データ
        mDataList.add((byte)0xD1);
        mDataList.add((byte)0xD2);

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();
        */

        //複数電文確認用データ
        /*
        //単電文限界値確認
        //0Byte
        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();

        //1Byte        (flagSeqno:終端(0x7F)のみ)
        mDataList.add((byte)0x01);

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();

        //247Byte    (flagSeqno:終端(0x7F)のみ)
        for (i = 0; i<247; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();

        //248Byte    (flagSeqno:初回(0x01) + 終端(0xFF))
        for (i = 0; i<248; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();
        */

        //複数電文限界値確認
        /*
        //1電文(flagSeqno:終端(0x7F)のみ)
        for (i = 0; i<247*1; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();
        */

        //DiagID
        /*
        dataList.add((byte)0x31);
        dataList.add((byte)0x03);
        dataList.add((byte)0x03);
        dataList.add((byte)0x21);
        */
        /*
        dataList.add((byte)0x2F);
        dataList.add((byte)0x50);
        dataList.add((byte)0x0D);
        dataList.add((byte)0x03);
        dataList.add((byte)0x03);
        */
        dataList.add((byte)0x31);
        dataList.add((byte)0x03);
        dataList.add((byte)0x03);
        dataList.add((byte)0x21);

        //2電文(flagSeqno:初回(0x01)+終端(0xFF))
        //for (i = 0; i<247*2; i++) {
        //for (i = 0; i<11; i++) {
        //    dataList.add((byte)(i+1));
        //}

        test_DiagCmd_DammyVcpu(dataList);
        dataList.clear();

        /*
      //3電文(flagSeqno:初回(0x01)+中間(0x82)+終端(0xFF))
        for (i = 0; i<247*3; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();
        */

        /*
        //Seqnoループ確認
        //247*100回Byte        flagSeqno:99回(0x80+0x63=0xE3) + 終端(0xFF)    ※ループなし
        for (i = 0; i<247*100; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();

        //247*101回Byte        flagSeqno:100回(0x80+0x64=0xE4) + 終端(0xFF)    ※ループなし
        for (i = 0; i<247*101; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();

        //247*102回Byte        flagSeqno:100回(0x80+0x64=0xE4) + 戻って1回(0x80+0x01=0x81) + 終端(0xFF)
        for (i = 0; i<247*102; i++) {
            mDataList.add((byte)(i+1));
        }

        test_DiagCmd_DammyVcpu(mDataList);
        mDataList.clear();
        */
        /*
        //Session
        //mDataList.add((byte) 0x01);        //Default Session
        //mDataList.add((byte) 0x02);        //Programming Session
        //mDataList.add((byte) 0x03);        //Extended Session
        mDataList.add((byte) 0x40);        //VehicleManufacturerEndOfLine Session (FCA R1 Low specification)


        NSubCpuCmdEvent    ev             =    new NSubCpuCmdEvent();        //SubCpuイベント

        ev.mCmdId    =    ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ;
        ev.mSize        =    0;
        Arrays.fill(ev.mBuff, (byte)0x00);

        for(i = 0; i < mDataList.mSize(); i++){
            ev.mBuff[i] = mDataList.get(i);
            ev.mSize++;
        }
        //イベント配信
        m_UserInterface.onSubCpuCmdEvent(ev);
        */
    }

    // -------------------------------------------------------------------------
    /*!
    Diagコマンド テストコード(ダミーTester)
    This function is used for debugging on PC of DiagService.
    Do not use this source code in other purposes.
    @param            -
    @return            -
    @note            -
    @history        Date            Name            Note
                    2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_DiagCmd_DammyTester2() {
        List<Byte>        dataList    = new ArrayList<>();
        int                i            =    0;
        CpuCommand        ev            =    new CpuCommand();

        int                testCase        =    (0x00000000);  //試験項目(Diagコマンド:コマンドID,その他:0xEExxxxxx)
        int                testPattern    =    (0x00000000);  //試験パターン

        switch (testCase) {
            //■Session
            case (0xEE000000):
                switch (testPattern) {
                    case (0x00000001):        //0x01 Default Session
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ & 0xFF;
                        ev.data      =     new byte[1];
                        Arrays.fill(ev.data, (byte)0x00);

                        //Default Session
                        ev.data[0]    =    (byte)0x01;

                        mUserInterface.internalOnReceiveCmd(ev);
                        try {
                            mUserInterface.mRadioCallBack.onModeEnd(0);
                            //mUserInterface.mRadioCallBack.onModeEnd(-1);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000002):     //0x02 Programming Session   ※未サポート
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ & 0xFF;
                        ev.data      =     new byte[1];
                        Arrays.fill(ev.data, (byte)0x00);

                        //Programming Session
                        ev.data[0]    =    (byte)0x02;

                        mUserInterface.internalOnReceiveCmd(ev);

                        break;

                    case (0x00000003):        //0x03 Extended Session
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ & 0xFF;
                        ev.data      =     new byte[1];
                        Arrays.fill(ev.data, (byte)0x00);

                        // Extended Session
                        ev.data[0]    =    (byte)0x03;

                        mUserInterface.internalOnReceiveCmd(ev);
                        try {
                            mUserInterface.mRadioCallBack.onModeStart(0);
                            //mUserInterface.mRadioCallBack.onModeStart(-1);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }

                        break;

                    case (0x00000004):     //0x40 VehicleManufacturerEndOfLine Session (FCA R1 Low specification)
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ & 0xFF;
                        ev.data      =     new byte[1];
                        Arrays.fill(ev.data, (byte)0x00);

                        //VehicleManufacturerEndOfLine Session (FCA R1 Low specification)
                        ev.data[0]    =    (byte)0x40;

                        mUserInterface.internalOnReceiveCmd(ev);
                        try {
                            mUserInterface.mRadioCallBack.onModeStart(0);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }

                        break;

                    default:
                        break;
                }

                break;

            //■INTERACTION status notification(0x8580)
            case (0xEE000001):
                switch (testPattern) {
                    case (0x00000001):        //0x02 Ignition_Off
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION & 0xFF;
                        ev.data      =     new byte[22];
                        Arrays.fill(ev.data, (byte)0x00);

                        //Ignition_Off
                        ev.data[1]    =    (byte)0x02;

                        mUserInterface.internalOnReceiveCmd(ev);

                        break;

                    case (0x00000002):     //0x0A Ignition_Pre_Off
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION & 0xFF;
                        ev.data      =     new byte[22];
                        Arrays.fill(ev.data, (byte)0x00);

                        //Ignition_Pre_Off
                        ev.data[1]    =    (byte)0x0A;

                        mUserInterface.internalOnReceiveCmd(ev);

                        break;

                    case (0x00000003):        //0x0F SNA
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION & 0xFF;
                        ev.data      =     new byte[22];
                        Arrays.fill(ev.data, (byte)0x00);

                        //SNA
                        ev.data[1]    =    (byte)0x0F;

                        mUserInterface.internalOnReceiveCmd(ev);

                        break;

                    case (0x000000FF):        //0xFF
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION & 0xFF;
                        ev.data      =     new byte[22];
                        Arrays.fill(ev.data, (byte)0x00);

                        ev.data[1]    =    (byte)0xFF;

                        mUserInterface.internalOnReceiveCmd(ev);

                        break;

                    case (0xEE000001):        //付加データレングスNG
                        //イベント配信
                        ev.cmd        =    (ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION >> 8) & 0xFF;
                        ev.subCmd    =    ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION & 0xFF;
                        ev.data      =     new byte[23];
                        Arrays.fill(ev.data, (byte)0x00);

                        mUserInterface.internalOnReceiveCmd(ev);

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22280D
            case (0x22280D):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E280D
            case (0x2E280D):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ
                        dataList.add((byte)0x00);        //Market Selection Configuration

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ
                        dataList.add((byte)0x01);        //Market Selection Configuration
                        dataList.add((byte)0x02);        //Market Selection Configuration

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22280E
            case (0x22280E):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E280E
            case (0x2E280E):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x00);        //Splash Screen

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x01);        //Splash Screen

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x89);        //Splash Screen

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0xFF);        //Splash Screen

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x00);        //Splash Screen
                        dataList.add((byte)0x01);        //Splash Screen

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222952
            case (0x222952):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x52);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x52);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E2023
            case (0x2E2023):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 255; i++) {        //PROXI Data(255Byte) ALL 0x00
                            dataList.add((byte)(0x00));
                        }

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 255; i++) {        //PROXI Data(255Byte) ALL 0xFF
                            dataList.add((byte)(0xFF));
                        }

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 255; i++) {        //PROXI Data(255Byte) 0x01～0xFF(255)
                            dataList.add((byte)(i + 1));
                        }

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 256; i++) {        //PROXI Data(255Byte) ALL 0x00
                            dataList.add((byte)(0x00));
                        }

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222829
            case (0x222829):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E2829
            case (0x2E2829):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x00);                //All Not Allowed(0)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x01);        //[:0] Compass on the bus messaging Authorization:Allowed(1)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x02);        //[:1] GPS on the Bus messaging Authorization:Allowed(1)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x03);                //All Allowed(1)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;


                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222921
            case (0x222921):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x21);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x21);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222922
            case (0x222922):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x22);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x22);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222812
            case (0x222812):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x221803
            case (0x221803):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        //List<DiagAmSignalQuality> qualitys = new ArrayList<DiagAmSignalQuality>();
                        //DiagAmSignalQuality data = new DiagAmSignalQuality();
                        List<DiagFmSignalQuality> qualitys = new ArrayList<DiagFmSignalQuality>();
                        DiagFmSignalQuality data = new DiagFmSignalQuality();

                        data.setLevel(120);
                        qualitys.add(data);
                        try {
                            //mUserInterface.mRadioDeviceCallBack.onSignalQualityAm(1,qualitys);
                            mUserInterface.mRadioDeviceCallBack.onSignalQualityFm(1,qualitys);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x221806
            case (0x221806):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x06);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        StationInfoForDiag station = new StationInfoForDiag();
                        station.setFrequency(0x3BFFC4);
                        //station.setFrequency(0x3C0028);
                        //station.setFrequency(0x9999);
                        //station.setFrequency(0x10000);
                        try {
                            mUserInterface.mRadioDeviceCallBack.onCurrentStation(1,station);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x06);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22500A
            case (0x22500A):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        //mUserInterface.mAudioCallBack.onResponse(new Throwable(), 1);

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222900
            case (0x222900):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        List<DiagHistoricalData> times = new ArrayList<DiagHistoricalData>();
                        times.add(new DiagHistoricalData(0, 0x1234));
                        times.add(new DiagHistoricalData(1, 0x5678));
                        times.add(new DiagHistoricalData(2, 0x9ABC));
                        //times.add(new DiagHistoricalData(0, 0xFFFE));
                        //times.add(new DiagHistoricalData(1, 0xFFFF));
                        //times.add(new DiagHistoricalData(2, 0x10000));
                        try {
                            mUserInterface.mRadioDeviceCallBack.onRadioHistoricalData(1, times);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x225009
            case (0x225009):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        //mUserInterface.mAudioCallBack.onResponse(new Throwable(), 0xFF);
                        StationInfoForDiag station = new StationInfoForDiag();
                        station.setFrequency(0xCD);
                        try {
                            mUserInterface.mRadioDeviceCallBack.onCurrentStation(1, station);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500803
            case (0x2F500803):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Not Set

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                    //[0x01] Set

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x02);                    //未使用([0x02])

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500800
            case (0x2F500800):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500903
            case (0x2F500903):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);            //0 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        //mUserInterface.mAudioCallBack.onResponse(new Throwable(), 0xFF);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    //RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);            //1 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCD);            //205 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCE);            //未使用(206 step)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;


            //■DiagCmd:0x2F500900
            case (0x2F500900):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);
                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();
                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500A00
            case (0x2F500A00):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500E03
            case (0x2F500E03):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Not Set

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                    //[0x01] Set

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x02);                    //未使用([0x02])

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500E00
            case (0x2F500E00):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);
                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501003
            case (0x2F501003):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);            //0 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        mUserInterface.mAudioCallBack.onResponse(new Throwable(), 15);
                        //mUserInterface.mAudioCallBack.onResponse(new Throwable(), 0xFF);
                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    //RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);            //1 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCD);            //205 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCE);            //未使用(206 step)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);            //0 step
                        dataList.add((byte)0x00);            //0 step

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501000
            case (0x2F501000):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222903
            case (0x222903):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222905
            case (0x222905):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x05);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x05);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222953
            case (0x222953):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x53);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x53);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222A00
            case (0x222A00):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x2A);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x2A);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222902
            case (0x222902):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x02);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x02);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222901
            case (0x222901):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x01);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x01);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500A03
            case (0x2F500A03):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Internet Radio (not available)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                    //[0x01] AM

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        try {
                            mUserInterface.mRadioCallBack.onDiagRequestResult(
                                    RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS,
                                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;
                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x0E);                    //[0x0E] USB 2 (USB Media HUB Connection 2)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x0F);                    //未使用(0x0F)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Internet Radio (not available)
                        dataList.add((byte)0x00);                    //[0x00] Internet Radio (not available)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22283F
            case (0x22283F):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E283F
            case (0x2E283F):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x00);            //0%

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x01);            //1%

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x64);            //100%

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x65);            //未使用(101%)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F510003
            case (0x2F510003):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                //未使用(0x00)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                //[0x01] Rear Camera Video Input

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;


                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                //未使用(0x00)
                        dataList.add((byte)0x00);                //未使用(0x00)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F510000
            case (0x2F510000):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();
                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010312
            case (0x31010312):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);        //未使用(0x00)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x01);        //[0x01] Aux In audio 1-Audio Test

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x04);        //[0x04] Rear Camera-Video Test

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x05);        //未使用(0x05)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;


                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);        //未使用(0x00)
                        dataList.add((byte)0x00);        //未使用(0x00)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31020312
            case (0x31020312):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030312
            case (0x31030312):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500D03
            case (0x2F500D03):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);        //[0x00] Buzzer Off

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);        //[0x01] 200 Hz Radio Controlled Speaker Switching

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x2B);        //[0x2B] Pink noise Tool Controlled

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x2C);        //未使用(0x2C)

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);        //[0x00] Buzzer Off
                        dataList.add((byte)0x00);        //[0x00] Buzzer Off

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500D00
            case (0x2F500D00):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010302
            case (0x31010302):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x02);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x02);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();
                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010321
            case (0x31010321):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030321
            case (0x31030321):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F180
            case (0x22F180):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x80);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x80);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F181
            case (0x22F181):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x81);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x81);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F182
            case (0x22F182):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x82);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x82);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F194
            case (0x22F194):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x94);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x94);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F195
            case (0x22F195):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x95);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x95);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F1A0
            case (0x22F1A0):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0xa0);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0xa0);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22FF01
            case (0x2222FF01):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x01);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x01);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22FF02
            case (0x22FF02):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x02);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x02);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010303
            case (0x31010303):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x225008
            case (0x225008):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;


            //■DiagCmd:0x2F501100
            case (0x2F501100):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);
                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();
                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222840
            case (0x222840):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x40);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x40);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222841
            case (0x222841):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x41);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x41);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222842
            case (0x222842):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x42);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x42);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222843
            case (0x222843):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x43);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x43);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222844
            case (0x222844):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x44);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x44);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222846
            case (0x222846):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x46);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x46);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222847
            case (0x222847):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x47);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x47);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222848
            case (0x222848):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x48);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x48);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010309
            case (0x31010309):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030309
            case (0x31030309):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010307
            case (0x31010307):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030307
            case (0x31030307):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500C03
            case (0x2F500C03):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22500C
            case (0x22500C):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222951
            case (0x222951):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x51);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x51);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31020307
            case (0x31020307):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31020309
            case (0x31020309):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22FFA0
            case (0x22FFA0):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2EFFA0
            case (0x2EFFA0):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010301
            case (0x31010301):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x01);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x01);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500C00
            case (0x2F500C00):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F188
            case (0x22f188):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x88);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xf1);
                        dataList.add((byte)0x88);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x111F
            case (0x111f):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x1f);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x1f);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222975
            case (0x222975):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x75);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x75);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222965
            case (0x222965):
                switch (testPattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x65);

                        //付加データ

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x65);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        test_DiagCmd_DammyVcpu(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            default:
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド テストコード(ダミーV-CPU)
        This function is used for debugging on PC of DiagService.
        Do not use this source code in other purposes.
        @param            mDataList        Diagコマンドデータ
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("UnusedAssignment")
    private void test_DiagCmd_DammyVcpu(List<Byte> dataList) {
        CpuCommand ev               =   new CpuCommand();
        //NSubCpuCmdEvent    ev             =    new NSubCpuCmdEvent();        //SubCpuイベント
        int                j            =    0;                            //ループカウンタ
        int                flagSeq    =    0x00;                        //Flag & Sequence No
        int                dataSize    =    0;                            //データサイズ
        byte[]    tmpBuff = new byte[248];                               //バッファテンポラリ領域

        //--------------------------------
        // Diag要求(0xD281)
        //--------------------------------
        //イベント初期化
        //ev.mCmdId    =    ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ;
        ev.cmd      =    0xd2;
        ev.subCmd      =    0x01;
        //ev.mSize        =    0;
        //Arrays.fill(ev.mData, (byte)0x00);
        Arrays.fill(tmpBuff, (byte)0x00);
        int tmpSize = 0;                                        //バッファテンポラリ領域設定サイズ

        //電文数算出
        int                cmdNum    =    0;                            //電文数
        cmdNum = dataList.size() / (ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX);
        if ((dataList.size() % (ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX)) != 0) {    //余りがある場合
            //1電文追加
            cmdNum++;
        }

        int                i            =    0;                            //ループカウンタ
        for (i = 0; i < cmdNum; i++) {    //電文数ループ
            //初期化
            flagSeq    =    0x00;
            dataSize    =    0;
            //ev.mSize        =    0;
            //Arrays.fill(ev.mData, (byte)0x00);
            Arrays.fill(tmpBuff, (byte)0x00);
            tmpSize = 0;

            //Flag設定(bit7設定)
            if (i == 0) {    //初回電文
                //0固定設定
                flagSeq    &=     ComSubCpu.SC_CMD_DIAG_FLG_FIRSTMSG;
            } else {            //その他電文
                //1固定設定
                flagSeq    |=    ComSubCpu.SC_CMD_DIAG_FLG_OTHERMSG;
            }

            //Sequence No設定(bit6～bit0設定)
            if (i == (cmdNum - 1)) {        //最終電文
                //7F固定設定
                flagSeq    |=    ComSubCpu.SC_CMD_DIAG_SEQ_SEND_FINISH;
            } else {                            //その他電文
                //1～100(0x64)までサイクリックで設定
                //(開始No(1)に最大No(100)で割った余りを足したNoを設定)
                flagSeq    |=    (ComSubCpu.SC_CMD_DIAG_SEQ_START_NO + (i % ComSubCpu.SC_CMD_DIAG_SEQ_MAX_NO));
            }

            //ev.mData[0] = (byte)flag_seq;
            //ev.mSize++;
            tmpBuff[0] = (byte)flagSeq;
            tmpSize++;

            //データ数算出
            if (i == (cmdNum - 1)) {    //最終電文
                if ((dataList.size() % (ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX)) != 0) {        //余りあり
                    dataSize = (dataList.size() % (ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX));    //余りデータ分を設定
                } else {                                                                        //余りなし
                    dataSize = ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX;            //最大サイズを設定
                }
            } else {                        //その他電文
                dataSize = ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX;                //最大サイズを設定
            }

            //データ設定
            for (j = 0; j < dataSize; j++) {        //データ数ループ
                //ev.mData[ComSubCpu.SC_CMD_DIAG_FLGSEQ_SIZE + j]
                // = mDataList.get(i*(ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX)+j);
                //ev.mSize++;
                tmpBuff[ComSubCpu.SC_CMD_DIAG_FLGSEQ_SIZE + j]
                        = dataList.get(i * (ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX) + j);
                tmpSize++;
            }

            //イベントへ設定
            ev.data = new byte[tmpSize];
            ev.data = Arrays.copyOf(tmpBuff, tmpSize);
            //タイムアウト確認用
            //if ( i != (cmd_num-1) ) {    //最終電文は通知しない
            //イベント配信
            mUserInterface.internalOnReceiveCmd(ev);
            //M_DIAG_SERVICE.onSubCpuCmdEvent(ev);
            //m_UserInterface.onSubCpuCmdEvent(ev);
            //}
        }

    }

    // -------------------------------------------------------------------------
    /*!
        Sessionコマンド テストコード(ダミーTester)
        This function is used for debugging on PC of DiagService.
        Do not use this source code in other purposes.
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    @SuppressWarnings("unused")
    private void test_SessionCmd_DammyTester() {
        List<Byte>    dataList    = new ArrayList<>();

        //Session
        dataList.add((byte) 0x01);        //Default Session
        //dataList.add((byte) 0x02);        //Programming Session
        //dataList.add((byte) 0x03);        //Extended Session
        //dataList.add((byte) 0x40);        //VehicleManufacturerEndOfLine Session (FCA R1 Low specification)

        test_SessionCmd_DammyVcpu(dataList);
        dataList.clear();

    }

    // -------------------------------------------------------------------------
    /*!
        Sessionコマンド テストコード(ダミーV-CPU)
        This function is used for debugging on PC of DiagService.
        Do not use this source code in other purposes.
        @param            mDataList        Diagコマンドデータ
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("UnusedAssignment")
    private void test_SessionCmd_DammyVcpu(List<Byte> dataList) {
        CpuCommand ev = new CpuCommand();
        byte[] tmpBuff = new byte[248]; //バッファテンポラリ領域

        //--------------------------------
        // Diag要求(0xD204)
        //--------------------------------
        //イベント初期化
        ev.cmd = 0xd2;
        ev.subCmd = 0x04;
        Arrays.fill(tmpBuff, (byte)0x00);
        int tmpSize = 0;                                        //バッファテンポラリ領域設定サイズ

        tmpBuff[0] = dataList.get(0);
        tmpSize++;

        //イベントへ設定
        ev.data = new byte[tmpSize];
        ev.data = Arrays.copyOf(tmpBuff, tmpSize);
        //イベント配信
        mUserInterface.internalOnReceiveCmd(ev);
    }

    /*-----------------------------------------------*/
    private Timer mSendIntervalTimer = null;    //Diagコマンド送信間隔タイマー
    private final int mIntervalTime = ComDefine.COM_DIAG_TIME_5S;   //タイマー間隔
    private int mCmdKind = 0;   //コマンド種別

    //Diagコマンドテスト(連続送信)＠Screen Test Pattern
    @SuppressWarnings("unused")
    private void sendDiagCmdTest1() {
        ComUtil.outputDebug("Test Start");

        //コマンド種別初期化
        mCmdKind = 0;

        //タイマー停止
        initSendIntervalTimer();

        //タイマー生成
        mSendIntervalTimer = new Timer();
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //Screen Test Pattern表示タイマタイムアウトタスク
        mSendIntervalTimer.schedule(timeOutTask, mIntervalTime);
    }

    //Diagコマンドテスト(連続送信)＠Touch Screen Test
    private void sendDiagCmdTest2() {
        ComUtil.outputDebug("Test Start");

        //コマンド種別初期化
        mCmdKind = 0;

        //タイマー停止
        initSendIntervalTimer();

        //タイマー生成
        mSendIntervalTimer = new Timer();
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //タッチスクリーンテスト表示タイマタイムアウトタスク
        mSendIntervalTimer.schedule(timeOutTask, mIntervalTime);
    }

    //Diagコマンドテスト(連続送信)＠Disable User Inputs
    //Screen Test Pattern->Disable User Inputs->Disable User Inputs->Screen Test Pattern
    @SuppressWarnings("unused")
    private void sendDiagCmdTest3() {
        ComUtil.outputDebug("Test Start");

        //コマンド種別初期化
        mCmdKind = 0;

        //タイマー停止
        initSendIntervalTimer();

        //タイマー生成
        mSendIntervalTimer = new Timer();
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //Disable User Inputs表示タイマタイムアウトタスク
        mSendIntervalTimer.schedule(timeOutTask, mIntervalTime);
    }

    //Diagコマンドテスト(連続送信)＠Disable User Inputs
    //Touch Screen Test->Disable User Inputs->Disable User Inputs->Touch Screen Test
    @SuppressWarnings("unused")
    private void sendDiagCmdTest4() {
        ComUtil.outputDebug("Test Start");

        //コマンド種別初期化
        mCmdKind = 0;

        //タイマー停止
        initSendIntervalTimer();

        //タイマー生成
        mSendIntervalTimer = new Timer();
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_4); //Disable User Inputs表示タイマタイムアウトタスク
        mSendIntervalTimer.schedule(timeOutTask, mIntervalTime);
    }

    //Diagコマンドテスト(連続送信)＠SessionRequest(DefaultSession)
    //Screen Test Pattern->SessionRequest->Touch Screen Test->SessionRequest
    @SuppressWarnings("unused")
    private void sendDiagCmdTest5() {
        ComUtil.outputDebug("Test Start");

        //コマンド種別初期化
        mCmdKind = 0;

        //タイマー停止
        initSendIntervalTimer();

        //タイマー生成
        mSendIntervalTimer = new Timer();
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_5); //SessionTestタイマタイムアウトタスク
        mSendIntervalTimer.schedule(timeOutTask, mIntervalTime);
    }

    //Diagコマンド送信間隔タイマー停止
    private void initSendIntervalTimer() {
        if (mSendIntervalTimer != null) {
            mSendIntervalTimer.cancel();
            mSendIntervalTimer = null;
        }
    }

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
            ComUtil.outputDebug("TIMEOUT SegNo:" + mTimerSeqNo);

            switch (mTimerSeqNo) {
                case ComDefine.COM_DIAG_TIMER_SEQNO_1:  //Diagコマンド送信間隔タイマータイムアウト
                    //Diagコマンド送信
                    sendDiagCmdEx1();

                    //タイマー再開
                    TimerOutTask timeOutTask1
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //Screen Test Pattern表示タイマタイムアウトタスク
                    mSendIntervalTimer.schedule(timeOutTask1, mIntervalTime);
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_2:
                    //終わり判定
                    if (mCmdKind == 0xFF) {
                        //タイマを再開させず処理抜けて終了
                        break;
                    }

                    //Diagコマンド送信
                    sendDiagCmdEx2();

                    //タイマー再開
                    TimerOutTask timeOutTask2
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //タッチスクリーンテスト表示タイマタイムアウトタスク
                    mSendIntervalTimer.schedule(timeOutTask2, mIntervalTime);
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_3:
                    //終わり判定
                    if (mCmdKind == 0xFF) {
                        //タイマを再開させず処理抜けて終了
                        break;
                    }

                    //Diagコマンド送信
                    sendDiagCmdEx3();

                    //タイマー再開
                    TimerOutTask timeOutTask3
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //Disable User Inputs表示タイマタイムアウトタスク
                    mSendIntervalTimer.schedule(timeOutTask3, mIntervalTime);
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_4:
                    //終わり判定
                    if (mCmdKind == 0xFF) {
                        //タイマを再開させず処理抜けて終了
                        break;
                    }

                    //Diagコマンド送信
                    sendDiagCmdEx4();

                    //タイマー再開
                    TimerOutTask timeOutTask4
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_4); //Disable User Inputs表示タイマタイムアウトタスク
                    mSendIntervalTimer.schedule(timeOutTask4, mIntervalTime);
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_5:
                    //終わり判定
                    if (mCmdKind == 0xFF) {
                        //タイマを再開させず処理抜けて終了
                        break;
                    }

                    //Diagコマンド送信
                    sendDiagCmdEx5();

                    //タイマー再開
                    TimerOutTask timeOutTask5
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_5); //SessionTest表示タイマタイムアウトタスク
                    mSendIntervalTimer.schedule(timeOutTask5, mIntervalTime);
                    break;
                default:    //上記以外
                    break;
            }
        }
    }

    private void sendDiagCmdEx1() {
        List<Byte> dataList = new ArrayList<>();

        //初期化
        dataList.clear();

        switch (mCmdKind) {
            case 0:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 1:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x00);   //[0x00] Not Valid

                mCmdKind++; //次のコマンドへ
                break;
            case 2:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 3:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x01);   //[0x01] White Raster

                mCmdKind++; //次のコマンドへ
                break;
            case 4:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 5:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);   //[0x02] Black Raster

                mCmdKind++; //次のコマンドへ
                break;
            case 6:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 7:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);   //[0x03] Ten Steps

                mCmdKind++; //次のコマンドへ
                break;
            case 8:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 9:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x04);   //[0x04] Y-Ramp

                mCmdKind++; //次のコマンドへ
                break;
            case 10:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 11:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x05);   //[0x05] One dot Oblique Line Square Line

                mCmdKind++; //次のコマンドへ
                break;
            case 12:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x00);   //[0x00] Not Valid

                mCmdKind++; //次のコマンドへ
                break;
            case 13:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x01);   //[0x01] White Raster

                mCmdKind++; //次のコマンドへ
                break;
            case 14:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);   //[0x02] Black Raster

                mCmdKind++; //次のコマンドへ
                break;
            case 15:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);   //[0x03] Ten Steps

                mCmdKind++; //次のコマンドへ
                break;
            case 16:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x04);   //[0x04] Y-Ramp

                mCmdKind++; //次のコマンドへ
                break;
            case 17:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x05);   //[0x05] One dot Oblique Line Square Line

                mCmdKind++; //次のコマンドへ
                break;
            case 18:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            default:
                mCmdKind = 0; //最初のコマンドへ
                break;
        }
        //送信
        test_DiagCmd_DammyVcpu(dataList);
        //クリア
        dataList.clear();
    }

    private void sendDiagCmdEx2() {
        List<Byte> dataList = new ArrayList<>();

        //初期化
        dataList.clear();

        switch (mCmdKind) {
            case 0:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test<Results>
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 1:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 2:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x00);

                mCmdKind++; //次のコマンドへ
                break;
            case 3:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x00);   //[0x00] Not Valid

                mCmdKind++; //次のコマンドへ
                break;
            case 4:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 5:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x01);   //[0x01] White Raster

                mCmdKind++; //次のコマンドへ
                break;
            case 6:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 7:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);   //[0x02] Black Raster

                mCmdKind++; //次のコマンドへ
                break;
            case 8:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 9:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);   //[0x03] Ten Steps

                mCmdKind++; //次のコマンドへ
                break;
            case 10:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 11:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x04);   //[0x04] Y-Ramp

                mCmdKind++; //次のコマンドへ
                break;
            case 12:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 13:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x05);   //[0x05] One dot Oblique Line Square Line

                mCmdKind++; //次のコマンドへ
                break;
            case 14:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 15:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 16:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test<Results>
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 17:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 18:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test<Results>
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 19:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test<Results>
                dataList.add((byte)0x03);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            default:
                mCmdKind = 0xff; //終わり
                break;
        }
        //送信
        test_DiagCmd_DammyVcpu(dataList);
        //クリア
        dataList.clear();
    }

    private void sendDiagCmdEx3() {
        List<Byte> dataList = new ArrayList<>();

        //初期化
        dataList.clear();

        switch (mCmdKind) {
            case 0:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x05);   //[0x05] One dot Oblique Line Square Line

                mCmdKind++; //次のコマンドへ
                break;
            case 1:
                //コマンドセット
                dataList.add((byte)0x31);
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);

                mCmdKind++; //次のコマンドへ
                break;
            case 2:
                //コマンドセット
                dataList.add((byte)0x31);
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);

                mCmdKind++; //次のコマンドへ
                break;
            case 3:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x04);   //[0x04] Y-Ramp

                mCmdKind++; //次のコマンドへ
                break;
            default:
                mCmdKind = 0xff; //終わり
                break;
        }
        //送信
        test_DiagCmd_DammyVcpu(dataList);
        //クリア
        dataList.clear();
    }

    private void sendDiagCmdEx4() {
        List<Byte> dataList = new ArrayList<>();

        //初期化
        dataList.clear();

        switch (mCmdKind) {
            case 0:
                //コマンドセット
                dataList.add((byte)0x31);
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            case 1:
                //コマンドセット
                dataList.add((byte)0x31);
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);

                mCmdKind++; //次のコマンドへ
                break;
            case 2:
                //コマンドセット
                dataList.add((byte)0x31);
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x02);

                mCmdKind++; //次のコマンドへ
                break;
            case 3:
                //コマンドセット
                dataList.add((byte)0x31);
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                mCmdKind++; //次のコマンドへ
                break;
            default:
                mCmdKind = 0xff; //終わり
                break;
        }
        //送信
        test_DiagCmd_DammyVcpu(dataList);
        //クリア
        dataList.clear();
    }

    private void sendDiagCmdEx5() {
        List<Byte> dataList = new ArrayList<>();

        //初期化
        dataList.clear();

        switch (mCmdKind) {
            case 0:
                //コマンドセット
                dataList.add((byte)0x2F);
                dataList.add((byte)0x50);
                dataList.add((byte)0x0D);
                dataList.add((byte)0x03);
                dataList.add((byte)0x04);   //[0x04] Y-Ramp

                //送信
                test_DiagCmd_DammyVcpu(dataList);
                //クリア
                dataList.clear();

                mCmdKind++; //次のコマンドへ
                break;
            case 1:
                //Sessionコマンド(DefaultSession)
                test_SessionCmd_DammyTester();

                mCmdKind++; //次のコマンドへ
                break;
            case 2:
                //Session応答
                mUserInterface.onModeStart(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);

                mCmdKind++; //次のコマンドへ
                break;
            case 3:
                //コマンドセット
                dataList.add((byte)0x31);   //Touch Screen Test
                dataList.add((byte)0x01);
                dataList.add((byte)0x03);
                dataList.add((byte)0x21);

                //送信
                test_DiagCmd_DammyVcpu(dataList);
                //クリア
                dataList.clear();

                mCmdKind++; //次のコマンドへ
                break;
            case 4:
                //コマンドセット
                //Sessionコマンド(DefaultSession)
                test_SessionCmd_DammyTester();

                mCmdKind++; //次のコマンドへ
                break;
            case 5:
                //Session応答
                mUserInterface.onModeStart(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);

                mCmdKind++; //次のコマンドへ
                break;
            default:
                mCmdKind = 0xff; //終わり
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        CPU間データ補正(ECU情報) テストコード(ダミーV-CPU)
        This function is used for debugging on PC of DiagService.
        Do not use this source code in other purposes.
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        T.Seto
    */
    @SuppressWarnings({"UnusedAssignment", "unused"})
    private void test_EcuNumber_DammyVcpu() {
        CpuCommand  ev          = new CpuCommand();     //送信コマンド
        List<Byte>  dataList    = new ArrayList<>();    //テストデータ(List)
        int         i           = 0;

        //正常
        // ※ボタン押下でCU Number応答(CmdID=D289h)送信
        mCmdKind = 0;

        switch (mCmdKind) {
            case 0:
                //ECU Number応答(CmdID=D289h)(V-CPU→M-CPU(Diag))
                //CmdID
                ev.cmd      =   0xd2;
                ev.subCmd   =   0x89;

                // [付加データ(48Byte)]
                //・Data[0-9]:   ECU Part Number(ASCII character)
                for (i = 0x00; i < 10; i++) {
                    //'1'=0x31  ECU Part Number = "0123456789" 終端NULLなし
                    dataList.add((byte) (i + '0'));
                }
                //・Data[10-20]: ECU spare part number(ASCII character)
                for (i = 0x00; i < 11; i++) {
                    //'A'=65  ECU Part Number = "ABCDEFGHIJK" 終端NULLなし
                    dataList.add((byte) (i + 'A'));
                }
                //・Data[21-35]: ECU Serial Number(ASCII character)
                for (i = 0x00; i < 15; i++) {
                    //'a'=97  ECU Part Number = "abcdefghijklmno" 終端NULLなし
                    dataList.add((byte) (i + 'a'));
                }
                //・Data[36-46]: ECU Hardware Number(ASCII character)
                for (i = 0x00; i < 11; i++) {
                    //'A'=65  ECU Part Number = "ABCDEFGHIJK" 終端NULLなし
                    dataList.add((byte) (i + 'A'));
                }
                //・Data[47]:    ECU Hardware Version(ASCII character)"A" 終端NULLなし
                dataList.add((byte) ('A'));

                //イベント配信
                ev.data = new byte[dataList.size()];
                Arrays.fill(ev.data, (byte) 0x00);
                for (i = 0; i < dataList.size(); i++) {
                    ev.data[i] = dataList.get(i);
                }
                mUserInterface.internalOnReceiveCmd(ev);
                break;
            default:
                break;
        }
    }


    // -------------------------------------------------------------------------
    /*!
        CPU間データ補正(PROXI DATA) テストコード(ダミーV-CPU)
        This function is used for debugging on PC of DiagService.
        Do not use this source code in other purposes.
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        M.Arimasa
    */
    @SuppressWarnings({"UnusedAssignment", "unused"})
    private void test_Proxy_DammyVcpu() {
        CpuCommand  ev          = new CpuCommand();     //送信コマンド
        List<Byte>  dataList    = new ArrayList<>();    //テストデータ(List)
        int         i           = 0;

        //正常
        // ※ボタン押下(2回)でdataNo_0,dataNo_1の順にProxiData取得応答(0xD288)送信
        switch (mCmdKind) {
            case 0: //dataNo_0送信
                //■ProxiData取得応答(0xD288)
                //CmdID
                ev.cmd      =   0xd2;
                ev.subCmd   =   0x88;

                //dataNo(1byte)
                dataList.add((byte) 0x00);

                //ProxiData(1～247byte)
                //247byte(1(0x01)～247(0xF7)
                for (i = 0x01; i <= 0xF7; i++) {
                    dataList.add((byte) (i));
                }

                //イベント配信
                ev.data = new byte[dataList.size()];
                Arrays.fill(ev.data, (byte) 0x00);
                for (i = 0; i < dataList.size(); i++) {
                    ev.data[i] = dataList.get(i);
                }
                mUserInterface.internalOnReceiveCmd(ev);

                mCmdKind++;
                break;
            case 1: //dataNo_1送信
                //■ProxiData取得応答(0xD288)
                //CmdID
                ev.cmd      =   0xd2;
                ev.subCmd   =   0x88;

                //dataNo(1byte)
                dataList.add((byte) 0x01);

                //ProxiData(1～247byte)
                //8byte(1(0xF8)～247(0xFF)
                for (i = 0xF8; i <= 0xFF; i++) {
                    dataList.add((byte) (i));
                }

                //イベント配信
                ev.data = new byte[dataList.size()];
                Arrays.fill(ev.data, (byte) 0x00);
                for (i = 0; i < dataList.size(); i++) {
                    ev.data[i] = dataList.get(i);
                }
                mUserInterface.internalOnReceiveCmd(ev);

                mCmdKind = 0;
                break;
            default:
                break;
        }
    }

    //CyclicLog出力パターン確認
    @SuppressWarnings({"UnusedAssignment", "ConstantConditions", "unused"}) //Test用処理のため
    private void testCyclicLogOutput() {
        int count; //番号

        //初期化
        count = 1;

        //■文字列出力型
        //ログ数=1
        //(行数=1
        //(データサイズ:0))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=1
        //(データサイズ:1))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("1");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=1
        //(データサイズ:1行最大数(72)))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("123456789012345678901234567890123456789012345678901234567890123456789012");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=2
        //(データサイズ:1行最大数(72) + 1))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("1234567890123456789012345678901234567890123456789012345678901234567890123");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=1
        //(行数=7
        //(データサイズ:1行最大数(72) * 7) = 504)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "1234");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=2
        //(行数=8
        //(データサイズ:1行最大数(72) * 7 + 1) = 505)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //ログ数=3
        //(行数=15
        //(データサイズ:1行最大数(72) * 14 + 1) = 1009)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebug("12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "123456789");
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;

        //■DUMP出力型(指定:配列型)
        byte[] test;
        //初期化
        test = null;
        //ログ数=1
        //(行数=1
        //(データサイズ:0))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[0];
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ループカウンタ
        int i;

        //ログ数=1
        //(行数=1
        //(データサイズ:1))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[1];
        for (i = 0; i < 1; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=1
        //(行数=1
        //(データサイズ:1行最大数(16)))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[16];
        for (i = 0; i < 16; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=1
        //(行数=2
        //(データサイズ:1行最大数(16) + 1) = 17)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[17];
        for (i = 0; i < 17; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=1
        //(行数=7
        //(データサイズ:1行最大数(16) * 7) = 112)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[112];
        for (i = 0; i < 112; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=2
        //(行数=8
        //(データサイズ:1行最大数(16) * 7 + 1) = 113)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[113];
        for (i = 0; i < 113; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //ログ数=3
        //(行数=15
        //(データサイズ:1行最大数(16) * 14 + 1) = 225)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        test = new byte[225];
        for (i = 0; i < 225; i++) {
            test[i] = (byte) i;
        }
        ComUtil.outputDebugHexDump(test, test.length);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        test = null;

        //■DUMP出力型(指定:List型)
        List<Byte>  dataList    = new ArrayList<>();    //テストデータ(List)
        //ログ数=1
        //(行数=1
        //(データサイズ:0))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=1
        //(データサイズ:1))
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 1; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=1
        //(データサイズ:1行最大数) = 16)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 16; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=2
        //(データサイズ:1行最大数 + 1) = 17)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 17; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=1
        //(行数=7
        //(データサイズ:1行最大数 * 7) = 112)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 112; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=2
        //(行数=8
        //(データサイズ:1行最大数 * 7 + 1) = 113)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 113; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //ログ数=3
        //(行数=15
        //(データサイズ:1行最大数 * 14 + 1) = 225)
        ComUtil.outputDebug("--Start-- CyclicLog Test::No." + count);    //統合試験用
        for (i = 0; i < 225; i++) {
            dataList.add((byte) i);
        }
        ComUtil.outputDebugHexDump(dataList);
        ComUtil.outputDebug("-- End -- CyclicLog Test::No." + count);    //統合試験用
        count = count + 1;
        if (dataList.size() >= 0) {
            dataList.clear();
        }

        //タイトルサイズ確認試験
        testCyclicLogTitle12345678901234567890123();

        testCyclicLogTitle123456789012345678901234();
    }

    //ログタイトルサイズ確認用関数
    private void testCyclicLogTitle12345678901234567890123() {
        ComUtil.outputDebug("--Start--");    //統合試験用
        ComUtil.outputDebug("FunctionNameTest No.1");
        ComUtil.outputDebug("-- End --");    //統合試験用
    }

    private void testCyclicLogTitle123456789012345678901234() {
        ComUtil.outputDebug("--Start--");    //統合試験用
        ComUtil.outputDebug("FunctionNameTest No.2");
        ComUtil.outputDebug("-- End --");    //統合試験用
    }
    /*-----------------------------------------------*/

    //Read - SSN(Security Serial Number)($22FF01)
    //Read - SSN(Security Serial Number)($222975)
    //Test用ファイル書き込み
    @SuppressWarnings({"unused", "UnusedAssignment"})
    private void testSsnFileWrite(int kind) {
        String secfilePath;
        secfilePath = "/sys/devices/soc0/serial_number";
        //secfilePath = "/sdcard/Download/serial_number"; //デバッグ用
        File file = new File(secfilePath);

        //存在チェック
        //noinspection StatementWithEmptyBody
        if (file.isFile()) {
            //ある
            ComUtil.outputDebug("file size:" + file.length());
            //ファイルの中身を削除
            OutputStream outputInit = null;
            try {
                outputInit = new FileOutputStream(file);
                String initStr = "";
                try {
                    //空文字で上書き
                    outputInit.write(initStr.getBytes(), 0, initStr.length());
                } catch (IOException e) {
                    e.printStackTrace();
                }
                try {
                    //クローズ
                    outputInit.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        } else {
            //ない
        }
        ComUtil.outputDebug("file size:" + file.length());

        if (file.isFile()) {
            ComUtil.outputDebug("isFile OK");
        } else {
            ComUtil.outputDebug("isFile NG");
        }
        if (file.isDirectory()) {
            ComUtil.outputDebug("isDirectory OK");
        } else {
            ComUtil.outputDebug("isDirectory NG");
        }
        if (file.canRead()) {
            ComUtil.outputDebug("read OK");
        } else {
            ComUtil.outputDebug("read NG");
        }
        if (file.canWrite()) {
            ComUtil.outputDebug("write OK");
        } else {
            ComUtil.outputDebug("write NG");
        }
        if (file.canExecute()) {
            ComUtil.outputDebug("execute OK");
        } else {
            ComUtil.outputDebug("execute NG");
        }

        //テストデータ書き込み
        OutputStream outputStream = null;

        if (kind == 0) {
            //kindが0のときは中身削除だけして終了
            //空ファイル試験用
            return;
        }

        int setSize = 0;
        try {
            outputStream = new FileOutputStream(file);
            //書き込みデータ設定
            switch (kind) {
                case 1:
                    //1Byte
                    setSize = 1;
                    break;
                case 2:
                    //254byte
                    setSize = 254;
                    break;
                case 3:
                    //255byte
                    setSize = 255;
                    break;
                case 4:
                    //256byte
                    setSize = 256;
                    break;
                default:
                    //上記以外
                    return;
            }
            StringBuilder strBuff = new StringBuilder(setSize);

            int i;
            for (i = 0; i < setSize; i++) {
                String tempStr = Integer.toString((i + 1) % 10);
                strBuff.append(tempStr);
            }
            String str = strBuff.toString();

            try {
                outputStream.write(str.getBytes(), 0, str.length());
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                outputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        //書き込み内容チェック
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream(file);
            byte[] buff = new byte[setSize];
            //noinspection ConstantConditions
            if (buff != null) {
                int ret = 0;
                StringBuilder stringBuilder = new StringBuilder();
                while ((ret = inputStream.read(buff, 0, setSize)) != -1) {
                    String string = new String(buff, 0, ret);
                    stringBuilder.append(string);
                }
                String ssnStr = stringBuilder.toString();
                ComUtil.outputDebug("write Contents = " + ssnStr);
                ComUtil.outputDebug("write Size = " + ssnStr.length());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*-----------------------------------------------*/
}
