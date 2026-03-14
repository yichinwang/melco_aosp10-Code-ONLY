/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcmd;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdSender;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

class DiagCmdLocale {
    private static final int            DIAG_CMD_LOCALE_LANG_TAG        =    (0);
    private static final int            DIAG_CMD_LOCALE_LOC_TAG             =    (1);

    //currently active on ECU
    // (the selected one by the customer)
    private static final byte       LANG_TYPE_CURRENTLY    = 'C';
    //available on the ECU
    // (the customer can select it because it is present also on Instrument Panel Cluster)
    private static final byte      LANG_TYPE_AVAILABLE    = 'A';
    //hidden on the ECU
    // (the customer cannot select this language due to the absence of the same language on the Instrument Panel
    private static final byte      LANG_TYPE_HIDDEN       = 'H';

    //Language情報テーブル
    private final String[][] mLocaleDef = {
            //[Language TAG]    [Localeからの取得値]
            {"ITI",            "it_IT"},
            {"GED",            "de_DE"},
            {"FRF",            "fr_FR"},
            {"SPE",            "es_ES"},
            {"PTP",            "pt_PT"},
            {"ENG",            "en_GB"},
            {"PLP",            "pl_PL"},
            {"DUN",            "nl_NL"},
            {"TRT",            "tr_TR"},
            {"PTB",            "pt_BR"},
            {"RUR",            "ru_RU"},
            {"ENU",            "en_US"},
            {"FRC",            "fr_CA"},
            {"SPM",            "es_MX"},
            {"MNC",            "zh_CN"},
            {"JPJ",            "ja_JP"},
            {"KOK",            "ko_KR"},
            {"SAU",            "ar_SA"},
    };

    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();        //Diag共通情報
    private final ComDiagCmdSender mCmdSender =     ComDiagCmdSender.getInstance();        //Diag送信コマンド


    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    DiagCmdLocale() {

    }

    // -------------------------------------------------------------------------
    /*!
        機能処理実施
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void runFunc() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //Diag受信コマンド情報

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        //処理振り分け
        switch (cmdInfo.mCmdType) {
            case CMD_222921:        //222921(Read - Available Languages    ($22 2921))
                func_222921();
                break;
            case CMD_222922:        //222922(Read - Current Language        ($22 2922))
                func_222922();
                break;
            default:
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Available Languages(222921)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_222921() {
        int                         j = 0;                          //ループカウンタ
        int                         y = 0;                          //ループカウンタ
        Locale                      defaultLocale;                  //デフォルトLocale
        List<Byte>                  resData = new ArrayList<>();   //PR応答付加データ
        byte[]                      resultByte;                    //byteデータ
        Locale[]                    availableLoc;                   //利用可能Locale

        //デフォルトLocaleを取得
        defaultLocale = Locale.getDefault();
        ComUtil.outputDebug("Default Locale = " + defaultLocale.toString());

        //利用可能Localeを取得
        availableLoc = Locale.getAvailableLocales();
        ComUtil.outputDebug(Arrays.toString(availableLoc));

        //応答付加データ設定
        int                         i = 0;                          //ループカウンタ
        for (i = 0; i < mLocaleDef.length; i++) {
            //付加データ「Language TAG (ASCII (3 Byte))」設定
            resultByte = mLocaleDef[i][DIAG_CMD_LOCALE_LANG_TAG].getBytes();
            for (j = 0; j < resultByte.length; j++) {
                resData.add(resultByte[j]);
            }

            //付加データ「Language Availability (ASCII (1Byte))」設定
            //現状設定Languageチェック
            if (defaultLocale.toString().equals(mLocaleDef[i][DIAG_CMD_LOCALE_LOC_TAG])) {
                //デフォルトLocaleと一致
                //一致：'C'(ASCII)を設定し、次の要素へ移行
                resData.add(LANG_TYPE_CURRENTLY);
            } else {
                //デフォルトLocaleと不一致
                //利用可能Languageチェック
                for (y = 0; y < availableLoc.length; y++) {
                    //noinspection StatementWithEmptyBody       //将来拡張用
                    if (availableLoc[y].toString().equals(mLocaleDef[i][DIAG_CMD_LOCALE_LOC_TAG])) {
                        //利用可能Language一致
                        //一致：'A'(ASCII)を設定し、次の要素へ移行
                        resData.add(LANG_TYPE_AVAILABLE);
                        break;
                    } else {
                        //利用可能Language不一致
                        //次の確認へ
                    }
                }
                //利用可能Language不一致確認
                if (y >= availableLoc.length) {
                    //不一致
                    //'H'(ASCII)を設定し、次の要素へ移行
                    resData.add(LANG_TYPE_HIDDEN);
                }
            }
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
        //送信開始
        mCmdSender.startSendCmd();
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Current Language(222922)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void func_222922() {
        @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
        int                         i = 0;                          //ループカウンタ
        String                      result = "";                    //Language情報テーブル検索結果
        Locale                      defaultLocale;                  //デフォルトLocale
        List<Byte>                  resData = new ArrayList<>();   //PR応答付加データ
        byte[]                      resultByte;                    //byteデータ

        //デフォルトLocaleを取得
        defaultLocale = Locale.getDefault();
        ComUtil.outputDebug("Default Locale = " + defaultLocale.toString());

        //取得したデフォルトLocaleを使用して応答用文字列を検索
        for (i = 0; i < mLocaleDef.length; i++) {
            //noinspection StatementWithEmptyBody       //将来拡張用
            if (defaultLocale.toString().equals(mLocaleDef[i][DIAG_CMD_LOCALE_LOC_TAG])) {
                //一致
                result = mLocaleDef[i][DIAG_CMD_LOCALE_LANG_TAG];
                break;
            } else {
                //不一致
                //次の確認へ
            }
        }

        if (i >= mLocaleDef.length) {
            //Language情報テーブルに一致する文字列なし
            //NR応答
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            mCmdSender.startSendCmd();                                //送信開始
        } else {
            //Language情報テーブルに一致する文字列あり
            //PR応答
            //付加データ設定
            //文字列をbyteの配列へ
            resultByte = result.getBytes();
            //byteの配列をListへ設定
            //for(i = 0; i < mResult.length(); i++) {
            for (i = 0; i < resultByte.length; i++) {
                resData.add(resultByte[i]);
            }
            //PR応答データ設定
            mComInfo.setSendCmdPr(resData);
            //送信開始
            mCmdSender.startSendCmd();
        }
    }
}
