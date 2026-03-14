/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.ArrayList;
import java.util.List;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComSubCpuクラス.
 *<p></p>
 *    note    SubCpuに関する共通で使用する関数クラス
 *            本クラスのインスタンス化を禁止する。
 */
@SuppressWarnings("unused")
public class ComSubCpu {

    private ComSubCpu(){}        //インスタンス化禁止

    // *****************************************************************************
    // 定数定義
    //全般
    //!< SubCpuデータ最大サイズ
    public static final int SC_CMD_DATA_SIZE_MAX = (248);

    //コマンドID
    //!< Diag要求
    public static final int SC_CMD_ID_DIAG_REQ = (0xD201);
    //!< Diag要求受信通知
    public static final int SC_CMD_ID_DIAG_REQ_ANS = (0xD282);
    //!< Diag応答
    public static final int SC_CMD_ID_DIAG_RES = (0xD281);
    //!< Diag応答受信通知
    public static final int SC_CMD_ID_DIAG_RES_ANS = (0xD283);
    //!< Diag session request
    public static final int SC_CMD_ID_DIAG_SESSION_REQ = (0xD204);
    //!< Diag session response
    public static final int SC_CMD_ID_DIAG_SESSION_RES = (0xD284);
    //!< Diag start completion notification
    public static final int SC_CMD_ID_DIAG_START_COMP_NOTIFY = (0x858E);
    //!< ProxiData取得要求
    public static final int SC_CMD_ID_PROXIDATA_REQ = (0xD208);
    //!< ProxiData取得応答
    public static final int SC_CMD_ID_PROXIDATA_ANS = (0xD288);
    //!< ECU Number要求
    public static final int SC_CMD_ID_ECU_NUMBER_REQ = (0xD209);
    //!< ECU Number応答
    public static final int SC_CMD_ID_ECU_NUMBER_ANS = (0xD289);
    //!< INTERACTION status notification
    public static final int SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION = (0x8580);
	//!< PNet Configuration Data通知
	public static final int SC_CMD_ID_PNET_CONFIG_DATA_NOTIFY = (0xD28D);
	//!< V-CPU CAN Archi Type通知
	public static final int SC_CMD_ID_VCPU_CAN_ARCHI_TYPE_NOTIFY = (0xD28E);
    //!< DTC notification
    public static final int SC_CMD_ID_DTC_NOTIFICATION = (0xD285);
	//!< DTC Clear notification(V->M Request)
    public static final int SC_CMD_ID_DTC_CLEAR_REQ = (0xD286);
	//!< DTC General enable condition notification (V->M Request)
    public static final int SC_CMD_ID_DTC_GEN_ENA_COND_REQ = (0xD287);
	//!< PROXI update通知
	public static final int SC_CMD_ID_PNET_PROXI_UPDATE_NOTIFICATION = (0xD28F);
    //!< Sdars presence configration notification
    public static final int SC_CMD_ID_SDARS_PRESENCE_CONFIG_NOTIFICATION = (0x220D);
	
	
    //Diag要求・Diag要求受信通知・Diag応答・Diag応答受信通知 関連
    //!< Flag-SequenceNo部インデックス
    public static final int SC_CMD_DIAG_FLGSEQ_INDEX = (0);
    //!< Flag-SequenceNo部 サイズ
    public static final int SC_CMD_DIAG_FLGSEQ_SIZE = (1);
    //!< データ部 最小サイズ
    public static final int SC_CMD_DIAG_DATA_SIZE_MIN = (1);
    //!< データ部 最大サイズ
    public static final int SC_CMD_DIAG_DATA_SIZE_MAX = (SC_CMD_DATA_SIZE_MAX - SC_CMD_DIAG_FLGSEQ_SIZE);
    //!< Flag(受信時)：初回電文用ビットマスク(先頭ビット0)
    public static final int SC_CMD_DIAG_FLG_FIRSTMSG = (0x7F);
    //!< Flag(受信時)：2回目以降の電文用ビットマスク(先頭ビット1)
    public static final int SC_CMD_DIAG_FLG_OTHERMSG = (0x80);
    //!< Flag(送信時)：ACKビットマスク(先頭ビット0)
    public static final int SC_CMD_DIAG_FLG_ACK = (0x7F);
    //!< Flag(送信時)：NACKビットマスク(先頭ビット1)
    public static final int SC_CMD_DIAG_FLG_NAK = (0x80);
    //!< SequenceNo 最終送信電文
    public static final int SC_CMD_DIAG_SEQ_SEND_FINISH = (0x7F);
    //!< SequenceNo 開始No
    public static final int SC_CMD_DIAG_SEQ_START_NO = (1);
    //!< SequenceNo 最大No
    public static final int SC_CMD_DIAG_SEQ_MAX_NO = (100);

    //ECU Number取得要求・応答関連
    //!< Data[0-9]:ECU Part Number(ASCII character)
    public static final int SC_CMD_ECUPARTNUMBER_INDEX = (0);
    public static final int SC_CMD_ECUPARTNUMBER_SIZE  = (10);
    //!< Data[10-20]:ECU spare part number(ASCII character)
    public static final int SC_CMD_ECUSPAREPARTNUMBER_INDEX = (10);
    public static final int SC_CMD_ECUSPAREPARTNUMBER_SIZE  = (11);
    //!< Data[21-35]:ECU Serial Number(ASCII character)
    public static final int SC_CMD_ECUSERIALNUMBER_INDEX = (21);
    public static final int SC_CMD_ECUSERIALNUMBER_SIZE  = (15);
    //!< Data[36-46]:ECU Hardware Number(ASCII character)
    public static final int SC_CMD_ECUHARDWARENUMBER_INDEX = (36);
    public static final int SC_CMD_ECUHARDWARENUMBER_SIZE  = (11);
    //!< Data[47]:ECU Hardware Version(ASCII character)
    public static final int SC_CMD_ECUHARDWAREVERSION_INDEX = (47);
    public static final int SC_CMD_ECUHARDWAREVERSION_SIZE  = (1);
    //!< Data[48-53]:Model Code(ASCII character)
    public static final int SC_CMD_MODELCODE_INDEX = (48);
    public static final int SC_CMD_MODELCODE_SIZE  = (6);
    //!< Data[54-64]:Model Code(ASCII character)
    public static final int SC_CMD_SUPPMANUECUHWPN_INDEX = (54);
    public static final int SC_CMD_SUPPMANUECUHWPN_SIZE  = (11);

    //!< ECU Number  付加データ(65Byte)サイズ
    public static final int SC_CMD_ECUNUMBER_DATA_SIZE = (65);

    //ProxiData取得要求・応答関連
    //!< DataNo
    public static final int SC_CMD_PROXIDATA_DATANO_0 = (0x00);
    public static final int SC_CMD_PROXIDATA_DATANO_1 = (0x01);
    public static final int SC_CMD_PROXIDATA_DATANO_NONE = (0xFF);
    //!< DataNo部インデックス
    public static final int SC_CMD_PROXIDATA_DATANO_INDEX = (0);
    //!< DataNo部 サイズ
    public static final int SC_CMD_PROXIDATA_DATANO_SIZE = (1);
    //!< ProxiData部インデックス
    public static final int SC_CMD_PROXIDATA_DATA_INDEX = (SC_CMD_PROXIDATA_DATANO_SIZE);
    //!< ProxiData部 最小サイズ
    public static final int SC_CMD_PROXIDATA_DATA_SIZE_MIN = (1);
    //!< ProxiData部 最大サイズ
    public static final int SC_CMD_PROXIDATA_DATA_SIZE_MAX = (SC_CMD_DATA_SIZE_MAX - SC_CMD_PROXIDATA_DATANO_SIZE);

    //INTERACTION status notification(0x8580) 付加データサイズ
    public static final int SC_CMD_INTERACTION_STATUS_NOTIFICATION_DATA_SIZE = (22);

    //PNet Configuration Data通知(0xD28D) 付加データサイズ
    public static final int SC_CMD_PNET_CONFIGURATION_NOTIFICATION_DATA_SIZE = (129); // データ長(1byte) + 実データ(128byte)

	//!< DTC General enable condition notification (V->M Request) 付加データサイズ
    public static final int SC_CMD_DTC_ENA_COND_DATA_SIZE = (1);
	


    // *****************************************************************************
    // クラス定義
    //SubCpuコマンド情報
    public static class SubCpuCmdEvent {
        public int mId =    0;
        public final List<Byte> mData = new ArrayList<>();

        //コンストラクタ
        public SubCpuCmdEvent() {
            clear();
        }

        //クリア
        public void clear() {
            mId = 0;
            mData.clear();
        }

        /**
         * データ設定.
         *
         * @param ev [in]    SubCpuイベント
         * @see             "-"
         */
        @SuppressWarnings("unused")        //将来拡張用
        public void set(SubCpuCmdEvent ev) {
            clear();                            //格納用領域クリア
            mId = ev.mId;                    //id設定
            mData.addAll(ev.mData);            //data設定
        }
    }

    // *****************************************************************************
    // メンバ関数
    /**
     * コマンド送信(配列).
     *
     * @param cmdId [in]    cmdId    コマンドID
     * @param data [in]    data    データバッファ
     * @param size [in]    mSize    データバッファサイズ
     * @see             "-"
     */
    @SuppressWarnings({"ConstantConditions", "UnusedAssignment"})        //将来拡張用
    public static synchronized boolean sendCmd(int cmdId, byte[] data, int size) {
        boolean ret = false; //戻り値

        //ログ出力
        ComUtil.outputDebug("mCmdId:" + String.format("%04x ", cmdId));
        ComUtil.outputDebugHexDump(data, size);

        //sizeチェック
        if ((size <= 0) || (data.length < size) || (SC_CMD_DATA_SIZE_MAX < size)) {
            ComUtil.outputDebug("ERROR mSize NG");
            return ret;
        }

        //CpuCommand型へ変換
        CpuCommand command = new CpuCommand(); //CpuCommand
        command.cmd    =    (cmdId >> 8);
        command.subCmd        =    cmdId & 0xFF;
        command.data = new byte[size];

        int i = 0; //ループカウンタ
        for (i = 0; i < size; i++) {
            command.data[i] = data[i];
        }

        //コマンド送信
        CpuComManager.getInstance().sendCmd(command);
        /*
        if (NSubCpuSystem.sendCmd(cmdId, data, size) != ENsubCpuSendRet.E_NSUBCPU_SEND_RET_OK) {
            ComUtil.outputDebug("ERROR SendCmd NG");
            return ret;
        }
        */

        ret = true;

        return ret;
    }


    /**
     * コマンド送信(リスト).
     *
     * @param cmdId [in]    cmdId    コマンドID
     * @param data [in]    data    データリスト
     * @see             "-"
     */
    @SuppressWarnings({"ConstantConditions", "UnusedReturnValue", "UnusedAssignment"})
    //将来拡張用
    public static synchronized boolean sendCmd(int cmdId, List<Byte> data) {
        boolean    ret         =    false;
        //byte[]        sendData    =    new byte[ComSubCpu.SC_CMD_DATA_SIZE_MAX];

        //ログ出力
        ComUtil.outputDebug("cmdId:" + String.format("%04x ", cmdId));
        ComUtil.outputDebugHexDump(data);

        //sizeチェック
        //if (data.size() <= 0 || data.size() > SC_CMD_DATA_SIZE_MAX) {
        if (data.size() < 0 || data.size() > SC_CMD_DATA_SIZE_MAX) {
            ComUtil.outputDebug("ERROR mSize NG ");
            return ret;
        }

        //送信データ変換
        /*
        for (int i = 0; i < data.size(); i++) {
            sendData[i]    =    data.get(i);
        }
        */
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
        /*
        if (NSubCpuSystem.sendCmd(cmdId, sendData, data.size()) != ENsubCpuSendRet.E_NSUBCPU_SEND_RET_OK) {
            ComUtil.outputDebug("ERROR SendCmd NG");
            return ret;
        }
        */

        ret = true;

        return ret;
    }
}
