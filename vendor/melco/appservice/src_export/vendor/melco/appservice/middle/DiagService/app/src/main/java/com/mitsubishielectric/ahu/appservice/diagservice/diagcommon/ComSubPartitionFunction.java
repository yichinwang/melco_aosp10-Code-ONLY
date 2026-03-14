/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.io.File;
import java.util.Locale;
import java.util.Objects;

public class ComSubPartitionFunction {
    //定数
    private static final String STORAGE_PATH = "/vendor/etc/me-devinfo/"; //格納パス

    private static final int UPDATE_FILE_ONE_DIGIT_MIN = 0; //ファイル名生成:10進一桁最小値
    private static final int UPDATE_FILE_ONE_DIGIT_MAX = 9; //ファイル名生成:10進一桁最大値

    private static final int SENDMESSAGE_RESULT_SUCCESS = 0; //sendMessage結果:正常
    private static final int SENDMESSAGE_RESULT_FAILED = -1; //sendMessage結果:異常

    private static final int SUBPARTITION_UPDATE_CRC_CHECK_MAX_EXEC_CNT = 2; //CRC Check最大実行回数
    private static final int SUBPARTITION_UPDATE_UPDATE_MAX_EXEC_CNT = 2; //SubPartition更新最大実行回数

    private static final String UPDATE_FILE_NAME_DEFAULT      = "cma0000000000.img"; //デフォルトファイル名(Atl)
    private static final String UPDATE_FILE_NAME_DEFAULT_PNET = "cmb0000000.img";    //デフォルトファイル名(PNet)

    private static final String VEHICLE_MODEL_DT = "DT";  // DT

    //CAN Architecture type取得値定義
    private static final byte CAN_ARCHI_TYPE_0 = 0;
    private static final byte CAN_ARCHI_TYPE_1 = 1;
    private static final byte CAN_ARCHI_TYPE_2 = 2;
    private static final byte CAN_ARCHI_TYPE_3 = 3;
    private static final byte CAN_ARCHI_TYPE_4 = 4;

    //CAN Architecture type対応ファイル名文字設定値定義
    private static final String CAN_ARCHI_SET_FILENAME_A = "a";
    private static final String CAN_ARCHI_SET_FILENAME_B = "b";

    //Vehicle line Config取得値定義
    private static final byte VEHICLE_LINE_CONF_MX_M1 = 0x56; //MX_M1
    private static final byte VEHICLE_LINE_CONF_MP_MP = 0x5d; //MP_MP
    private static final byte VEHICLE_LINE_CONF_MX_M4 = 0x62; //MX_M4
    private static final byte VEHICLE_LINE_CONF_MX_M6 = 0x63; //MX_M6
    private static final byte VEHICLE_LINE_CONF_MX_MV = 0x6a; //MX_MV
    private static final byte VEHICLE_LINE_CONF_PROMASTER = 0x72; //Promaster(637MCA)
    private static final byte VEHICLE_LINE_CONF_TIPO  = 0x5a;      //Tipo

    //メンバ変数
    private String mFilePath; //更新ファイル名&フルパス

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComSubPartitionFunction M_THISINSTANCE = new ComSubPartitionFunction();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note           インスタンス化禁止
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComSubPartitionFunction() {
        //初期化
        mFilePath = ""; //更新ファイル名&フルパス
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param          -
        @return         インスタンス
        @note
        @history        Date            Name            Note
                        2019/xx/xx      -
    */
    public static ComSubPartitionFunction getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * SubPartition更新処理.
     *
     * @param isCheck [in]CRC Check有無
     * @param spKind [in]SP種別("SP2":SubPartition1))
     */
    @SuppressWarnings("ConstantConditions")
    public boolean requestSubPartitionUpdate(boolean isCheck, String spKind) {
        boolean ret; //結果

        ComUtil.outputDebug("param isCheck=" + isCheck + " spKind=" + spKind);

        //◇SubPartition更新処理( CRC Check有無, SP種別("SP2": SubPartition1))
        //・SP種別チェック
        switch (spKind) {
            case ComDefine.COM_DIAG_SUBPARTITION_KIND_SP2:
                //  ・[SP種別が"SP2"]
                //      ・以降の処理を継続する
                break;
            default:
                //  ・[SP種別が"SP2"以外]
                //      ・以降の処理実施せず終了(NGリターン)
                ComUtil.outputDebug("Error illegal spKind : " + spKind);
                ret = false;
                return ret;
        }

        //・[CRC Check有無 = 有]
        //  ・CRC Check←→DiagDaemon
        //    int sendMessage("request_check_subpartitiondata:SP種別")
        if (isCheck) {
            int i; //ループカウント
            String paramStr; //sendMessageパラメータ文字列
            paramStr = "request_check_subpartitiondata:" + spKind;
            int result = SENDMESSAGE_RESULT_FAILED; //CRC Check結果
            for (i = 0; i < SUBPARTITION_UPDATE_CRC_CHECK_MAX_EXEC_CNT; i++) {
                ComUtil.outputDebug("Start CRC Check : " + paramStr);
                result = ComDiagJni.getInstance().jni_sendMessage(paramStr);
                ComUtil.outputDebug("CRC Check Result : " + result);
                if (result == SENDMESSAGE_RESULT_SUCCESS) {
                    //    ・[戻り値 = 正常(0)]
                    //      ・以降の処理実施せず終了(OKリターン)
                    break;
                } else {
                    //    ・[その他]
                    //      リトライ実施(最大1回。インターバルなし(連続実施))。
                    ComUtil.outputDebug("CRC Check Error");
                }
            }

            //CRC Check結果確認
            if (result == SENDMESSAGE_RESULT_SUCCESS) {
                //    ・[戻り値 = 正常(0)]
                //      ・以降の処理実施せず終了(OKリターン)
                ComUtil.outputDebug("Process end. CRC Check OK(" + i + ")");
                ret = true;
                return ret;
            } else {
                //    ・[その他]
                //      リトライオーバー時は更新ファイル名&フルパス作成処理へ移行。
                ComUtil.outputDebug("Process Continuation. Next create filePath.");
            }
        }

        //・更新ファイル名&フルパス作成処理実施(SP種別)
        //・更新ファイル名&フルパス作成処理実施(SP種別)
        boolean createRes; //更新ファイル名&フルパス作成処理結果
        boolean useDefaultFile = false; // デフォルトファイル名を使用している場合は、true
        String  defaultFileName = "";
        
        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合
            createRes = createUpdateFileNamePnet(spKind);
            defaultFileName = STORAGE_PATH + UPDATE_FILE_NAME_DEFAULT_PNET;
        } else {
            // PNet以外の場合
            createRes = createUpdateFileName(spKind);
            defaultFileName = STORAGE_PATH + UPDATE_FILE_NAME_DEFAULT;
        }
        
        if (!createRes) {
            //  ・[結果 = NG]
            //    ・フルパスをデフォルトファイル名に差し替え
            //       デフォルトファイル名:固定 Atl系”cma000000.img”/ PNet系”cmb000000.img”
            //   ・SubPartition更新へ移行する。
            //     ※デフォルトファイルの存在チェックは実施しない。
            ComUtil.outputDebug("Error createUpdateFileName failed. Set default file path : "
                    + defaultFileName);
            mFilePath = defaultFileName;
            useDefaultFile = true;
        }

        //     ※デフォルトファイルの存在チェックは実施しない。
        if (!useDefaultFile) {
            //・更新ファイル存在チェック
            //    標準API File.existsにて存在チェック(作成したフルパス指定)

            boolean fileRet; //ファイル存在チェック結果
            File file; //Fileクラス
            file = new File(mFilePath);
            fileRet = file.exists();
            ComUtil.outputDebug("File.exists[" + mFilePath + "] result = " + fileRet);
            if (!fileRet) {
                //    ・[結果 = NG]
                //       ・フルパスをデフォルトファイル名に差し替え
                //         デフォルトファイル名:固定 Atl系”cma000000.img”/ PNet系”cmb000000.img”
                //       ・SubPartition更新へ移行する。
                //         ※デフォルトファイルの存在チェックは実施しない。
                ComUtil.outputDebug("Error file exists failed. Set default file path : "
                        + defaultFileName);
                mFilePath = defaultFileName;
            }
        } else {
            ComUtil.outputDebug("File.exists no check[" + mFilePath + "]");
        }

        //・SubPartition更新
        //  ・FunctionName設定
        //    ・FunctionName = "requestUpdate_SubPartition:SP2"
        //  ・SubPartition更新実施
        //    int sendMessage( FunctionName:フルパス)
        String updateParamStr; //SubPartition更新用パラメータ文字列
        updateParamStr = "requestUpdate_SubPartition:" + spKind + ":" + mFilePath;

        int j; //ループカウント
        int updateRes = SENDMESSAGE_RESULT_FAILED; //SubPartition更新結果
        for (j = 0; j < SUBPARTITION_UPDATE_UPDATE_MAX_EXEC_CNT; j++) {
            ComUtil.outputDebug("Start SubPartition Update : " + updateParamStr);
            updateRes = ComDiagJni.getInstance().jni_sendMessage(updateParamStr);
            ComUtil.outputDebug("SubPartition Update result : " + updateRes);
            if (updateRes == SENDMESSAGE_RESULT_SUCCESS) {
                //    ・[戻り値 = 正常(0)]
                //      終了(OKリターン)
                break;
            } else {
                //    ・[その他]
                //      リトライ実施(最大1回。インターバルなし(連続実施))。
                ComUtil.outputDebug("SubPartition Update Error");
            }
        }

        //SubPartition更新結果確認
        if (updateRes == SENDMESSAGE_RESULT_SUCCESS) {
            //    ・[戻り値 = 正常(0)]
            //      終了(OKリターン)
            ret = true;
            ComUtil.outputDebug("Process end. SubPartition Update OK(" + j + ")");
        } else {
            //    ・[その他]
            //      リトライオーバー時は終了(NGリターン)。
            ret = false;
            ComUtil.outputDebug("Process end. SubPartition Update NG");
        }

        ComUtil.outputDebug("Proc Result=" + ret);
        return ret;
    }

    /**
     * 更新ファイル名&フルパス作成処理.
     *
     * @param spKind [in]SubPartition種別("SP2":SubPartition1)
     */
    @SuppressWarnings("ConstantConditions")
    private boolean createUpdateFileName(String spKind) {
        @SuppressWarnings("UnusedAssignment") boolean ret = false; //結果
        int retCode; //設定結果

        ComUtil.outputDebug("param spKind=" + spKind);

        //◇更新ファイル名&フルパス作成処理(SP種別("SP2":SubPartition1))
        //更新ファイル名とフルパスの作成を行う。
        //
        //・ファイル名作成
        //  PROXI設定取得で取得した値を元に更新ファイル名を作成する。
        //  APIからの戻り値がERR_FAILEDの場合は以降の処理を実施せず終了(NG)する。
        //  ※取得値を変換した結果、フォーマットの桁に収まらない場合は、
        //    以降の処理を実施せず終了。
        //
        //  【更新ファイル名設定仕様】
        //   フォーマット：cm①②②③③④⑤⑥⑦⑧⑨.img
        //
        //   ・「①: CAN Architecture type」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="CAN_ARCHI"
        VCByte byteCanArchi = new VCByte(); //取得情報
        byte canArchi; //CAN_ARCHI取得値
        retCode = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", byteCanArchi);
        canArchi = byteCanArchi.value; //取得値確保
        ComUtil.outputDebug("getByte(CAN_ARCHI) result=" + retCode + " value=" + canArchi);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //CAN_ARCHI
            ComUtil.outputDebug("CAN_ARCHI get failed");
            ret = false;
            return ret;
        }
        //     ・設定方法：
        //       取得値により以下を設定
        String canArchiStr;
        switch (canArchi) {
            case CAN_ARCHI_TYPE_0:
            case CAN_ARCHI_TYPE_1:
            case CAN_ARCHI_TYPE_2:
            case CAN_ARCHI_TYPE_4:
                //       ・[取得値 = 0x00 or 0x01 or 0x02 or 0x04]
                //         ・固定文字列"a" 設定
                canArchiStr = CAN_ARCHI_SET_FILENAME_A;
                break;
            case CAN_ARCHI_TYPE_3:
                //      ・[取得値 = 0x03]
                //         ・固定文字列"b" 設定
                canArchiStr = CAN_ARCHI_SET_FILENAME_B;
                break;
            default:
                //       ・[その他(デフォルト)]
                //         ・固定文字列"a" 設定
                canArchiStr = CAN_ARCHI_SET_FILENAME_A;
                break;
        }

        //   ・「②: Model Year」
        //     ・データ取得方法
        //       なし
        //
        //     ・設定方法
        //       ・ゼロ固定
        byte modelYear = 0; //Model Year

        //   ・「③: Vehicle line Config(Hex)」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PROXI_VEHICLE_LINE_CONFIGURATION"
        //
        //     ・設定方法
        //       ・取得値を16進文字列で設定
        //         ※a～fは小文字
        //         (例)取得値=0x1aの場合、文字列"1a"を設定
        VCByte byteVehicleLine = new VCByte(); //取得情報
        byte vehicleLine; //PROXI_VEHICLE_LINE_CONFIGURATION
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_VEHICLE_LINE_CONFIGURATION", byteVehicleLine);
        vehicleLine = byteVehicleLine.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_VEHICLE_LINE_CONFIGURATION) result=" + retCode + " value=" + vehicleLine);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_VEHICLE_LINE_CONFIGURATION
            ComUtil.outputDebug("PROXI_VEHICLE_LINE_CONFIGURATION get failed");
            ret = false;
            return ret;
        }

        //   ・「④: Rear View Camera」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PROXI_REAR_VIEW_CAMERA"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteRearViewCam = new VCByte(); //取得情報
        byte rearViewCam; //PROXI_REAR_VIEW_CAMERA
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_REAR_VIEW_CAMERA", byteRearViewCam);
        rearViewCam = byteRearViewCam.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_REAR_VIEW_CAMERA) result=" + retCode + " value=" + rearViewCam);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_REAR_VIEW_CAMERA
            ComUtil.outputDebug("PROXI_REAR_VIEW_CAMERA get failed");
            ret = false;
            return ret;
        }
        if ((rearViewCam < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < rearViewCam)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Rear View Camera out of range:" + rearViewCam);
            ret = false;
            return ret;
        }

        //   ・「⑤: CPAM/CVADAS」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PROXI_CAN_NODE_24"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteCvpmVal = new VCByte(); //取得情報
        byte cvpmVal; //PROXI_CAN_NODE_24
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_CAN_NODE_24", byteCvpmVal);
        cvpmVal = byteCvpmVal.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_CAN_NODE_24) result=" + retCode + " value=" + cvpmVal);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_CAN_NODE_24
            ComUtil.outputDebug("PROXI_CAN_NODE_24 get failed");
            ret = false;
            return ret;
        }
        if ((cvpmVal < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < cvpmVal)) {
            //範囲外エラー
            ComUtil.outputDebug("Error PAM/CVADAS(CAN_NODE24) out of range:" + cvpmVal);
            ret = false;
            return ret;
        }

        //   ・「⑥: Surround View Camera」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PROXI_SURROUND_VIEW_CAMERA"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteSurroundViewCam = new VCByte(); //取得情報
        byte surroundViewCam; //PROXI_SURROUND_VIEW_CAMERA
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_SURROUND_VIEW_CAMERA", byteSurroundViewCam);
        surroundViewCam = byteSurroundViewCam.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_SURROUND_VIEW_CAMERA) result=" + retCode + " value=" + surroundViewCam);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_SURROUND_VIEW_CAMERA
            ComUtil.outputDebug("PROXI_SURROUND_VIEW_CAMERA get failed");
            ret = false;
            return ret;
        }
        if ((surroundViewCam < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < surroundViewCam)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Surround View Camera out of range:" + surroundViewCam);
            ret = false;
            return ret;
        }

        //   ・「⑦: Forward Facing Camera」
        //     ・データ取得方法
        //       なし
        //
        //     ・設定方法
        //       ・ゼロ固定
        byte forwardFacingCam = 0;

        //   ・「⑧: Auxiliary Trailer Camera」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PROXI_AUXILIARY_TRAILER_CAMERA"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteAuxTrCam = new VCByte(); //取得情報
        byte auxTrCam; //PROXI_AUXILIARY_TRAILER_CAMERA
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_AUXILIARY_TRAILER_CAMERA", byteAuxTrCam);
        auxTrCam = byteAuxTrCam.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_AUXILIARY_TRAILER_CAMERA) result=" + retCode + " value=" + auxTrCam);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_AUXILIARY_TRAILER_CAMERA
            ComUtil.outputDebug("PROXI_AUXILIARY_TRAILER_CAMERA get failed");
            ret = false;
            return ret;
        }
        if ((auxTrCam < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < auxTrCam)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Auxiliary Trailer Camera out of range:" + auxTrCam);
            ret = false;
            return ret;
        }

        //   ・「⑨: Trailer Reverse Steering Presence」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PROXI_TRAILER_REVERSE_STEERING_PRESENCE"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteTrRevSteering = new VCByte(); //取得情報
        byte trRevSteering; //PROXI_TRAILER_REVERSE_STEERING_PRESENCE
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_TRAILER_REVERSE_STEERING_PRESENCE", byteTrRevSteering);
        trRevSteering = byteTrRevSteering.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_TRAILER_REVERSE_STEERING_PRESENCE) result=" + retCode + " value=" + trRevSteering);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_TRAILER_HITCH_ASSIST_PRESENCE
            ComUtil.outputDebug("PROXI_TRAILER_REVERSE_STEERING_PRESENCE get failed");
            ret = false;
            return ret;
        }
        if ((trRevSteering < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < trRevSteering)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Trailer Reverse Steering Presence of range:" + trRevSteering);
            ret = false;
            return ret;
        }
        
        
        //  【更新ファイル名設定仕様】
        //   フォーマット：cm①②②③③④⑤⑥⑦⑧⑨.img
        //   ・フルパス作成
        //      格納パスと作成したファイル名を結合しフルパスを作成する
        //      (例)ファイル名:" cma007c100000.img"の場合、フルパス：/vendor/etc/LK_animation/cma007c100000.img
        String fileName; //ファイル名格納領域
        //noinspection UnusedAssignment
        fileName = ""; //初期化

        fileName = String.format(Locale.US, "cm%s%02d%02x%d%d%d%d%d%d.img",
                canArchiStr, modelYear, vehicleLine, rearViewCam, cvpmVal, surroundViewCam, forwardFacingCam, auxTrCam, trRevSteering);

        ComUtil.outputDebug("file name : " + fileName);

        mFilePath = ""; //ファイルパス格納変数初期化
        mFilePath = STORAGE_PATH + fileName;

        //正常終了
        //戻り値に結果OKを設定
        ret = true;
        ComUtil.outputDebug("create file path result : " + mFilePath);

        return ret;
    }

    /**
     * 更新ファイル名&フルパス作成処理(forPNet).
     *
     * @param spKind [in]SubPartition種別("SP2":SubPartition1)
     */
    @SuppressWarnings("ConstantConditions")
    private boolean createUpdateFileNamePnet(String spKind) {
        @SuppressWarnings("UnusedAssignment") boolean ret = false; //結果
        int retCode; //設定結果

        ComUtil.outputDebug("param spKind=" + spKind);

        //◇更新ファイル名&フルパス作成処理(SP種別("SP2":SubPartition1))
        //更新ファイル名とフルパスの作成を行う。
        //
        //・ファイル名作成
        //  PROXI設定取得で取得した値を元に更新ファイル名を作成する。
        //  APIからの戻り値がERR_FAILEDの場合は以降の処理を実施せず終了(NG)する。
        //  ※取得値を変換した結果、フォーマットの桁に収まらない場合は、
        //    以降の処理を実施せず終了。
        //
        //  【更新ファイル名設定仕様】
        //   フォーマット：cm①②②③④⑤⑥⑦.img
        //
        //   ・「①: CAN Architecture type」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="CAN_ARCHI"
        VCByte byteCanArchi = new VCByte(); //取得情報
        byte canArchi; //CAN_ARCHI取得値
        retCode = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", byteCanArchi);
        canArchi = byteCanArchi.value; //取得値確保
        ComUtil.outputDebug("getByte(CAN_ARCHI) result=" + retCode + " value=" + canArchi);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //CAN_ARCHI
            ComUtil.outputDebug("CAN_ARCHI get failed");
            ret = false;
            return ret;
        }
        //     ・設定方法：
        //       取得値により以下を設定
        String canArchiStr;
        switch (canArchi) {
            case CAN_ARCHI_TYPE_0:
            case CAN_ARCHI_TYPE_1:
            case CAN_ARCHI_TYPE_2:
            case CAN_ARCHI_TYPE_4:
                //       ・[取得値 = 0x00 or 0x01 or 0x02 or 0x04]
                //         ・固定文字列"a" 設定
                canArchiStr = CAN_ARCHI_SET_FILENAME_A;
                break;
            case CAN_ARCHI_TYPE_3:
                //      ・[取得値 = 0x03]
                //         ・固定文字列"b" 設定
                canArchiStr = CAN_ARCHI_SET_FILENAME_B;
                break;
            default:
                //       ・[その他(デフォルト)]
                //         ・固定文字列"b" 設定
                canArchiStr = CAN_ARCHI_SET_FILENAME_B;
                break;
        }

        //   ・「②: Vehicle line Config(Hex)」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PNET_PROXI_VEHICLE_LINE"
        //
        //     ・設定方法
        //       ・取得値を16進文字列で設定
        //         ※a～fは小文字
        //         (例)取得値=0x1aの場合、文字列"1a"を設定
        VCByte byteVehicleLine = new VCByte(); //取得情報
        byte vehicleLine; //PNET_PROXI_VEHICLE_LINE
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_VEHICLE_LINE", byteVehicleLine);
        vehicleLine = byteVehicleLine.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_VEHICLE_LINE) result=" + retCode + " value=" + vehicleLine);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_VEHICLE_LINE
            ComUtil.outputDebug("PNET_PROXI_VEHICLE_LINE get failed");
            ret = false;
            return ret;
        }

        //   ・「③: Rear View Camera」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PNET_PROXI_REAR_VIEW_CAMERA"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteRearViewCam = new VCByte(); //取得情報
        byte rearViewCam; //PNET_PROXI_REAR_VIEW_CAMERA
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_REAR_VIEW_CAMERA", byteRearViewCam);
        rearViewCam = byteRearViewCam.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_REAR_VIEW_CAMERA) result=" + retCode + " value=" + rearViewCam);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_REAR_VIEW_CAMERA
            ComUtil.outputDebug("PNET_PROXI_REAR_VIEW_CAMERA get failed");
            ret = false;
            return ret;
        }
        if ((rearViewCam < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < rearViewCam)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Rear View Camera out of range:" + rearViewCam);
            ret = false;
            return ret;
        }

    
        //   ・「④: Digital/Analog」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT"
        //       VehicleConfigManager.getInstance().getString(key)
        //       key="VEHICLE_MODEL""
        //       
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        //        （但し、VEHICLE_MODEL="DT"の場合はゼロ固定)
        //      
        
        byte digiAna = 0; //PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT or 0

        String vehicleModel = "";             //「VehicleModel」取得値
        VCString stringData = new VCString();   // VehicleModel取得情報
        retCode = VehicleConfigManager.getInstance().getString("VEHICLE_MODEL", stringData);
        if (VehicleConfigManager.ERR_FAILED == retCode) {  //・[戻り値=ERR_FAILED]
            ComUtil.outputDebug("VehicleModel get failed");
            ret = false;
            return ret;
        }
        
        vehicleModel = stringData.value;
        
        if(!vehicleModel.equals(VEHICLE_MODEL_DT)){
            // VEHICLE_MODEL="DT" 以外なのでVehicleConfigから取得する。
            VCByte byteDigiAna = new VCByte(); //取得情報
            retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT", byteDigiAna);
            digiAna = byteDigiAna.value; //取得値確保
            ComUtil.outputDebug("getByte(PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT) result=" + retCode + " value=" + digiAna);
            //noinspection deprecation,deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT
                ComUtil.outputDebug("PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT get failed");
                ret = false;
                return ret;
            }
            if ((digiAna < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < digiAna)) {
                //範囲外エラー
                ComUtil.outputDebug("Error RVC PRSNT DIGI REAR VIEW CAMERA PRESNT out of range:" + digiAna);
                ret = false;
                return ret;
            }
        }
        
        //   ・「⑤: CVPAM Presence」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PNET_PROXI_CVPM"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteCvpamPresence = new VCByte(); //取得情報
        byte cvpmVal; //PNET_PROXI_CVPM
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_CVPM", byteCvpamPresence);
        cvpmVal = byteCvpamPresence.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_CVPM) result=" + retCode + " value=" + cvpmVal);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_CVPM
            ComUtil.outputDebug("PNET_PROXI_CVPM get failed");
            ret = false;
            return ret;
        }
        if ((cvpmVal < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < cvpmVal)) {
            //範囲外エラー
            ComUtil.outputDebug("Error CVPAM Presence out of range:" + cvpmVal);
            ret = false;
            return ret;
        }

        //   ・「⑥: Surround View Camera」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       key="PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        VCByte byteSurroundViewCam = new VCByte(); //取得情報
        byte surroundViewCam; //Surround View Camera
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT", byteSurroundViewCam);
        surroundViewCam = byteSurroundViewCam.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT) result=" + retCode + " value=" + surroundViewCam);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT
            ComUtil.outputDebug("PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT get failed");
            ret = false;
            return ret;
        }
        if ((surroundViewCam < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < surroundViewCam)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Surround View Camera out of range:" + surroundViewCam);
            ret = false;
            return ret;
        }

        //   ・「⑦: Option Camera」
        //     ・データ取得方法
        //       以下APIで取得
        //       VehicleConfigManager.getInstance().getByte(key)
        //       bit0 : key="PNET_PROXI_CHMSL_CAMERA"
        //       bit1 : key="PNET_PROXI_AUXILIARY_TRAILER_CAMERA"
        //       bit2 : key="PNET_PROXI_TGWM"
        //       bit3 : key="PNET_PROXI_TRSCM"
        //
        //     ・設定方法
        //       ・取得値を10進1桁で設定
        //// bit0
        VCByte byteBit0 = new VCByte(); //取得情報
        byte bit0; //PNET_PROXI_CHMSL_CAMERA
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_CHMSL_CAMERA", byteBit0);
        bit0 = byteBit0.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_CHMSL_CAMERA:bit0) result=" + retCode + " value=" + bit0);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_CHMSL_CAMERA
            ComUtil.outputDebug("PNET_PROXI_CHMSL_CAMERA:bit0 get failed");
            ret = false;
            return ret;
        }
        if ((bit0 < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < bit0)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Surround View Camera out of range:" + bit0);
            ret = false;
            return ret;
        }

        //// bit1
        VCByte byteBit1 = new VCByte(); //取得情報
        byte bit1; //PNET_PROXI_AUXILIARY_TRAILER_CAMERA
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_AUXILIARY_TRAILER_CAMERA", byteBit1);
        bit1 = byteBit1.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA:bit1) result=" + retCode + " value=" + bit1);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_AUXILIARY_TRAILER_CAMERA
            ComUtil.outputDebug("PNET_PROXI_AUXILIARY_TRAILER_CAMERA:bit1 get failed");
            ret = false;
            return ret;
        }
        if ((bit1 < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < bit1)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Surround View Camera out of range:" + bit1);
            ret = false;
            return ret;
        }

        //// bit2
        VCByte byteBit2 = new VCByte(); //取得情報
        byte bit2; //PNET_PROXI_TGWM
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_TGWM", byteBit2);
        bit2 = byteBit2.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_TGWM:bit2) result=" + retCode + " value=" + bit2);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_TGWM
            ComUtil.outputDebug("PNET_PROXI_TGWM:bit2 get failed");
            ret = false;
            return ret;
        }
        if ((bit2 < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < bit2)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Surround View Camera out of range:" + bit0);
            ret = false;
            return ret;
        }

        //// bit3
        VCByte byteBit3 = new VCByte(); //取得情報
        byte bit3; //PNET_PROXI_TRSCM
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_TRSCM", byteBit3);
        bit3 = byteBit3.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_TRSCM:bit3) result=" + retCode + " value=" + bit3);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_TRSCM
            ComUtil.outputDebug("PNET_PROXI_TRSCM:bit3 get failed");
            ret = false;
            return ret;
        }
        if ((bit3 < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < bit3)) {
            //範囲外エラー
            ComUtil.outputDebug("Error Surround View Camera out of range:" + bit3);
            ret = false;
            return ret;
        }
        
        /// bit演算
        byte optionCamera = 0;
        if( bit0 != 0 ){
            optionCamera += 1;
        }
        if( bit1 != 0 ){
            optionCamera += 2;
        }
        if( bit2 != 0 ){
            optionCamera += 4;
        }
        if( bit3 != 0 ){
            optionCamera += 8;
        }

        //  【更新ファイル名設定仕様】
        //   フォーマット：cm①②②③④⑤⑥⑦.img
        //   ・フルパス作成
        //      格納パスと作成したファイル名を結合しフルパスを作成する
        //      (例)ファイル名:" cmb290101.img"の場合、フルパス：/vendor/etc/LK_animation/cmb290101.img
        String fileName; //ファイル名格納領域
        //noinspection UnusedAssignment
        fileName = ""; //初期化

        fileName = String.format(Locale.US, "cm%s%02x%d%d%d%d%x.img",
                canArchiStr, vehicleLine, rearViewCam, digiAna, cvpmVal, surroundViewCam, optionCamera);

        ComUtil.outputDebug("file name : " + fileName);

        mFilePath = ""; //ファイルパス格納変数初期化
        mFilePath = STORAGE_PATH + fileName;

        //正常終了
        //戻り値に結果OKを設定
        ret = true;
        ComUtil.outputDebug("create file path result : " + mFilePath);

        return ret;
    }
}
