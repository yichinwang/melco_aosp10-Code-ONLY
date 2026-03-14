/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon;

public class ComMtxDefine {
    private ComMtxDefine(){}        //インスタンス化禁止

    //状態定義(System_Matrix)
    public enum MtxStateLoggerServiceMatrix {
        MTX_STATE_IDLE,                 //Idle
        MTX_STATE_STOP,                 //Stop
        MTX_STATE_WORKING,              //Working
        MTX_STATE_HOLDMODE_STANDBY,     //HOLD Mode遷移待機中
        MTX_STATE_HOLDMODE,             //HOLD Mode
        MTX_STATE_LOGBACKUP,            //Logging(LogBackup)
        MTX_STATE_SCREENSHOT,           //Logging(Screenshot)
        MTX_STATE_USBINSERTION,         //Logging(UsbInsertion)
    }

    //イベント定義(System_Matrix)
    public enum MtxEventLoggerServiceMatrix {
        /* 基本機能 */
        //起動
        MTX_EVENT_PROCESS_STARTUP,
        //開始
        MTX_EVENT_PROCESS_START,
        //停止
        MTX_EVENT_PROCESS_STOP,
        //再開
        MTX_EVENT_PROCESS_RESTART,
        //終了
        MTX_EVENT_PROCESS_END,

        /* HOLD Mode遷移 */
        //Screen offキーPush
        MTX_EVENT_SCREEN_OFF_PUSH,
        //Screen offキーRelease
        MTX_EVENT_SCREEN_OFF_RELEASE,
        //Browse/EnterキーPush
        MTX_EVENT_BROWSE_ENTER_PUSH,
        //Browse/EnterキーRelease
        MTX_EVENT_BROWSE_ENTER_RELEASE,
        //上記以外のキー操作
        MTX_EVENT_OTHER_OPERATION,
        //HOLD Mode遷移待機タイムアウト
        MTX_EVENT_HOLDMODE_STANDBY_TIMEOUT,
        //HOLD Modeタイムアウト
        MTX_EVENT_HOLDMODE_TIMEOUT,
    	
    	/* Logging要求(LogBackup,ScreenShot)開始(from V-CPU) */
    	//LogBackup要求
    	MTX_EVENT_LOGGING_REQ_LOG_BACKUP,
    	//ScreenShot要求
    	MTX_EVENT_LOGGING_REQ_SCREEN_SHOT,
    	//SAMProxy
    	MTX_EVENT_NOTIFY_SAM_STATUS,

        /* Logging(LogBackup,Screenshot)開始 */
        //Screen offキーPush
        MTX_EVENT_EXT_SCREEN_OFF_PUSH,
        //Browse/EnterキーPush
        MTX_EVENT_EXT_BROWSE_ENTER_PUSH,
        //上記以外のキー操作
        MTX_EVENT_EXT_OTHER_OPERATION,

        /* Logging(LogBackup) */
        //Logging(LogBackup)開始成功
        MTX_EVENT_LOGBACKUP_START_SUCCESS,
        //Logging(LogBackup)開始失敗(継続可)
        MTX_EVENT_LOGBACKUP_START_FAILURE_CONTINUE,
        //Logging(LogBackup)開始失敗(継続不可)
        MTX_EVENT_LOGBACKUP_START_FAILURE_NO_CONTINUE,
        //Logging(LogBackup)実施(成功/失敗)
        MTX_EVENT_LOGBACKUP,

        /* Logging(Screenshot) */
        //Logging(Screenshot)実施成功
        MTX_EVENT_SCREENSHOT_START_SUCCESS,
        //Logging(Screenshot)実施失敗(継続可)
        MTX_EVENT_SCREENSHOT_START_FAILURE_CONTINUE,
        //Logging(Screenshot)実施失敗(継続不可)
        MTX_EVENT_SCREENSHOT_START_FAILURE_NO_CONTINUE,

        /* Logging(UsbInsertion) */
        //Logging(UsbInsertion)開始成功
        MTX_EVENT_USBINSERTION_START_SUCCESS,
        //Logging(UsbInsertion)開始失敗
        MTX_EVENT_USBINSERTION_START_FAILURE,
        //Logging(UsbInsertion)実施(成功/失敗)
        MTX_EVENT_USBINSERTION,
    }
}
