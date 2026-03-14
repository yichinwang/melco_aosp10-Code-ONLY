/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO

/** TmpRecieveDataクラス.
 *<p></p>
 *    note    テンポラリ情報管理
 *          イベントの付加データ等を一時的に管理する
 */
@SuppressWarnings("ALL")
public class TmpReceiveData {

    public static class NotifyLogStartResult {
        public boolean mResult = false;         //ロギング開始結果
        public int mKindExtraInfo = 0;          //バックアップ種別付随情報
        public boolean mIsShowPopup = false;    //Popup表示／非表示フラグ

        //コンストラクタ
        public NotifyLogStartResult() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mResult = false;
            mKindExtraInfo = 0;
            mIsShowPopup = false;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param rcvInfo receive info
         */
        public void set(NotifyLogStartResult rcvInfo) {
            clear();    //格納用領域クリア
            mResult = rcvInfo.mResult;
            mKindExtraInfo = rcvInfo.mKindExtraInfo;
            mIsShowPopup = rcvInfo.mIsShowPopup;
        }
    }

    public static class NotifyLogEndResult {	
        public boolean mLogResult = false;      //バックアップ成否
        public boolean mMoveResult = false;     //ムーブ成否
        public int mOutputKind = 0;             //ログの出力先種別
        public int mKindExtraInfo = 0;          //バックアップ種別付随情報
        public String mFileName = "";           //取得したログのファイル名
        public boolean mIsShowPopup = false;    //Popup表示／非表示フラグ

        //コンストラクタ
        public NotifyLogEndResult() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mLogResult = false;
            mMoveResult = false;
            mOutputKind = 0;
            mKindExtraInfo = 0;
            mFileName = "";
            mIsShowPopup = false;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param rcvInfo receive info
         */
        public void set(NotifyLogEndResult rcvInfo) {
            clear();    //格納用領域クリア
            mLogResult = rcvInfo.mLogResult;
            mMoveResult = rcvInfo.mMoveResult;
            mOutputKind = rcvInfo.mOutputKind;
            mKindExtraInfo = rcvInfo.mKindExtraInfo;
            mFileName = rcvInfo.mFileName;
            mIsShowPopup = rcvInfo.mIsShowPopup;
        }
    }

    public static class NotifyScreenCaptureEndResult {
        public boolean mResult = false;         //screenshot取得結果
        public boolean mMoveResult = false;     //Move結果
        public int mOutputKind = 0;             //ログの出力先種別
        public int mKindExtraInfo = 0;       //screenshot取得可否付随情報
        public String mFileName = "";           //取得したscreenshotのファイル名
        public boolean mIsShowPopup = false;    //Popup表示／非表示フラグ

        //コンストラクタ
        public NotifyScreenCaptureEndResult() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mResult = false;
            mMoveResult = false;
            mOutputKind = 0;
            mKindExtraInfo = 0;
            mFileName = "";
            mIsShowPopup = false;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param rcvInfo receive info
         */
        public void set(NotifyScreenCaptureEndResult rcvInfo) {
            clear();    //格納用領域クリア
            mResult = rcvInfo.mResult;
            mMoveResult = rcvInfo.mMoveResult;
            mOutputKind = rcvInfo.mOutputKind;
            mKindExtraInfo = rcvInfo.mKindExtraInfo;
            mFileName = rcvInfo.mFileName;
            mIsShowPopup = rcvInfo.mIsShowPopup;
        }
    }

    private NotifyLogStartResult mOnNotifyLogStartResult;                 //バックアップ開始通知
    private NotifyLogEndResult mOnNotifyLogEndResult;                     //ログバックアップ要求結果通知
    private NotifyScreenCaptureEndResult mOnNotifyScreenCaptureEndResult; //screenshot取得要求結果通知
    private final Object mSyncOnNotifyLogStartResult;                     //バックアップ開始通知一時管理排他用オブジェクト
    private final Object mSyncOnNotifyLogEndResult;                       //ログバックアップ要求結果通知一時管理排他用オブジェクト
    private final Object mSyncOnNotifyScreenCaptureEndResult;             //screenshot取得要求結果通知一時管理排他用オブジェクト

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final TmpReceiveData M_THISINSTANCE = new TmpReceiveData();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    private TmpReceiveData() {
        //生成
        mOnNotifyLogStartResult = new NotifyLogStartResult();
        mOnNotifyLogEndResult = new NotifyLogEndResult();
        mOnNotifyScreenCaptureEndResult = new NotifyScreenCaptureEndResult();
        mSyncOnNotifyLogStartResult = new Object();
        mSyncOnNotifyLogEndResult = new Object();
        mSyncOnNotifyScreenCaptureEndResult = new Object();
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param          -
        @return         -
        @note
        @history        Date            Name            Note
                        2018/xx/xx      K.Geya
    */
    public static TmpReceiveData getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * バックアップ開始通知の一時管理(保持).
     *
     * @param rcvInfo [in] バックアップ開始通知
     * @see            "-"
     */
    public void setOnNotifyLogStartResult(NotifyLogStartResult rcvInfo) {
        //保持
        synchronized (mSyncOnNotifyLogStartResult) {
            mOnNotifyLogStartResult.set(rcvInfo);
        }
    }

    /**
     * バックアップ開始通知の一時管理(取得).
     *
     * @see            "-"
     */
    public NotifyLogStartResult getOnNotifyLogStartResult() {
        //取得
        synchronized (mSyncOnNotifyLogStartResult) {
            return mOnNotifyLogStartResult;
        }
    }

    /**
     * ログバックアップ要求結果通知の一時管理(保持).
     *
     * @param rcvInfo [in] ログバックアップ要求結果通知
     * @see            "-"
     */
    public void setOnNotifyLogEndResult(NotifyLogEndResult rcvInfo) {
        //保持
        synchronized (mSyncOnNotifyLogEndResult) {
            mOnNotifyLogEndResult.set(rcvInfo);
        }
    }

    /**
     * ログバックアップ要求結果通知の一時管理(取得).
     *
     * @see            "-"
     */
    public NotifyLogEndResult getOnNotifyLogEndResult() {
        //取得
        synchronized (mSyncOnNotifyLogEndResult) {
            return mOnNotifyLogEndResult;
        }
    }

    /**
     * screenshot取得要求結果通知の一時管理(保持).
     *
     * @param rcvInfo [in] screenshot取得要求結果通知
     * @see            "-"
     */
    public void setOnNotifyScreenCaptureEndResult(NotifyScreenCaptureEndResult rcvInfo) {
        //保持
        synchronized (mSyncOnNotifyScreenCaptureEndResult) {
            mOnNotifyScreenCaptureEndResult.set(rcvInfo);
        }
    }

    /**
     * screenshot取得要求結果通知の一時管理(取得).
     *
     * @see            "-"
     */
    public NotifyScreenCaptureEndResult getOnNotifyScreenCaptureEndResult() {
        //取得
        synchronized (mSyncOnNotifyScreenCaptureEndResult) {
            return mOnNotifyScreenCaptureEndResult;
        }
    }
}
