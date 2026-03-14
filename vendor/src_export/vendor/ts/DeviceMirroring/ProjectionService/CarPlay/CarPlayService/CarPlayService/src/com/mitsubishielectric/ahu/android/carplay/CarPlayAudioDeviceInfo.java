package com.mitsubishielectric.ahu.android.carplay;

public class CarPlayAudioDeviceInfo extends Object {
    public static final int TYPE_MUSIC = 0;
    public static final int TYPE_SIRI = 1;
    public static final int TYPE_NAVI = 2;
    public static final int TYPE_ALERT = 3;
    public static final int TYPE_PHONE_8K = 4;
    public static final int TYPE_PHONE_16K = 5;
    public static final int TYPE_PHONE_24K = 8;
    public static final int TYPE_PHONE_32K = 6;
    public static final int TYPE_PHONE_48K = 7;
    public static final int TYPE_PHONE_REC = 9;

    public int mMusicId;
    public int mSiriId;
    public int mNaviId;
    public int mAlertId;
    public int mPhone8kId;
    public int mPhone16kId;
    public int mPhone24kId;
    public int mPhone32kId;
    public int mPhone48kId;
    public int mPhoneRec;

    /**
     * default constructor.
     */
    public CarPlayAudioDeviceInfo() {
        mMusicId = 0;
        mSiriId = 0;
        mNaviId = 0;
        mAlertId = 0;
        mPhone8kId = 0;
        mPhone16kId = 0;
        mPhone24kId = 0;
        mPhone32kId = 0;
        mPhone48kId = 0;
        mPhoneRec = 0;
    }

    /**
     * setAAudioDeviceId.
     * @param deviceId  AAudio deviceId
     * @param type  device type. see TYPE_*
     */
    public void setAAudioDeviceId(int deviceId, int type) {
        switch (type) {
            case TYPE_MUSIC:
                mMusicId = deviceId;
                break;
            case TYPE_SIRI:
                mSiriId = deviceId;
                break;
            case TYPE_NAVI:
                mNaviId = deviceId;
                break;
            case TYPE_ALERT:
                mAlertId = deviceId;
                break;
            case TYPE_PHONE_8K:
                mPhone8kId = deviceId;
                break;
            case TYPE_PHONE_16K:
                mPhone16kId = deviceId;
                break;
            case TYPE_PHONE_24K:
                mPhone24kId = deviceId;
                break;
            case TYPE_PHONE_32K:
                mPhone32kId = deviceId;
                break;
            case TYPE_PHONE_48K:
                mPhone48kId = deviceId;
                break;
            case TYPE_PHONE_REC:
                mPhoneRec = deviceId;
                break;
            default:
                break;
        }
    }
}
