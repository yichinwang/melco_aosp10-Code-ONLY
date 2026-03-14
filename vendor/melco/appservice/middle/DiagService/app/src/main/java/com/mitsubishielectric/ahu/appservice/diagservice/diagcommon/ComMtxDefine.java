/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

public class ComMtxDefine {
    private ComMtxDefine(){}        //インスタンス化禁止

    //状態定義(System_Matrix)
    public enum MtxStateSystemMatrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_DIAGRUN,                     //運用中(DIAG要求中)
        MTX_STATE_STOP                          //System停止中
    }

    //状態定義(Core_Matrix)
    public enum MtxStateCoreMatrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_STOP                          //System停止中
    }

    //状態定義(Control_Matrix)
    public enum MtxStateControlMatrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_STOP                          //System停止中
    }

    //状態定義(Session_Matrix)
    public enum MtxStateSessionMatrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_STOP                          //System停止中
    }

    //状態定義(CMD_Base_Matrix)
    public enum MtxStateCmdBaseMatrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_STOP                          //System停止中
    }

    //状態定義(CMD_Ext1_Matrix)
    public enum MtxStateCmdExt1Matrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_STOP                          //System停止中
    }

    //状態定義(CMD_Ext2_Matrix)
    public enum MtxStateCmdExt2Matrix {
        MTX_STATE_IDLE,                         //アイドル
        MTX_STATE_RUN,                          //運用中
        MTX_STATE_STOP                          //System停止中
    }

    //イベント定義(System_Matrix)
    public enum MtxEventSystemMatrix {
        //Process起動
        MTX_EVENT_PROCESS_START,
        //StartUp応答
        MTX_EVENT_STARTUP_ANS,
        //ShutDown応答
        MTX_EVENT_SHUTDOWN_ANS,
        //ReStart応答
        MTX_EVENT_RESTART_ANS,
        //Process終了
        MTX_EVENT_PROCESS_END,
        //(外)アプリ開始通知
        MTX_EVENT_ONAPPSTART,
        //(外)アプリ停止通知
        MTX_EVENT_ONAPPSTOP,
        //(外)アプリ再開通知(RESUME)
        MTX_EVENT_ONAPPRESUME,
        //(外)アプリ再開通知(RESTART)
        MTX_EVENT_ONAPPRESTART,
        //(外)INTERACTION status notification
        MTX_EVENT_ONRECEIVECMD_8580,
        //(外)PNet Configuration Data通知
        MTX_EVENT_ONRECEIVECMD_D28D,
        //(外)V-CPU CAN Archi Type通知
        MTX_EVENT_ONRECEIVECMD_D28E,
        //(外)ECU Number応答
        MTX_EVENT_ONRECEIVECMD_D289_ANS,
        //(外)ProxiData取得応答
        MTX_EVENT_ONRECEIVECMD_D288_ANS,
        //(外)DiagSession要求
        MTX_EVENT_ONRECEIVECMD_D204_REQ,
        //(外)DiagMode開始応答(結果)
        MTX_EVENT_ONMODESTART,
        //(外)DiagMode終了応答(結果)
        MTX_EVENT_ONMODEEND,
        //DIAGセッション応答
        MTX_EVENT_ONRECEIVECMD_D204_ANS,
        //(外)Diag要求
        MTX_EVENT_ONRECEIVECMD_D201_REQ,
        //Diagコマンド応答(結果)
        MTX_EVENT_ONRECEIVECMD_D201_ANS,
        //(外)Diag応答受信通知
        MTX_EVENT_ONRECEIVECMD_D283_NOTIFY,
        //(外)LocationChanged通知
        MTX_EVENT_ONLOCATIONCHANGED,
        //(外)AudioSource取得応答
        MTX_EVENT_ONRESPONSE,
        //(外)FM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYFM,
        //(外)AM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYAM,
        //(外)CurrentStation情報取得応答
        MTX_EVENT_ONCURRENTSTATION,
        //(外)ラジオ受信時間取得応答
        MTX_EVENT_ONRADIOHISTORICALDATA,
        //(外)Diag要求結果通知
        MTX_EVENT_ONDIAGREQUESTRESULT,
        //(外)SatelliteStatusChanged
        MTX_EVENT_ONSATELLITESTATUSCHANGED,
        //(外)NmeaMessage
        MTX_EVENT_ONNMEAMESSAGE,
        //タイムアウト用マトリクス
        MTX_EVENT_ONTIMEOUT,
        //DiagHMI表示(起動)完了
        MTX_EVENT_HMI_ONCREATE,
        //DiagHMIボタン(Left)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
        //DiagHMIボタン(Right)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
        //(外)DAB受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYDAB,
        //(外)Pellet通知
        MTX_EVENT_ONNOTIFYPELLET,
        //(外)IndicationCode通知
        MTX_EVENT_ONNOTIFYINDICATIONCODE,
        //(外)DTC Clear通知(要求)(D286h)
        MTX_EVENT_ONRECEIVECMD_D286_REQ,
        //(外)DTC General enable condition通知(要求)
        MTX_EVENT_ONRECEIVECMD_D287_REQ,
        //(外)VSMのnotifyStatus
        MTX_EVENT_VSMNOTIFY_STATUS,
        //(外)FOTAのonResultコールバック
        MTX_EVENT_FOTAONRESULT
    }

    //イベント定義(Core_Matrix)
    public enum MtxEventCoreMatrix {
        //StartUp要求
        MTX_EVENT_STARTUP_REQ,
        //機能開始応答
        MTX_EVENT_FUNC_START_ANS,
        //ShutDown要求
        MTX_EVENT_SHUTDOWN_REQ,
        //機能停止応答
        MTX_EVENT_FUNC_END_ANS,
        //ReStart要求
        MTX_EVENT_RESTART_REQ,
        //機能再開応答
        MTX_EVENT_FUNC_RESTART_ANS,
        //DIAGセッション要求
        MTX_EVENT_ONRECEIVECMD_D204_REQ,
        //DIAGセッション応答
        MTX_EVENT_ONRECEIVECMD_D204_ANS,
        //Diagコマンド要求
        MTX_EVENT_ONRECEIVECMD_D201_REQ,
        //Diagコマンド開始応答(結果)
        MTX_EVENT_DIAGCMD_START_ANS,
        //Diagコマンド動作通知(結果)
        MTX_EVENT_DIAGCMD_OPE_RESULT,
        //Diagコマンド終了応答(結果)
        MTX_EVENT_DIAGCMD_END_ANS,
        //(外)AudioSource取得応答
        MTX_EVENT_ONRESPONSE,
        //(外)FM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYFM,
        //(外)AM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYAM,
        //(外)CurrentStation情報取得応答
        MTX_EVENT_ONCURRENTSTATION,
        //(外)ラジオ受信時間取得応答
        MTX_EVENT_ONRADIOHISTORICALDATA,
        //(外)Diag要求結果通知
        MTX_EVENT_ONDIAGREQUESTRESULT,
        //DiagHMI表示(起動)完了
        MTX_EVENT_HMI_ONCREATE,
        //DiagHMIボタン(Left)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
        //DiagHMIボタン(Right)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
        //(外)SatelliteStatusChanged
        MTX_EVENT_ONSATELLITESTATUSCHANGED,
        //(外)NmeaMessage
        MTX_EVENT_ONNMEAMESSAGE,
        //(外)DAB受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYDAB,
        //(外)Pellet通知
        MTX_EVENT_ONNOTIFYPELLET,
        //(外)IndicationCode通知
        MTX_EVENT_ONNOTIFYINDICATIONCODE,
        //(外)VSMのnotifyStatus
        MTX_EVENT_VSMNOTIFY_STATUS,
        //(外)FOTAのonResultコールバック
        MTX_EVENT_FOTAONRESULT
    }

    //イベント定義(Control_Matrix)
    public enum MtxEventControlMatrix {
        //機能開始要求
        MTX_EVENT_FUNC_START_REQ,
        //機能停止要求
        MTX_EVENT_FUNC_END_REQ,
        //機能再開要求
        MTX_EVENT_FUNC_RESTART_REQ,
        //Diagコマンド開始要求
        MTX_EVENT_DIAGCMD_START_REQ,
        //Diagコマンド終了要求
        MTX_EVENT_DIAGCMD_END_REQ,
    }

    //イベント定義(Session_Matrix)
    public enum MtxEventSessionMatrix {
        //機能開始要求
        MTX_EVENT_FUNC_START_REQ,
        //機能停止要求
        MTX_EVENT_FUNC_END_REQ,
        //機能再開要求
        MTX_EVENT_FUNC_RESTART_REQ,
        //Diagセッション要求
        MTX_EVENT_ONRECEIVECMD_D204_REQ,
    }

    //イベント定義(CMD_Base_Matrix)
    public enum MtxEventCmdBaseMatrix {
        //機能開始要求
        MTX_EVENT_FUNC_START_REQ,
        //機能停止要求
        MTX_EVENT_FUNC_END_REQ,
        //機能再開要求
        MTX_EVENT_FUNC_RESTART_REQ,
        //DIAGセッション要求
        MTX_EVENT_ONRECEIVECMD_D204_REQ,
        //Diagコマンド動作指示
        MTX_EVENT_DIAGCMD_OPE_INST,
        //(外)AudioSource取得応答
        MTX_EVENT_ONRESPONSE,
        //(外)FM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYFM,
        //(外)AM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYAM,
        //(外)CurrentStation情報取得応答
        MTX_EVENT_ONCURRENTSTATION,
        //(外)ラジオ受信時間取得応答
        MTX_EVENT_ONRADIOHISTORICALDATA,
        //(外)Diag要求結果通知
        MTX_EVENT_ONDIAGREQUESTRESULT,
        //タイムアウト用マトリクス
        MTX_EVENT_ONTIMEOUT,
        //DiagHMI表示(起動)完了
        MTX_EVENT_HMI_ONCREATE,
        //DiagHMIボタン(Left)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
        //DiagHMIボタン(Right)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
        //(外)SatelliteStatusChanged
        MTX_EVENT_ONSATELLITESTATUSCHANGED,
        //(外)NmeaMessage
        MTX_EVENT_ONNMEAMESSAGE,
        //(外)DAB受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYDAB,
        //(外)Pellet通知
        MTX_EVENT_ONNOTIFYPELLET,
        //(外)IndicationCode通知
        MTX_EVENT_ONNOTIFYINDICATIONCODE,
        //(外)VSMのnotifyStatus
        MTX_EVENT_VSMNOTIFY_STATUS,
        //(外)FOTAのonResultコールバック
        MTX_EVENT_FOTAONRESULT
    }

    //イベント定義(CMD_Ext1_Matrix)
    public enum MtxEventCmdExt1Matrix {
        //機能開始要求
        MTX_EVENT_FUNC_START_REQ,
        //機能停止要求
        MTX_EVENT_FUNC_END_REQ,
        //機能再開要求
        MTX_EVENT_FUNC_RESTART_REQ,
        //Diagコマンド動作指示
        MTX_EVENT_DIAGCMD_OPE_INST,
        //(外)AudioSource取得応答
        MTX_EVENT_ONRESPONSE,
        //(外)FM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYFM,
        //(外)AM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYAM,
        //(外)CurrentStation情報取得応答
        MTX_EVENT_ONCURRENTSTATION,
        //(外)ラジオ受信時間取得応答
        MTX_EVENT_ONRADIOHISTORICALDATA,
        //(外)Diag要求結果通知
        MTX_EVENT_ONDIAGREQUESTRESULT,
        //タイムアウト用マトリクス
        MTX_EVENT_ONTIMEOUT,
        //DiagHMI表示(起動)完了
        MTX_EVENT_HMI_ONCREATE,
        //DiagHMIボタン(Left)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
        //DiagHMIボタン(Right)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
        //(外)SatelliteStatusChanged
        MTX_EVENT_ONSATELLITESTATUSCHANGED,
        //(外)NmeaMessage
        MTX_EVENT_ONNMEAMESSAGE,
        //(外)DAB受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYDAB,
        //(外)Pellet通知
        MTX_EVENT_ONNOTIFYPELLET,
        //(外)IndicationCode通知
        MTX_EVENT_ONNOTIFYINDICATIONCODE,
        //(外)VSMのnotifyStatus
        MTX_EVENT_VSMNOTIFY_STATUS,
        //(外)FOTAのonResultコールバック
        MTX_EVENT_FOTAONRESULT
    }

    //イベント定義(CMD_Ext2_Matrix)
    public enum MtxEventCmdExt2Matrix {
        //機能開始要求
        MTX_EVENT_FUNC_START_REQ,
        //機能停止要求
        MTX_EVENT_FUNC_END_REQ,
        //機能再開要求
        MTX_EVENT_FUNC_RESTART_REQ,
        //Diagコマンド動作指示
        MTX_EVENT_DIAGCMD_OPE_INST,
        //(外)AudioSource取得応答
        MTX_EVENT_ONRESPONSE,
        //(外)FM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYFM,
        //(外)AM受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYAM,
        //(外)CurrentStation情報取得応答
        MTX_EVENT_ONCURRENTSTATION,
        //(外)ラジオ受信時間取得応答
        MTX_EVENT_ONRADIOHISTORICALDATA,
        //(外)Diag要求結果通知
        MTX_EVENT_ONDIAGREQUESTRESULT,
        //タイムアウト用マトリクス
        MTX_EVENT_ONTIMEOUT,
        //DiagHMI表示(起動)完了
        MTX_EVENT_HMI_ONCREATE,
        //DiagHMIボタン(Left)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
        //DiagHMIボタン(Right)押下
        MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
        //(外)SatelliteStatusChanged
        MTX_EVENT_ONSATELLITESTATUSCHANGED,
        //(外)NmeaMessage
        MTX_EVENT_ONNMEAMESSAGE,
        //(外)DAB受信品質取得応答
        MTX_EVENT_ONSIGNALQUALITYDAB,
        //(外)Pellet通知
        MTX_EVENT_ONNOTIFYPELLET,
        //(外)IndicationCode通知
        MTX_EVENT_ONNOTIFYINDICATIONCODE,
        //(外)VSMのnotifyStatus
        MTX_EVENT_VSMNOTIFY_STATUS,
        //(外)FOTAのonResultコールバック
        MTX_EVENT_FOTAONRESULT
    }
}
