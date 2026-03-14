/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Locale;

@SuppressWarnings("RedundantSuppression")
public class ComAppStartFunction {
    //定数
    private static final String STORAGE_PATH = "/vendor/etc/app-start/"; //格納パス
    //private static final String STORAGE_PATH = "/sdcard/Download/";    //格納パス(デバッグ環境用)

    private static final int UPDATE_FILE_ONE_DIGIT_MIN = 0; //ファイル名生成:10進一桁最小値
    private static final int UPDATE_FILE_ONE_DIGIT_MAX = 9; //ファイル名生成:10進一桁最大値

    private static final int UPDATE_RETRY_MAX = 1;          //AVA_APPS_START_CONFIG更新リトライ数
    
    //メンバ変数
    private String mFilePath;                               //更新ファイル名&フルパス
    private String mUpdateData;                             //更新データ(各行末に改行コード有)

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComAppStartFunction M_THISINSTANCE = new ComAppStartFunction();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note           インスタンス化禁止
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private ComAppStartFunction() {
        //初期化
        mFilePath = "";     //更新ファイル名&フルパス
        mUpdateData = "";   //更新データ
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param          -
        @return         インスタンス
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    public static ComAppStartFunction getInstance() {
        return M_THISINSTANCE;
    }

    // -------------------------------------------------------------------------
    /*!
        LATE_APP_SERVICES_START_CONFIG更新処理.
        @param          -
        @return         処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano        R1Lでは、"LATE_APP_SERVICES_START_CONFIG"をR1L Refreshでは"LATE_APP_SERVICES_START_CONFIG"とする。
    */
    public boolean requestAppStartUpdate() {
        //(1) LATE_APP_SERVICES_START_CONFIG更新処理
        //eMMCの「AppStart」領域から更新データを読み込み、VehicleConfigManagerを使用して
        //LATE_APP_SERVICES_START_CONFIGに設定する。
        //
        //    ・更新ファイル名&フルパス作成処理実施
        boolean bret;
        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合
            bret = createUpdateFileNamePnet();
        } else {
            // PNet以外の場合           
            bret = createUpdateFileName();
        }
        if (!bret) {
            //        ・[結果 = NG]
            //        ・以降の処理を実施せず終了する。
            ComUtil.outputDebug("Error createUpdateFileName failed. ");
            return false;
        }

        //    ・更新ファイル存在チェック
        //        標準API File.existsにて存在チェック(作成したフルパス指定)
        File file;          //Fileクラス
        file = new File(mFilePath);
        if (!file.exists()) {
            //        ・[結果 = NG]
            //        ・以降の処理を実施せず終了する。
            ComUtil.outputDebug("File.exists[" + mFilePath + "] failed.");
            return false;
        }

        //    ・更新データ作成
        bret = createUpdateData(file);
        if (!bret) {
            //        ・[結果 = NG]
            //        ・以降の処理を実施せず終了する。
            ComUtil.outputDebug("Error createUpdateFileName failed. ");
            return false;
        }

        //    ・データ相違チェック
        if (checkDataDiff()) {
            //        ・[更新データ = 既存LATE_APP_SERVICES_START_CONFIGデータ]
            //        ・以降の処理を実施せず終了する。
            ComUtil.outputDebug("Process end. LATE_APP_SERVICES_START_CONFIG Update is not Updated.(SameData)");
            return true;
        }

        //        ・LATE_APP_SERVICES_START_CONFIGデータ設定(更新データ)
        bret = setJavaAppStartConfig();
        if (!bret) {
            ComUtil.outputDebug("Error setJavaAppStartConfig failed. ");
            return false;
        }

        ComUtil.outputDebug("Process end. LATE_APP_SERVICES_START_CONFIG Update OK");
        return true;
    }

    // -------------------------------------------------------------------------
    /*!
        更新ファイル名&フルパス作成処理.
        @param          -
        @return         処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private boolean createUpdateFileName() {
        int retCode; //設定結果

        //(2)更新ファイル名&フルパス作成処理
        //    更新ファイル名とフルパスの作成を行う。
        //
        //    ◇ファイル名作成
        //        VehicleConfigManagerよりAPIで取得した値を元に更新ファイル名を作成する。
        //        ※APIからの戻り値がERR_FAILEDの場合は以降の処理を実施せず終了(NG)する。
        //        ※取得値が変換できない場合や、変換した結果、フォーマットの桁に収まらない場合は、
        //        以降の処理を実施せず終了(NG)する。
        //
        //        【更新ファイル名設定仕様】
        //            フォーマット：as①②③.str
        //
        //            ◇「①:TBM_Present」
        //              ・データ取得方法
        //                  以下APIで取得
        //                  VehicleConfigManager.getInstance().getByte(key)
        //                  key="PROXI_CAN_NODE_35"
        //
        //              ・設定方法
        //　　　　　　　　　・取得値を10進1桁で設定
        VCByte byteData = new VCByte(); //取得情報
        byte tbmPresent;                //「①:TBM_Present」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_CAN_NODE_35", byteData);
        tbmPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_CAN_NODE_35) result=" + retCode
                + " value=" + tbmPresent);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_CAN_NODE_35 get failed");
            return false;
        }
        if ((tbmPresent < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < tbmPresent)) {
            //範囲外エラー
            ComUtil.outputDebug("Error PROXI_CAN_NODE_35 out of range");
            return false;
        }

        //            ◇「②:SDARS_Presence」
        //              ・データ取得方法
        //                  以下APIで取得
        //VehicleConfigManager.getInstance().getByte(key)
        //key="PROXI_SDARS_PRESENCE"
        //
        //              ・設定方法
        //　　　　　　　　　・取得値を10進1桁で設定
        byte sdarsPresent;                //「②:SDARS_Presence」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_SDARS_PRESENCE", byteData);
        sdarsPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_SDARS_PRESENCE) result=" + retCode
                + " value=" + sdarsPresent);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE get failed");
            return false;
        }
        if ((sdarsPresent < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < sdarsPresent)) {
            //範囲外エラー
            ComUtil.outputDebug("Error PROXI_SDARS_PRESENCE out of range");
            return false;
        }

        //            ◇「③:NAV_Presence」
        //              ・データ取得方法
        //                  以下APIで取得
        //VehicleConfigManager.getInstance().getByte(key)
        //key="PROXI_NAV_PRESENCE"
        //
        //              ・設定方法
        //　　　　　　　　　・取得値を10進1桁で設定
        byte naviPresent;                //「③:NAV_Presence」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_NAV_PRESENCE", byteData);
        naviPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_NAV_PRESENCE) result=" + retCode
                + " value=" + naviPresent);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_NAV_PRESENCE get failed");
            return false;
        }
        if ((naviPresent < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < naviPresent)) {
            //範囲外エラー
            ComUtil.outputDebug("Error PROXI_NAV_PRESENCE out of range");
            return false;
        }

        //    ◇フルパス作成
        //        格納パスと作成したファイル名を結合しフルパスを作成する
        //        (例)ファイル名:"as019.str"の場合、フルパス：/vendor/etc/app-start/as019.str
        String fileName = String.format(Locale.US, "as%d%d%d.str",
                                                   tbmPresent, sdarsPresent, naviPresent);

        mFilePath = STORAGE_PATH + fileName;

        ComUtil.outputDebug("create file path result : " + mFilePath);
        return true;
    }

    // -------------------------------------------------------------------------
    /*!
        更新ファイル名&フルパス作成処理(forPNet).
        @param          -
        @return         処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2020/09/23      K.Matsuo
    */
    private boolean createUpdateFileNamePnet() {
        int retCode; //設定結果

        //(2)更新ファイル名&フルパス作成処理
        //    更新ファイル名とフルパスの作成を行う。
        //
        //    ◇ファイル名作成
        //        VehicleConfigManagerよりAPIで取得した値を元に更新ファイル名を作成する。
        //        ※APIからの戻り値がERR_FAILEDの場合は以降の処理を実施せず終了(NG)する。
        //        ※取得値が変換できない場合や、変換した結果、フォーマットの桁に収まらない場合は、
        //        以降の処理を実施せず終了(NG)する。
        //
        //        【更新ファイル名設定仕様】
        //            フォーマット：as①②③.str
        //
        //            ◇「①:TBM_Present」
        //              ・データ取得方法
        //                  以下APIで取得
        //                  VehicleConfigManager.getInstance().getByte(key)
        //                  key="PNET_PROXI_TBM"
        //
        //              ・設定方法
        //　　　　　　　　　・取得値を10進1桁で設定
        VCByte byteData = new VCByte(); //取得情報
        byte tbmPresent;                //「①:TBM_Present」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_TBM", byteData);
        tbmPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(PNET_PROXI_TBM) result=" + retCode
                + " value=" + tbmPresent);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PNET_PROXI_TBM get failed");
            return false;
        }
        if ((tbmPresent < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < tbmPresent)) {
            //範囲外エラー
            ComUtil.outputDebug("Error PNET_PROXI_TBM out of range");
            return false;
        }

        //            ◇「②:SiriusXM」
        //              ・データ取得方法
        //                  以下APIで取得
        //                  VehicleConfigManager.getInstance().getByte(key)
        //                  key="ME_SDARS_PRESENCE"
        //              ・設定方法
        //　　　　　　　　　・取得値が 1(X40) or 2(X28)の場合は"1",それ以外は"0"を10進1桁で設定
        byte vcMeSdars;                //「②:SiriusXM」取得値
        retCode = VehicleConfigManager.getInstance().getByte("ME_SDARS_PRESENCE", byteData);
        vcMeSdars = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(ME_SDARS_PRESENCE) result=" + retCode
                + " value=" + vcMeSdars);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("ME_SDARS_PRESENCE get failed");
            return false;
        }
        if ((vcMeSdars < UPDATE_FILE_ONE_DIGIT_MIN) || (UPDATE_FILE_ONE_DIGIT_MAX < vcMeSdars)) {
            //範囲外エラー
            ComUtil.outputDebug("Error ME_SDARS_PRESENCE out of range");
            return false;
        }
        byte siriusXm = 0;                //「②:SiriusXM」設定値 (初期値: 0(Absent))
        if((vcMeSdars == 1) || (vcMeSdars == 2 )){
            // 取得値が"1:X40" or "2:X28" の場合、1(Present)を設定する。
            siriusXm = 1;
        }

        //            ◇「③:NAV_Presence」
        //              ・データ取得方法
        //                   なし
        //              ・設定方法
        //　　　　　　　　　・固定値(0)を10進1桁で設定
        byte naviPresent = 0;                //「③:NAV_Presence」取得値

        //    ◇フルパス作成
        //        格納パスと作成したファイル名を結合しフルパスを作成する
        //        (例)ファイル名:"as019.str"の場合、フルパス：/vendor/etc/app-start/as019.str
        String fileName = String.format(Locale.US, "as%d%d%d.str",
                                                   tbmPresent, siriusXm, naviPresent);

        mFilePath = STORAGE_PATH + fileName;

        ComUtil.outputDebug("create file path result : " + mFilePath);
        return true;
    }

    // -------------------------------------------------------------------------
    /*!
        更新データ作成処理.
        @param          file    更新ファイル(更新データの元情報)
        @return         処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private boolean createUpdateData(File file) {
        //・更新データ作成
        boolean result = false;
        FileReader fileReader;
        BufferedReader bufferReader = null;

        try {
            fileReader = new FileReader(file);
            bufferReader = new BufferedReader(fileReader);

            //        更新ファイルのデータを読み込み更新データを作成する。
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = bufferReader.readLine()) != null) {
                //        ※行単位に改行コード’\n’を付与すること。
                //          (標準API readLineでの取得データには改行コード’\n’が付与されないため)
                sb.append(line);
                sb.append("\n");
            }
            mUpdateData = sb.toString();
            result = true;

        //        ・[結果 = NG]
        //        ・以降の処理を実施せず終了する。
        //          ->File.close()実施後に終了
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            ComUtil.outputDebug("FileNotFoundException(read)");
        } catch (IOException e) {
            e.printStackTrace();
            ComUtil.outputDebug("IOException(read)");
        } finally {
            if (bufferReader != null) {
                try {
                    bufferReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("IOException(close)");
                }
            }
        }
        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        データ相違チェック処理.
        @param          -
        @return         チェック結果(true:相違なし false:相違あり)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private boolean checkDataDiff() {
        int  retCode;                           //設定結果
        VCString value = new VCString();        //取得情報

        //・データ相違チェック
        //        更新データと既存LATE_APP_SERVICES_START_CONFIGデータの相違をチェックする。
        //        相違なしの場合は、以降の処理を実施せず終了する。
        //
        //        ・既存LATE_APP_SERVICES_START_CONFIGデータ取得
        //VehicleConfigManager.getInstance().getString("VPM.LATE_APP_SERVICES_START_CONFIG", VCString value)
        retCode = VehicleConfigManager.getInstance().getString("VPM.LATE_APP_SERVICES_START_CONFIG", value);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //    ・[戻り値=ERR_FAILED]
            //        ・以降の処理を実施せず終了する。
            ComUtil.outputDebug("VPM.LATE_APP_SERVICES_START_CONFIG get failed");
            return false;
        }
        return mUpdateData.equals(value.value);
    }

    // -------------------------------------------------------------------------
    /*!
        LATE_APP_SERVICES_START_CONFIG更新処理.
        @param          -
        @return         処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private boolean setJavaAppStartConfig() {
        boolean result = false; //処理結果
        int     retCode;        //設定結果

        for (int i = 0; i <= UPDATE_RETRY_MAX; i++) {
            //・LATE_APP_SERVICES_START_CONFIG更新
            //        更新データをLATE_APP_SERVICES_START_CONFIGに設定する。
            //        また、設定後に再取得し更新データと比較して設定後データのチェックを行う。
            //        相違がある場合はリトライする。
            //        (リトライ最大1回。リトライオーバー時は処理終了)
            //
            //        ・LATE_APP_SERVICES_START_CONFIGデータ設定(更新データ)
            //         VehicleConfigManager.getInstance().setString(
            //             "VPM.LATE_APP_SERVICES_START_CONFIG",strBuffer=更新データ)
            retCode = VehicleConfigManager.getInstance().setString("VPM.LATE_APP_SERVICES_START_CONFIG", mUpdateData);
            //noinspection deprecation,deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //        ・[戻り値=ERR_FAILED]
                //            ・以降の処理を実施せず終了する。

                ComUtil.outputDebug("VPM.LATE_APP_SERVICES_START_CONFIG set failed");
                break;
            }

            //          ・設定後データチェック
            //              ・LATE_APP_SERVICES_START_CONFIGデータ取得
            //               VehicleConfigManager.getInstance().getString(
            //                    "VPM.LATE_APP_SERVICES_START_CONFIG", VCString value)
            if (!checkDataDiff()) {
                //           ・[更新データ != LATE_APP_SERVICES_START_CONFIGデータ]
                //               ・[リトライ回数 < 最大(1回)]
                //                   ・「LATE_APP_SERVICES_START_CONFIGデータ設定(更新データ)」へ以降する
                //               ・[その他]
                //                   ・以降の処理を実施せず終了する。
                ComUtil.outputDebug("VPM.LATE_APP_SERVICES_START_CONFIG is difference");
            } else {
                //           ・[その他]
                //               ・以降の処理を実施せず終了する。
                result = true;
                break;
            }
        }
        return result;
    }
}
