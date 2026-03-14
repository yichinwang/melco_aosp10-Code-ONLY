/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.io.File;
import java.util.Locale;

public class ComScreenFunction {
    //定数
    private static final String STORAGE_PATH = "/vendor/etc/BootAnimation/"; //格納パス

    private static final String UPDATE_FILE_KIND_SS = "sp"; //更新ファイル種別 : SplashScreen
    private static final String UPDATE_FILE_KIND_SA = "st"; //更新ファイル種別 : StartupAnimation

    private static final int UPDATE_FILE_FIXED_ZERO = 0; //ファイル名生成:0固定値
	private static final int UPDATE_FILE_FIXED_UNBRANDED = 99; // ファイル名生成:99固定値(Unbranded)
    private static final int UPDATE_FILE_ONE_DIGIT_MIN = 0; //ファイル名生成:10進一桁最小値
    private static final int UPDATE_FILE_ONE_DIGIT_MAX = 9; //ファイル名生成:10進一桁最大値
    private static final int UPDATE_FILE_TWO_DIGIT_MIN = 0; //ファイル名生成:10進二桁最小値
    private static final int UPDATE_FILE_TWO_DIGIT_MAX = 99; //ファイル名生成:10進二桁最大値

    private static final int UPDATE_FILE_NAME_SIZE = 12; //ファイル名サイズ(拡張子含む)
    private static final int UPDATE_FILE_KIND_SIZE = 2; //ファイル種別サイズ
    private static final int UPDATE_FILE_BRAND_SIZE = 2; //BRANDサイズ

    private static final String UPDATE_FILE_BRAND_FIAT             = "01"; //BRAND=Fiat
    private static final String UPDATE_FILE_BRAND_RAM              = "11"; //BRAND=RAM
    private static final String UPDATE_FILE_BRAND_JEEP             = "10"; //BRAND=Jeep
    private static final String UPDATE_FILE_BRAND_DODGE            = "09"; //BRAND=Dodge
    private static final String UPDATE_FILE_BRAND_CHRYSLER         = "08"; //BRAND=Chrysler
    private static final String UPDATE_FILE_BRAND_FIATPROFESSIONAL = "04"; //BRAND=FiatProfessional
    private static final String UPDATE_FILE_BRAND_ABARTH           = "05"; //BRAND=Abarth
    private static final String UPDATE_FILE_BRAND_LANCIA           = "02"; //BRAND=Lancia
    private static final String UPDATE_FILE_BRAND_ALFAROMEO        = "03"; //BRAND=AlfaRomeo
    private static final String UPDATE_FILE_BRAND_MASERATI         = "06"; //BRAND=Maserati
    private static final String UPDATE_FILE_BRAND_FORD             = "15"; //BRAND=Ford

    private static final int SENDMESSAGE_RESULT_SUCCESS = 0; //sendMessage結果:正常
    private static final int SENDMESSAGE_RESULT_FAILED = -1; //sendMessage結果:異常

    private static final int SCREENUPDATE_CRC_CHECK_MAX_EXEC_CNT = 2; //CRC Check最大実行回数
    private static final int SCREENUPDATE_UPDATE_MAX_EXEC_CNT = 2; //Screen更新最大実行回数

    
    //VehicleConfigManager-STARTUP_ANIMATION_SELECTIONの設定値
    public static final int STARTUP_ANIM_SEL_FOLLOW_VEHICLE_BRAND = 0;
    public static final int STARTUP_ANIM_SEL_FIAT_LATAM = 1;
    public static final int STARTUP_ANIM_SEL_ABARTH_ANIM = 2;
    
    //VehicleConfigManager-CAN_ARCHI設定値
    private static final byte CAN_ARCHI_ATL_LO = 0x00;                              //AtlLo
    private static final byte CAN_ARCHI_ATL_MI = 0x01;                              //AtlMi
    private static final byte CAN_ARCHI_ATL_HI = 0x02;                              //AtlHi
    private static final byte CAN_ARCHI_PNET   = 0x03;                              //Pnet
    private static final byte CAN_ARCHI_CUSW   = 0x04;                              //CUSW
    private static final byte CAN_ARCHI_NA     = 0x05;                              //N/A

    //メンバ変数
    private String mFilePath; //更新ファイル名&フルパス

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComScreenFunction M_THISINSTANCE = new ComScreenFunction();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note           インスタンス化禁止
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComScreenFunction() {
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
    public static ComScreenFunction getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * Screen更新処理.
     *
     * @param isCheck [in]CRC Check有無
     * @param screenKind [in]Screen種別("SS":SplashScreen or "SA":StartupAnimation))
     */
    @SuppressWarnings("ConstantConditions")
    public boolean requestScreenUpdate(boolean isCheck, String screenKind) {
        boolean ret; //結果

        ComUtil.outputDebug("param isCheck=" + isCheck + " screenKind=" + screenKind);

        //◇Screen更新処理(CRC Check有無, Screen種別("SS":SplashScreen or "SA":StartupAnimation))
        //・Screen種別チェック
        switch (screenKind) {
            case ComDefine.COM_DIAG_SCREEN_KIND_SS:
            case ComDefine.COM_DIAG_SCREEN_KIND_SA:
                //・[Screen種別が"SS"または"SA"]
                //    ・以降の処理を継続する
                break;
            default:
                //    ・[Screen種別が"SS"または"SA"以外]
                //        ・以降の処理実施せず終了(NGリターン)
                ComUtil.outputDebug("Error illegal screenKind : " + screenKind);
                ret = false;
                return ret;
        }

        //・更新ファイル名&フルパス作成処理実施(Screen種別)
        boolean createRes; //更新ファイル名&フルパス作成処理結果
        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合
            createRes = createUpdateFileNamePnet(screenKind);
        } else {
            // PNet以外の場合
            createRes = createUpdateFileName(screenKind);
        }
        if (!createRes) {
            //    ・[結果 = NG]
            //        以降の処理実施せず終了(NGリターン)
            ComUtil.outputDebug("Error createUpdateFileName failed.");
            ret = false;
            return ret;
        }

        //・[CRC Check有無 = 有]
        //    ・CRC Checkの前に現在HUに書き込まれているファイル名とPROXIから作成したファイル名が同じかをチェックする。
        //       - 同じ場合：CRC Checkを継続する。
        //       - 異なる場合：CRC Checkを行わずUpdate処理を実施する
        //    ・CRC Check←→DiagDaemon
        //      int sendMessage("request_check_SSSAdata:Screen種別")
        if (isCheck) {
            if(isCheckSameFileName(screenKind)){
                int i; //ループカウント
                String paramStr; //sendMessageパラメータ文字列
                paramStr = "request_check_SSSAdata:" + screenKind;
                int result = SENDMESSAGE_RESULT_FAILED; //CRC Check結果
                for (i = 0; i < SCREENUPDATE_CRC_CHECK_MAX_EXEC_CNT; i++) {
                    ComUtil.outputDebug("Start CRC Check : " + paramStr);
                    result = ComDiagJni.getInstance().jni_sendMessage(paramStr);
                    ComUtil.outputDebug("CRC Check Result : " + result);
                    if (result == SENDMESSAGE_RESULT_SUCCESS) {
                        //[戻り値 = 正常(0)]
                        break;
                    } else {
                        //[戻り値 != 正常(0)]
                        //リトライ実施(最大1回。インターバルなし(連続実施))。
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
                    //    ・[戻り値 != 正常(0)]
                    //            リトライオーバー時は更新ファイル名&フルパス作成処理へ移行。
                    ComUtil.outputDebug("Process Continuation. Next create filePath.");
                }
            }
        }

        //・更新ファイル存在チェック
        //    標準API File.existsにて存在チェック(作成したフルパス指定)
        boolean fileRet; //ファイル存在チェック結果
        File file; //Fileクラス
        file = new File(mFilePath);
        fileRet = file.exists();
        ComUtil.outputDebug("File.exists[" + mFilePath + "] result = " + fileRet);
        if (!fileRet) {
            //    ・[結果 = NG]
            //        以降の処理実施せず終了(NGリターン)
            ComUtil.outputDebug("Error file exists failed");
            ret = false;
            return ret;
        }

        //・Screen更新
        //    ・FunctionName設定
        String updateParamStr; //Screen更新用パラメータ文字列
        if (screenKind.equals(ComDefine.COM_DIAG_SCREEN_KIND_SS)) {
            //        ・[Screen種別 = "SS"]
            //            ・FunctionName = "requestUpdate_Splash"
            updateParamStr = "requestUpdate_Splash:" +  mFilePath;
        } else {
            //        ・[その他]
            //            ・FunctionName = "requestUpdate_StartupAnime"
            updateParamStr = "requestUpdate_StartupAnime:" +  mFilePath;
        }

        //    ・Screen更新実施
        //      int sendMessage( FunctionName:フルパス)
        int j; //ループカウント
        int updateRes = SENDMESSAGE_RESULT_FAILED; //Screen更新結果
        for (j = 0; j < SCREENUPDATE_UPDATE_MAX_EXEC_CNT; j++) {
            ComUtil.outputDebug("Start Screen Update : " + updateParamStr);
            updateRes = ComDiagJni.getInstance().jni_sendMessage(updateParamStr);
            ComUtil.outputDebug("Screen Update result : " + updateRes);
            if (updateRes == SENDMESSAGE_RESULT_SUCCESS) {
                //        ・[戻り値 = 正常(0)]
                break;
            } else {
                //        ・[戻り値 != 正常(0)]
                //            リトライ実施(最大1回。インターバルなし(連続実施))。
                ComUtil.outputDebug("Screen Update Error");
            }
        }

        //Screen更新結果確認
        if (updateRes == SENDMESSAGE_RESULT_SUCCESS) {
            //        ・[戻り値 = 正常(0)]
            //            終了(OKリターン)
            ret = true;
            ComUtil.outputDebug("Process end. Screen Update OK(" + j + ")");
        } else {
            //        ・[戻り値 != 正常(0)]
            //            リトライオーバー時は終了(NGリターン)。
            ret = false;
            ComUtil.outputDebug("Process end. Screen Update NG");
        }

        ComUtil.outputDebug("Proc Result=" + ret);
        return ret;
    }

    /**
     * 更新ファイル名&フルパス作成処理.
     *
     * @param screenKind [in]Screen種別("SS":SplashScreen or "SA":StartupAnimation)
     */
    @SuppressWarnings("ConstantConditions")
    private boolean createUpdateFileName(String screenKind) {
        @SuppressWarnings("UnusedAssignment") boolean ret = false; //結果
        int retCode; //設定結果

        ComUtil.outputDebug("param screenKind=" + screenKind);

        //更新ファイル名とフルパスの作成を行う。
        //
        //◇PROXI設定取得←→VehicleConfigManager
        //    以下3つのPROXI設定を取得する。
        //    いずれか1つでもAPIからの戻り値がERR_FAILEDの場合は以降の処理を実施せず終了(NG)する。
        //
        //    ◇使用API:VehicleConfigManager.getInstance().getByte(key)
        //    ◇実施Key
        //        ・key = "PROXI_BRAND_CONFIGURATION_2"
        //        ・key = "PROXI_AUDIO_BRAND"
        //        ・key = "PROXI_SDARS_PRESENCE"
        //

        //VehicleConfig取得(PROXI_BRAND_CONFIGURATION_2)←→VehicleConfigManager
        VCByte byteBrandConf2 = new VCByte(); //取得情報
        byte brandConf2; //PROXI_BRAND_CONFIGURATION_2取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_BRAND_CONFIGURATION_2", byteBrandConf2);
        brandConf2 = byteBrandConf2.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_BRAND_CONFIGURATION_2) result=" + retCode + " value=" + brandConf2);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_BRAND_CONFIGURATION_2取得失敗
            ComUtil.outputDebug("PROXI_BRAND_CONFIGURATION_2 get failed");
            ret = false;
            return ret;
        }

        //取得値が0x00(Automatic)の場合、0x01(Fiat)に置き換える
        if (ComDefine.COM_VEHICLE_CONF_BRAND_AUTOMATIC == brandConf2) {
            brandConf2 = ComDefine.COM_VEHICLE_CONF_BRAND_FIAT;
            ComUtil.outputDebug("PROXI_BRAND_CONFIGURATION_2 is Automatic(replace=>Fiat)");
        }

        //VehicleConfig取得(PROXI_AUDIO_BRAND)←→VehicleConfigManager
        VCByte byteAudioBrand = new VCByte(); //取得情報
        byte audioBrand; //PROXI_AUDIO_BRAND取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_AUDIO_BRAND", byteAudioBrand);
        audioBrand = byteAudioBrand.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_AUDIO_BRAND) result=" + retCode + " value=" + audioBrand);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_AUDIO_BRAND取得失敗
            ComUtil.outputDebug("PROXI_AUDIO_BRAND get failed");
            ret = false;
            return ret;
        }

        //VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        VCByte byteSdarsPresence = new VCByte(); //取得情報
        byte sdarsPresence; //PROXI_SDARS_PRESENCE取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_SDARS_PRESENCE", byteSdarsPresence);
        sdarsPresence = byteSdarsPresence.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_SDARS_PRESENCE) result=" + retCode + " value=" + sdarsPresence);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PROXI_SDARS_PRESENCE取得失敗
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE get failed");
            ret = false;
            return ret;
        }

        //VehicleConfig取得(CAN_ARCHI)←→VehicleConfigManager
        VCByte byteCanArchi = new VCByte(); //取得情報
        byte canArchi; //CAN Archi取得値
        retCode = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", byteCanArchi);
        canArchi = byteCanArchi.value; //取得値確保
        ComUtil.outputDebug("getByte(CAN_ARCHI) result=" + retCode + " value=" + canArchi);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //CAN_ARCHI取得失敗
            ComUtil.outputDebug("CAN_ARCHI get failed");
            ret = false;
            return ret;
        }

        //Special animation No.の設定
        String specialAnimNo = "";
        if(canArchi == CAN_ARCHI_ATL_MI){
            VCInt intStartupAnimationSelection = new VCInt(); //取得情報
            int startupAnimationSelection; //STARTUP_ANIMATION_SELECTION取得値
            //VehicleConfig取得(STARTUP_ANIMATION_SELECTION)←→VehicleConfigManager
            retCode = VehicleConfigManager.getInstance().getInt("STARTUP_ANIMATION_SELECTION", intStartupAnimationSelection);
            startupAnimationSelection = intStartupAnimationSelection.value; //取得値確保
            ComUtil.outputDebug("getByte(STARTUP_ANIMATION_SELECTION) result=" + retCode + " value=" + intStartupAnimationSelection);
            //noinspection deprecation,deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //STARTUP_ANIMATION_SELECTION取得失敗
                ComUtil.outputDebug("STARTUP_ANIMATION_SELECTION get failed");
                ret = false;
                return ret;
            }
            
            if(startupAnimationSelection == STARTUP_ANIM_SEL_FIAT_LATAM){
                specialAnimNo = "01";
                brandConf2 = ComDefine.COM_VEHICLE_CONF_BRAND_FIAT;
            }
        }

        //◇ファイル名作成
        //    PROXI設定取得で取得した値を元に更新ファイル名を作成する。
        String fileName; //ファイル名格納領域
        //noinspection UnusedAssignment
        fileName = ""; //初期化

        int displayResolution;
        switch (screenKind) {
            case ComDefine.COM_DIAG_SCREEN_KIND_SS: //SplashScreen
                //各データ範囲チェック
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PROXI_BRAND_CONFIGURATION_2"
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進2桁ゼロパティング
                if ((brandConf2 < UPDATE_FILE_TWO_DIGIT_MIN) || (UPDATE_FILE_TWO_DIGIT_MAX < brandConf2)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error VC_VEH_BRAND out of range:" + brandConf2);
                    ret = false;
                    return ret;
                }
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PROXI_AUDIO_BRAND"
                //          ・設定方法：
                //              ・SplashScreen:                            取得値を10進1桁
                if ((audioBrand < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < audioBrand)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error Splashscreen_Type out of range:" + audioBrand);
                    ret = false;
                    return ret;
                }
                //        ◇「④:SDARS_Presence」
                //          ・使用データ：key="PROXI_SDARS_PRESENCE"の取得値
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進1桁
                if ((sdarsPresence < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < sdarsPresence)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error PROXI_SDARS_Presence out of range:" + sdarsPresence);
                    ret = false;
                    return ret;
                }

                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・SplashScreen:     使用データを10進1桁
                //              ・StartupAnimation: 使用データを10進1桁
                displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize();
                switch (displayResolution) {
                    case ComDefine.COM_SCREENSIZE_7INCH: //0 (7inch)
                    case ComDefine.COM_SCREENSIZE_8_4INCH: //1 (8.4inch)
                    case ComDefine.COM_SCREENSIZE_10_25INCH: //2 (10.25inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH: //3 (10.1inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH_PORTRAIT: //4 (10.1inch(portrait))
                        break;
                    default: //上記以外(初期値(-1)もしくは範囲外)
                        //範囲外エラー
                        ComUtil.outputDebug("Error Display resolution out of range:" + displayResolution);
                        ret = false;
                        return ret;
                }

                //    【更新ファイル名設定仕様】
                //        フォーマット：XX①①②③④⑤⑥.img
                //
                //        ◇「XX:更新ファイル種別」
                //          ・設定方法：
                //              ・SplashScreen:    "sp"固定
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PROXI_BRAND_CONFIGURATION_2"
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進2桁ゼロパティング
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PROXI_AUDIO_BRAND"
                //          ・設定方法：
                //              ・SplashScreen:                            取得値を10進1桁
                //        ◇「③:VC_SRT_PRSNT」
                //          ・設定方法：
                //              ・SplashScreen:    0固定
                //        ◇「④:SDARS_Presence」
                //          ・使用データ：key="PROXI_SDARS_PRESENCE"の取得値
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進1桁
                //
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・SplashScreen:     使用データを10進1桁
                //              ・StartupAnimation: 使用データを10進1桁
                //
                //        ◇「⑥: Special Animation No.」
                //          ・使用データ：ME_VEHICLE_LINE_CONFIGURATIONにより判定された[specialAnimNo]に格納された文字列
                //          ・設定方法：
                //              ・SplashScreen:    specialAnimNoに設定された文字列を変換なしで使用
                //
                //       ※取得値を変換した結果、フォーマットの桁に収まらない場合は、以降の処理を実施せず終了。
                fileName = String.format(Locale.US, "%s%02d%d%d%d%d%s.img",
                        UPDATE_FILE_KIND_SS,
                        brandConf2, audioBrand,
                        UPDATE_FILE_FIXED_ZERO,
                        sdarsPresence,
                        displayResolution,
                        specialAnimNo);
                break;
            case ComDefine.COM_DIAG_SCREEN_KIND_SA: //StartupAnimation
                //各データ範囲チェック
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PROXI_BRAND_CONFIGURATION_2"
                //          ・設定方法：
                //              ・StartupAnimation:    取得値を10進2桁ゼロパティング
                if ((brandConf2 < UPDATE_FILE_TWO_DIGIT_MIN) || (UPDATE_FILE_TWO_DIGIT_MAX < brandConf2)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error VC_VEH_BRAND out of range:" + brandConf2);
                    ret = false;
                    return ret;
                }
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・SplashScreen:     使用データを10進1桁
                //              ・StartupAnimation: 使用データを10進1桁
                displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize();
                switch (displayResolution) {
                    case ComDefine.COM_SCREENSIZE_7INCH: //0 (7inch)
                    case ComDefine.COM_SCREENSIZE_8_4INCH: //1 (8.4inch)
                    case ComDefine.COM_SCREENSIZE_10_25INCH: //2 (10.25inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH: //3 (10.1inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH_PORTRAIT: //4 (10.1inch(portrait))
                        break;
                    default: //上記以外(初期値(-1)もしくは範囲外)
                        //範囲外エラー
                        ComUtil.outputDebug("Error Display resolution out of range:" + displayResolution);
                        ret = false;
                        return ret;
                }

                //    【更新ファイル名設定仕様】
                //        フォーマット：XX①①②③④⑤⑥.img
                //
                //        ◇「XX:更新ファイル種別」
                //          ・設定方法：
                //              ・StartupAnimation:    "st"固定
                //
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PROXI_BRAND_CONFIGURATION_2"
                //          ・設定方法：
                //              ・StartupAnimation:    取得値を10進2桁ゼロパティング
                //
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PROXI_AUDIO_BRAND"
                //          ・設定方法：
                //              ・StartupAnimation:                        0固定
                //        ◇「③:VC_SRT_PRSNT」
                //          ・設定方法：
                //              ・StartupAnimation:    0固定
                //
                //        ◇「④:SDARS_Presence」
                //          ・使用データ：key="PROXI_SDARS_PRESENCE"の取得値
                //          ・設定方法：
                //              ・StartupAnimation:    0固定
                //
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・StartupAnimation: 使用データを10進1桁
                //
                //        ◇「⑥: Special Animation No.」
                //          ・使用データ：ME_VEHICLE_LINE_CONFIGURATIONにより判定された[specialAnimNo]に格納された文字列
                //          ・設定方法：
                //              ・StartupAnimation:    specialAnimNoに設定された文字列を変換なしで使用
                //
                //       ※取得値を変換した結果、フォーマットの桁に収まらない場合は、以降の処理を実施せず終了。
                fileName = String.format(Locale.US, "%s%02d%d%d%d%d%s.img",
                        UPDATE_FILE_KIND_SA,
                        brandConf2,
                        UPDATE_FILE_FIXED_ZERO,
                        UPDATE_FILE_FIXED_ZERO,
                        UPDATE_FILE_FIXED_ZERO,
                        displayResolution,
                        specialAnimNo);

                break;
            default: //上記以外
                ComUtil.outputDebug("illegal screen kind : " + screenKind);
                ret = false;
                return ret;
        }
        ComUtil.outputDebug("file name : " + fileName);
        //
        //◇フルパス作成
        //    格納パスと作成したファイル名を結合しフルパスを作成する
        //
        //    (例)ファイル名:"sp010003.img"の場合、フルパス：/vendor/etc/BootAnimation/sp010003.img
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
     * @param screenKind [in]Screen種別("SS":SplashScreen or "SA":StartupAnimation)
     */
    @SuppressWarnings("ConstantConditions")
    private boolean createUpdateFileNamePnet(String screenKind) {
        @SuppressWarnings("UnusedAssignment") boolean ret = false; //結果
        int retCode; //設定結果

        ComUtil.outputDebug("param screenKind=" + screenKind);

        //更新ファイル名とフルパスの作成を行う。
        //
        //◇PROXI設定取得←→VehicleConfigManager
        //    以下3つのPROXI設定を取得する。
        //    いずれか1つでもAPIからの戻り値がERR_FAILEDの場合は以降の処理を実施せず終了(NG)する。
        //
        //    ◇使用API:VehicleConfigManager.getInstance().getByte(key)
        //    ◇実施Key
        //        ・key = "PNET_PROXI_VEHICLE_BRAND"
        //        ・key = "PNET_PROXI_SPLASH_SCREEN_TYPE"
        //        ・key = "PNET_PROXI_SRT_VEHICLE"
        //

        //VehicleConfig取得(PNET_PROXI_VEHICLE_BRAND)←→VehicleConfigManager
        VCByte byteVehicleBrand = new VCByte(); //取得情報
        byte vehicleBrand; //PNET_PROXI_VEHICLE_BRAND取得値
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_VEHICLE_BRAND", byteVehicleBrand);
        vehicleBrand = byteVehicleBrand.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_VEHICLE_BRAND) result=" + retCode + " value=" + vehicleBrand);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_VEHICLE_BRAND取得失敗
            ComUtil.outputDebug("PNET_PROXI_VEHICLE_BRAND get failed");
            ret = false;
            return ret;
        }

        //Brand情報をPNet用に変換
        switch(vehicleBrand){
            case 0:  // Unbranded(Automatic) : Unbrandedは許容しないためDEFAULT_UCONNECTを設定する。(Sys3仕様書 [*3])
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_DEFAULT_UCONNECT;
                break;
            case 1:  // CHRYSLER
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_CHRYSLER;
                break;
            case 2:  // DODGE
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_DODGE;
                break;
            case 3:  // JEEP
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_JEEP;
                break;
            case 8:  // ALPHA
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_ALFAROMEO;
                break;
            case 9:  // FIAT
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_FIAT;
                break;
            case 10: // LANCIA
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_LANCIA;
                break;
            case 11:  // MASERATI
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_MASERATI;
                break;
            case 12:  // RAM
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_RAM;
                break;
            default:  // 想定外
                ComUtil.outputDebug("Unexpected brand = " + vehicleBrand);
                vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_DEFAULT_UCONNECT;
                break;
        }
            

        //VehicleConfig取得(PNET_PROXI_SPLASH_SCREEN_TYPE)←→VehicleConfigManager
        VCByte byteSplashScreenType = new VCByte(); //取得情報
        byte splashScreenType; //PNET_PROXI_SPLASH_SCREEN_TYPE取得値
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_SPLASH_SCREEN_TYPE", byteSplashScreenType);
        splashScreenType = byteSplashScreenType.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_SPLASH_SCREEN_TYPE) result=" + retCode + " value=" + splashScreenType);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_SPLASH_SCREEN_TYPE取得失敗
            ComUtil.outputDebug("PNET_PROXI_SPLASH_SCREEN_TYPE get failed");
            ret = false;
            return ret;
        }

        //VehicleConfig取得(PNET_PROXI_SRT_VEHICLE)←→VehicleConfigManager
        VCByte byteSrtVehicle = new VCByte(); //取得情報
        byte srtVehicle; //PNET_PROXI_SRT_VEHICLE取得値
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_SRT_VEHICLE", byteSrtVehicle);
        srtVehicle = byteSrtVehicle.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_SRT_VEHICLE) result=" + retCode + " value=" + srtVehicle);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //PNET_PROXI_SRT_VEHICLE取得失敗
            ComUtil.outputDebug("PNET_PROXI_SRT_VEHICLE get failed");
            ret = false;
            return ret;
        }
        
        //VehicleConfig取得(ME_SDARS_PRESENCE)←→VehicleConfigManager
        VCByte byteSdarsPresence = new VCByte(); //取得情報
        byte sdarsPresence; //ME_SDARS_PRESENCE取得値
        retCode = VehicleConfigManager.getInstance().getByte("ME_SDARS_PRESENCE", byteSdarsPresence);
        ComUtil.outputDebug("getByte(ME_SDARS_PRESENCE) result=" + retCode + " value=" + byteSdarsPresence.value);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //ME_SDARS_PRESENCE取得失敗
            ComUtil.outputDebug("ME_SDARS_PRESENCE get failed");
            ret = false;
            return ret;
        }
        if ((byteSdarsPresence.value == 1) || (byteSdarsPresence.value == 2)) {
            // value = 1(X40) or 2(X28) = 1(Present)
            sdarsPresence = 1;
        } else {
            // 上記以外 = 0(Absent)
            sdarsPresence = 0;
        }


        //◇ファイル名作成
        //    PROXI設定取得で取得した値を元に更新ファイル名を作成する。
        String fileName; //ファイル名格納領域
        //noinspection UnusedAssignment
        fileName = ""; //初期化

        int displayResolution;
        switch (screenKind) {
            case ComDefine.COM_DIAG_SCREEN_KIND_SS: //SplashScreen
                //各データ範囲チェック
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PNET_PROXI_VEHICLE_BRAND"
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進2桁ゼロパティング
                if ((vehicleBrand < UPDATE_FILE_TWO_DIGIT_MIN) || (UPDATE_FILE_TWO_DIGIT_MAX < vehicleBrand)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error VC_VEH_BRAND out of range:" + vehicleBrand);
                    ret = false;
                    return ret;
                }
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PNET_PROXI_SPLASH_SCREEN_TYPE"
                //          ・設定方法：
                //              ・SplashScreen:                            取得値を10進1桁
                if ((splashScreenType < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < splashScreenType)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error Splashscreen_Type out of range:" + splashScreenType);
                    ret = false;
                    return ret;
                }
                //        ◇「③:VC_SRT_PRSNT」
                //          ・使用データ：key="PNET_PROXI_SRT_VEHICLE"の取得値
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進1桁
                if ((srtVehicle < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < srtVehicle)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error VC_SRT_PRSNT out of range:" + srtVehicle);
                    ret = false;
                    return ret;
                }
                //        ◇「④:SiriusXM」
                //          ・使用データ：key="ME_SDARS_PRESENCE"の取得値を変換
                //          ・設定方法：
                //              ・SplashScreen:    変換値を10進1桁
                if ((sdarsPresence < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < sdarsPresence)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error sdarsPresence out of range:" + sdarsPresence);
                    ret = false;
                    return ret;
                }
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・SplashScreen:     使用データを10進1桁
                //              ・StartupAnimation: 使用データを10進1桁
                displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize();
                switch (displayResolution) {
                    case ComDefine.COM_SCREENSIZE_7INCH: //0 (7inch)
                    case ComDefine.COM_SCREENSIZE_8_4INCH: //1 (8.4inch)
                    case ComDefine.COM_SCREENSIZE_10_25INCH: //2 (10.25inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH: //3 (10.1inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH_PORTRAIT: //4 (10.1inch(portrait))
                        break;
                    default: //上記以外(初期値(-1)もしくは範囲外)
                        //範囲外エラー
                        ComUtil.outputDebug("Error Display resolution out of range:" + displayResolution);
                        ret = false;
                        return ret;
                }

                //    【更新ファイル名設定仕様】
                //        フォーマット：XX①①②③④⑤.img
                //
                //        ◇「XX:更新ファイル種別」
                //          ・設定方法：
                //              ・SplashScreen:    "sp"固定
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PNET_PROXI_VEHICLE_BRAND"
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進2桁ゼロパティング
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PNET_PROXI_SPLASH_SCREEN_TYPE"
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進1桁
                //        ◇「③:VC_SRT_PRSNT」
                //          ・使用データ：key="PNET_PROXI_SRT_VEHICLE"の取得値
                //          ・設定方法：
                //              ・SplashScreen:    取得値を10進1桁
                //        ◇「④:SDARS_Presence」
                //          ・使用データ：key="ME_SDARS_PRESENCE"の取得値を変換した値
                //          ・設定方法：
                //              ・SplashScreen:    変換値を10進1桁
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・SplashScreen:     使用データを10進1桁
                //
                //       ※取得値を変換した結果、フォーマットの桁に収まらない場合は、以降の処理を実施せず終了。
                fileName = String.format(Locale.US, "%s%02d%d%d%d%d.img",
                        UPDATE_FILE_KIND_SS,
                        vehicleBrand, 
                        splashScreenType,
                        srtVehicle,
                        sdarsPresence,
                        displayResolution);
                break;
            case ComDefine.COM_DIAG_SCREEN_KIND_SA: //StartupAnimation
                if( splashScreenType != 0 ){
                    // Sys3仕様書 [*2]
                    vehicleBrand = 0;
                }
                //各データ範囲チェック
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PNET_PROXI_VEHICLE_BRAND"
                //          ・設定方法：
                //              ・StartupAnimation:    取得値を10進2桁ゼロパティング
                if ((vehicleBrand < UPDATE_FILE_TWO_DIGIT_MIN) || (UPDATE_FILE_TWO_DIGIT_MAX < vehicleBrand)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error VC_VEH_BRAND out of range:" + vehicleBrand);
                    ret = false;
                    return ret;
                }
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PNET_PROXI_SPLASH_SCREEN_TYPE"
                //          ・設定方法：
                //              ・StartupAnimation:    取得値を10進1桁
                if ((splashScreenType < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < splashScreenType)) {
                    //範囲外エラー
                    ComUtil.outputDebug("Error Splashscreen_Type out of range:" + splashScreenType);
                    ret = false;
                    return ret;
                }
                if(splashScreenType != 0){
                    vehicleBrand = ComDefine.COM_VEHICLE_CONF_BRAND_AUTOMATIC;
                }
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・StartupAnimation: 使用データを10進1桁
                displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize();
                switch (displayResolution) {
                    case ComDefine.COM_SCREENSIZE_7INCH: //0 (7inch)
                    case ComDefine.COM_SCREENSIZE_8_4INCH: //1 (8.4inch)
                    case ComDefine.COM_SCREENSIZE_10_25INCH: //2 (10.25inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH: //3 (10.1inch)
                    case ComDefine.COM_SCREENSIZE_10_1INCH_PORTRAIT: //4 (10.1inch(portrait))
                        break;
                    default: //上記以外(初期値(-1)もしくは範囲外)
                        //範囲外エラー
                        ComUtil.outputDebug("Error Display resolution out of range:" + displayResolution);
                        ret = false;
                        return ret;
                }

                //    【更新ファイル名設定仕様】
                //        フォーマット：XX①①②③④⑤.img
                //
                //        ◇「XX:更新ファイル種別」
                //          ・設定方法：
                //              ・StartupAnimation:    "st"固定
                //
                //        ◇「①:VC_VEH_BRAND」
                //          ・使用データ：key="PNET_PROXI_VEHICLE_BRAND"
                //          ・設定方法：
                //              ・StartupAnimation:    取得値を10進2桁ゼロパティング
                //
                //        ◇「②:Splashscreen_Type」
                //          ・使用データ：key="PNET_PROXI_SPLASH_SCREEN_TYPE"
                //          ・設定方法：
                //              ・StartupAnimation:    取得値を10進1桁
                //        ◇「③:VC_SRT_PRSNT」
                //          ・設定方法：
                //              ・StartupAnimation:    0固定
                //
                //        ◇「④:SDARS_Presence」
                //          ・設定方法：
                //              ・StartupAnimation:    0固定
                //
                //        ◇「⑤: Display resolution」
                //          ・使用データ：内部管理している画面サイズ(0-4)
                //          ・設定方法：
                //              ・StartupAnimation: 使用データを10進1桁
                //
                //       ※取得値を変換した結果、フォーマットの桁に収まらない場合は、以降の処理を実施せず終了。
                fileName = String.format(Locale.US, "%s%02d%d%d%d%d.img",
                        UPDATE_FILE_KIND_SA,
                        vehicleBrand,
                        splashScreenType,
                        UPDATE_FILE_FIXED_ZERO,
                        UPDATE_FILE_FIXED_ZERO,
                        displayResolution);
                break;
            default: //上記以外
                ComUtil.outputDebug("illegal screen kind : " + screenKind);
                ret = false;
                return ret;
        }
        ComUtil.outputDebug("file name : " + fileName);
        //
        //◇フルパス作成
        //    格納パスと作成したファイル名を結合しフルパスを作成する
        //
        //    (例)ファイル名:"sp010003.img"の場合、フルパス：/vendor/etc/BootAnimation/sp010003.img
        mFilePath = ""; //ファイルパス格納変数初期化
        mFilePath = STORAGE_PATH + fileName;

        //正常終了
        //戻り値に結果OKを設定
        ret = true;
        ComUtil.outputDebug("create file path result : " + mFilePath);

        return ret;
    }
    
    /**
     * SplashScreen BRAND取得処理.
     *
     * @param brand [out]BRAND([0x80]Fiat,[0x04]RAM)
     */
    @SuppressWarnings("ConstantConditions")
    public boolean getSplashScreenBrand(int[] brand) {

        boolean ret; //結果

        //◇SplashScreen BRAND取得処理(BRAND設定範囲:[0x80]Fiat/[0x04]RAM)
        //    SplashScreenのファイルからBRANDを算出する。
        //
        //    ・SplashScreenフルパス取得(SplashScreen)←→DiagDaemon
        //      getCurrentFileName("SS")
        //
        //      【Memo】
        //            getCurrentFileNameについて
        //            ・フルパスが返される。(例)"/vendor/etc/BootAnimation/sp11000.img"
        //            ・存在しない場合は文字列"None"が返されるが下記のフルパスチェックでチェックできるためここではチェックしない
        String fullPath; //SplashScreenフルパス
        //noinspection UnusedAssignment
        fullPath = ""; //初期化
        fullPath = ComDiagJni.getInstance().jni_getCurrentFileName(ComDefine.COM_DIAG_SCREEN_KIND_SS);
        ComUtil.outputDebug("getCurrentFileName result : " + fullPath);

        //    ・フルパスチェック
        int findPos; //検索結果
        findPos = fullPath.indexOf(STORAGE_PATH); //格納パス("/vendor/etc/BootAnimation/")位置検索
        if (findPos == -1) {
            //        ・[フルパスに格納パス("/vendor/etc/BootAnimation/")が含まれない]
            //            ・結果=NGで終了
            ComUtil.outputDebug("Error [" + STORAGE_PATH + "] is not found");
            ret = false;
            return ret;
        }

        //    ・ファイル名抽出
        //        フルパスから格納パス("/vendor/etc/BootAnimation/")を除去してファイル名を抽出する。
        String fileName; //抽出ファイル名
        fileName = fullPath.substring(findPos + STORAGE_PATH.length());
        ComUtil.outputDebug("file name : " + fileName);

        //    ・ファイル名サイズチェック
        //        ・[ファイルサイズ(拡張子含む) != 11文字]
        //            ・結果=NGで終了
        if (fileName.length() != UPDATE_FILE_NAME_SIZE) {
            ComUtil.outputDebug("Error Update file name size : " + fileName.length());
            ret = false;
            return ret;
        }

        //    ・ファイル種別チェック
        //        ・[ファイル名先頭から1,2文字目 != "sp"]
        //            ・結果=NGで終了
        String fileKind; //抽出ファイル種別
        fileKind = fileName.substring(0, UPDATE_FILE_KIND_SIZE);
        ComUtil.outputDebug("file kind : " + fileKind);
        if (!fileKind.equals(UPDATE_FILE_KIND_SS)) {
            ComUtil.outputDebug("Error illegal file kind : " + fileKind);
            ret = false;
            return ret;
        }

        //    ・BRANDチェック
        String brandName; //抽出BRAND
        brandName = fileName.substring(UPDATE_FILE_KIND_SIZE, (UPDATE_FILE_KIND_SIZE + UPDATE_FILE_BRAND_SIZE));
        ComUtil.outputDebug("brand name : " + brandName);

        switch (brandName) {
            case UPDATE_FILE_BRAND_FIAT:
                //        ・[ファイル名先頭から3,4文字目 == "01"]
                //               ・BRAND=[0x80]Fiat設定
                //            ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_FIAT;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_RAM:
                //        ・[ファイル名先頭から3,4文字目 == "11"]
                //               ・BRAND=[0x04]RAM設定
                //            ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_RAM;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_JEEP:
                //        ・[ファイル名先頭から3,4文字目 == "10"]
                //            ・BRAND=[0x01]Jeep設定
                //            ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_JEEP;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_DODGE:
                //        ・[ファイル名先頭から3,4文字目 == "09"]
                //              ・BRAND=[0x02]Dodge設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_DODGE;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_CHRYSLER:
                //        ・[ファイル名先頭から3,4文字目 == "08"]
                //              ・BRAND=[0x03]Chrysler設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_CHRYSLER;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_FIATPROFESSIONAL:
                //        ・[ファイル名先頭から3,4文字目 == "04"]
                //              ・BRAND=[0x81]FiatProfessional設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_FIAT_PRO;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_ABARTH:
                //        ・[ファイル名先頭から3,4文字目 == "05"]
                //              ・BRAND=[0x82]Abarth設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_ABARTH;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_LANCIA:
                //        ・[ファイル名先頭から3,4文字目 == "02"]
                //              ・BRAND=[0x83]Lancia設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_LANCIA;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_ALFAROMEO:
                //        ・[ファイル名先頭から3,4文字目 == "03"]
                //              ・BRAND=[0x84]AlfaRomeo設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_ALFA_ROMEO;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_MASERATI:
                //        ・[ファイル名先頭から3,4文字目 == "06"]
                //              ・BRAND=[0x85]Maserati設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_MASERATI;
                ret = true;
                break;
            case UPDATE_FILE_BRAND_FORD:
                //        ・[ファイル名先頭から3,4文字目 == "15"]
                //              ・BRAND=[0x86]Ford設定
                //              ・結果=OKで終了
                brand[0] = ComDefine.COM_DIAG_BRAND_CONF_FORD;
                ret = true;
                break;
            default:
                //        ・[その他]
                //            ・結果=NGで終了
                ret = false;
                break;
        }

        ComUtil.outputDebug("Proc Result=" + ret + " brand=" + brand[0]);
        return ret;
    }
    
    /**
     * 同名ファイルチェック更新処理.
     *
     * @param screenKind [in]Screen種別("SS":SplashScreen or "SA":StartupAnimation))
     */
    @SuppressWarnings("ConstantConditions")
    public boolean isCheckSameFileName(String screenKind) {
        boolean ret; //結果(true:同じ, false:違う)
        
        //・Screen種別チェック
        switch (screenKind) {
            case ComDefine.COM_DIAG_SCREEN_KIND_SS:
            case ComDefine.COM_DIAG_SCREEN_KIND_SA:
                //・[Screen種別が"SS"または"SA"]
                //    ・以降の処理を継続する
                break;
            default:
                //    ・[Screen種別が"SS"または"SA"以外]
                //        ・以降の処理実施せず終了(NGリターン)
                ComUtil.outputDebug("Error illegal screenKind : " + screenKind);
                ret = false;
                return ret;
        }
        
        //・現在HUに書き込まれているファイル名をDiagDaemonのBackupから取得する。
        String currentFile; 
        //noinspection UnusedAssignment
        currentFile = ""; //初期化
        currentFile = ComDiagJni.getInstance().jni_getCurrentFileName(screenKind);
        // ComUtil.outputDebug("getCurrentFileName result : " + currentFile);  // 取得ファイル名はjni_getCurrentFileName()で出力されるのでココでは出さない。
        
        //・現在HUに書き込まれているファイル名とPROXIから作成したファイル名が一致するかをチェックする。
        //  PROXIから作成したファイル名(mFilePath)は、本関数実行前に事前に取得済み
        if( currentFile.equals(mFilePath) ){
            // ファイル名が一致する。
            ret = true;
            ComUtil.outputDebug("File names are the same.");
        } else {
            // ファイル名が異なる。
            ret = false;
            ComUtil.outputDebug("File names are the different.");
        }
        
        return ret;

    }

}
