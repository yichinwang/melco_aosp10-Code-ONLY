/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

public class ComDiagJni {

    private static final int COM_DIAGDAEMON_RES_DEFAULT = -1;
    private static final int COM_DIAGDAEMON_RES_SUCCESS = 0;
    private static final String COM_DIAG_STR_JNI_STARTED = "diagService_Started";

    private native int initNative();
    private native int cleanupNative();
    private native int sendMessage(String command);
    private native String getCurrentFileName(String command);

    static {
        System.loadLibrary("diagservice_jni");
    }

    // *****************************************************************************
    // メンバ変数

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComDiagJni M_THISINSTANCE = new ComDiagJni();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note           インスタンス化禁止
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComDiagJni() {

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
    public static ComDiagJni getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * DiagDaemon接続手続き用関数.
     *
     */
    @SuppressWarnings("UnnecessaryLocalVariable")
    public void jni_started() {
        int resVal = COM_DIAGDAEMON_RES_DEFAULT;

        // initialize native
        ComUtil.outputDebug("initNative");
        initNative();

        // DiagDaemonにUpdate要求
        ComUtil.outputDebug("Started notification : " + COM_DIAG_STR_JNI_STARTED);
        resVal = sendMessage(COM_DIAG_STR_JNI_STARTED);
        //noinspection ConstantConditions
        if (resVal != COM_DIAGDAEMON_RES_SUCCESS) {
            // DiagDaemonから否定応答
            ComUtil.outputDebug("diagService_Started failed");
        }
    }

    // -------------------------------------------------------------------------
    /*!
        DiagDaemon終了手続き関数
        @param          -
        @return         -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public void jni_finished() {
        ComUtil.outputDebug("diagService_Finished");
        cleanupNative();
    }

    /**
     * sendMessage.
     *
     * @param command command
     */
    @SuppressWarnings("UnnecessaryLocalVariable")
    public int jni_sendMessage(String command) {
        int resVal = COM_DIAGDAEMON_RES_DEFAULT;

        ComUtil.outputDebug("start sendMessage : " + command);
        resVal = sendMessage(command);
        //noinspection ConstantConditions
        if (resVal != COM_DIAGDAEMON_RES_SUCCESS) {
            //エラー
            ComUtil.outputDebug("sendMessage failed : " + resVal);
        }

        ComUtil.outputDebug("sendMessage result = " + resVal);
        return resVal;
    }

    /**
     * getCurrentFileName.
     *
     * @param command command
     */
    @SuppressWarnings("UnnecessaryLocalVariable")
    public String jni_getCurrentFileName(String command) {
        String retStr = ""; //戻り値

        ComUtil.outputDebug("start getCurrentFileName : " + command);

        retStr = getCurrentFileName(command);
        
        if(retStr==null){
            retStr = "null pointer";
        }
        
        ComUtil.outputDebug("getCurrentFileName result : " + retStr);

        return retStr;
    }

}
