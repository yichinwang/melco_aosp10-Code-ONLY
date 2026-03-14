/**
 * @file        MediaInitData.java
 * @brief       Class for media initialization values.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;

/**
 * @brief Class for media initialization values.
 */
public class MediaInitData implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<MediaInitData> CREATOR = new Creator<MediaInitData>() {
        @Override
        public MediaInitData createFromParcel(Parcel in) {
            return new MediaInitData(in);
        }

        @Override
        public MediaInitData[] newArray(int size) {
            return new MediaInitData[size];
        }
    };

    /**
     * Variable to store source state info.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store track info.
     */
    private TrackInfo mTrackInfo;

    /**
     * Variable to store album art path.
     */
    private String mAlbumArtPath;

    /**
     * Variable to store alexa msp logo path.
     */
    private String mMspLogoPath;

    /**
     * Variable to store indexing status.
     */
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Variable to store error status.
     */
    private int mErrorStatus;

    /**
     * Variable to store usb1 connection status.
     */
    private int mUsb1ConnectionStatus;

    /**
     * Variable to store usb2 connection status.
     */
    private int mUsb2ConnectionStatus;

    /**
     * Variable to store bt1 connection status.
     */
    private int mBt1ConnectionStatus;

    /**
     * Variable to store aux connection status.
     */
    private int mAuxConnectionStatus;

    /**
     * Variable to store car play projection connection status.
     */
    private int mCarPlayConnectionStatus;

    /**
     * Variable tot store Android auto connection status.
     */
    private int mAndroidAutoConnectionStatus;

    /**
     * Variable to store Car life connection status.
     */
    private int mCarLifeConnectionStatus;

    /**
     * Variable to store play status.
     */
    private int mPlayStatus;

    /**
     * Variable to store shuffle status.
     */
    private int mShuffleStatus;

    /**
     * Variable to store repeat status.
     */
    private int mRepeatStatus;

    /**
     * Variable to store alexa thumb down state.
     */
    private boolean mThumbDownState;

    /**
     * Variable to store alexa thumb up state.
     */
    private boolean mThumbUpState;

    /**
    * Variable to store the object of audio mute state.
    */
    private int mMuteState;

    /**
     * Variable to store device1 type.
     */
    private int mUsb1DeviceType;

    /**
     * Variable to store device2 type.
     */
    private int mUsb2DeviceType;

    /**
     * Member variable for keeping the value of wireless projection device type.
     */
    private int mWirelessProjectionDeviceType;

    /**
     * Variable to store BTA device name.
     */
    private String mBtaDeviceName;

    /**
     * Variable to store usb1 device name.
     */
    private String mUsb1DeviceName;

    /**
     * Variable to store usb1 device name.
     */
    private String mUsb2DeviceName;

    /**
     * Variable to store alexa controller list.
     */
    private ControllerList mControllerList;

    /**
     * Variable to store alexa auth state.
     */
    private boolean mAuthState;

    /**
     * @brief Constructor for the class
     * @param in : Incoming parcel
     */
    protected MediaInitData(Parcel in) {
        mSourceStateInfo = in.readParcelable(SourceStateInfo.class.getClassLoader());
        mTrackInfo = in.readParcelable(TrackInfo.class.getClassLoader());
        mMediaIndexingStatus = in.readParcelable(MediaIndexingStatus.class.getClassLoader());
        mControllerList = in.readParcelable(ControllerList.class.getClassLoader());
        mAlbumArtPath = in.readString();
        mMspLogoPath = in.readString();
        mErrorStatus = in.readInt();
        mUsb1ConnectionStatus = in.readInt();
        mUsb2ConnectionStatus = in.readInt();
        mBt1ConnectionStatus = in.readInt();
        mBtaDeviceName = in.readString();
        mUsb1DeviceName = in.readString();
        mUsb2DeviceName = in.readString();
        mAuxConnectionStatus = in.readInt();
        mPlayStatus = in.readInt();
        mShuffleStatus = in.readInt();
        mRepeatStatus = in.readInt();
        mThumbDownState = in.readBoolean();
        mThumbUpState = in.readBoolean();
        mMuteState = in.readInt();
        mUsb1DeviceType = in.readInt();
        mUsb2DeviceType = in.readInt();
        mWirelessProjectionDeviceType = in.readInt();
        mCarPlayConnectionStatus = in.readInt();
        mAndroidAutoConnectionStatus = in.readInt();
        mCarLifeConnectionStatus = in.readInt();
        mAuthState = in.readBoolean();
    }

    /**
     * @brief Empty constructor for the class
     */
    public MediaInitData(){
        //Empty constructor
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *              by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mSourceStateInfo, flags);
        dest.writeParcelable(mTrackInfo, flags);
        dest.writeParcelable(mMediaIndexingStatus, flags);
        dest.writeParcelable(mControllerList, flags);
        dest.writeString(mAlbumArtPath);
        dest.writeString(mMspLogoPath);
        dest.writeInt(mErrorStatus);
        dest.writeInt(mUsb1ConnectionStatus);
        dest.writeInt(mUsb2ConnectionStatus);
        dest.writeInt(mBt1ConnectionStatus);
        dest.writeString(mBtaDeviceName);
        dest.writeString(mUsb1DeviceName);
        dest.writeString(mUsb2DeviceName);
        dest.writeInt(mAuxConnectionStatus);
        dest.writeInt(mPlayStatus);
        dest.writeInt(mShuffleStatus);
        dest.writeInt(mRepeatStatus);
        dest.writeBoolean(mThumbDownState);
        dest.writeBoolean(mThumbUpState);
        dest.writeInt(mMuteState);
        dest.writeInt(mUsb1DeviceType);
        dest.writeInt(mUsb2DeviceType);
        dest.writeInt(mWirelessProjectionDeviceType);
        dest.writeInt(mCarPlayConnectionStatus);
        dest.writeInt(mAndroidAutoConnectionStatus);
        dest.writeInt(mCarLifeConnectionStatus);
        dest.writeBoolean(mAuthState);
    }

    /**
     * @brief Method to get sourceStateInfo
     * @return SourceStateInfo : source state info
     */
    public SourceStateInfo getSourceStateInfo() {
        return mSourceStateInfo;
    }

    /**
     * @brief Method to set sourceStateInfo.
     * @param sourceStateInfo : parameter to be set
     */
    public void setSourceStateInfo(SourceStateInfo sourceStateInfo) {
        mSourceStateInfo = sourceStateInfo;
    }

    /**
     * @brief Method to get usbConnectionStatus
     * @return TrackInfo : The track info
     */
    public TrackInfo getTrackInfo() {
        return mTrackInfo;
    }

    /**
     * @brief Method to set usbConnectionStatus
     * @param trackInfo : parameter to be set
     */
    public void setTrackInfo(TrackInfo trackInfo) {
        mTrackInfo = trackInfo;
    }

    /**
     * @brief Method to get indexingStatus
     * @return MediaIndexingStatus : indexing status object
     */
    public MediaIndexingStatus getIndexingStatus() {
        return mMediaIndexingStatus;
    }

    /**
     * @brief Method to set mediaIndexingStatus
     * @param mediaIndexingStatus : parameter to be set
     */
    public void setIndexingStatus(MediaIndexingStatus mediaIndexingStatus) {
        mMediaIndexingStatus = mediaIndexingStatus;
    }

    /**
     * @brief Method to get albumArtPath
     * @return String : album art path
     */
    public String getAlbumArtPath() {
        return mAlbumArtPath;
    }

    /**
     * @brief Method to set albumArtPath
     * @param albumArtPath : parameter to be set
     */
    public void setAlbumArtPath(String albumArtPath) {
        mAlbumArtPath = albumArtPath;
    }

    /**
     * @brief Method to get usbConnectionStatus
     * @return int : error status
     */
    public int getErrorStatus() {
        return mErrorStatus;
    }

    /**
     * @brief Method to set usbConnectionStatus
     * @param errorStatus : parameter to be set
     */
    public void setErrorStatus(int errorStatus) {
        mErrorStatus = errorStatus;
    }

    /**
     * @brief Method to get usbConnectionStatus
     * @return int : usbConnectionStatus
     */
    public int getUsb1ConnectionStatus() {
        return mUsb1ConnectionStatus;
    }

    /**
     * @brief Method to set usb1ConnectionStatus
     * @param usbConnectionStatus : parameter to be set
     */
    public void setUsb1ConnectionStatus(int usbConnectionStatus) {
        mUsb1ConnectionStatus = usbConnectionStatus;
    }

    /**
     * @brief Method to get bt1ConnectionStatus
     * @return int : bt1ConnectionStatus
     */
    public int getBt1ConnectionStatus() {
        return mBt1ConnectionStatus;
    }

    /**
     * @brief Method to set bt1ConnectionStatus
     * @param bt1ConnectionStatus : parameter to be set
     */
    public void setBt1ConnectionStatus(int bt1ConnectionStatus) {
        mBt1ConnectionStatus = bt1ConnectionStatus;
    }

    /**
     * @brief Method to set BTA device name
     * @param deviceName : device name.
     */
    public void setBtaDeviceName(String deviceName) {
        mBtaDeviceName = deviceName;
    }

    /**
     * @brief Method to get BTA device name
     * @return String : device name
     */
    public String getBtaDeviceName() {
        return mBtaDeviceName;
    }

    /**
     * @brief Method to  set USB1 device name
     * @param deviceName : device name
     */
    public void setUsb1DeviceName(String deviceName) {
        mUsb1DeviceName = deviceName;
    }

    /**
     * @brief Method to get USB1 device name
     * @return String : device name
     */
    public String getUsb1DeviceName() {
        return mUsb1DeviceName;
    }

    /**
     * @brief Method to set USB2 device name
     * @param deviceName : Device name
     */
    public void setUsb2DeviceName(String deviceName) {
        mUsb2DeviceName = deviceName;
    }

    /**
     * @brief Method to get USB2 devicename
     * @return String : device name
     */
    public String getUsb2DeviceName() {
        return mUsb2DeviceName;
    }

    /**
     * @brief Method to get auxConnectionStatus
     * @return int : auxConnectionStatus
     */
    public int getAuxConnectionStatus() {
        return mAuxConnectionStatus;
    }

    /**
     * @brief Method to set auxConnectionStatus
     * @param auxConnectionStatus : parameter to be set
     */
    public void setAuxConnectionStatus(int auxConnectionStatus) {
        mAuxConnectionStatus = auxConnectionStatus;
    }

    /**
     * @brief Method to get playStatus
     * @return int : playStatus
     */
    public int getPlayStatus() {
        return mPlayStatus;
    }

    /**
     * @brief Method to set playStatus
     * @param playStatus : parameter to be set
     */
    public void setPlayStatus(int playStatus) {
        mPlayStatus = playStatus;
    }

    /**
     * @brief Method to get shuffleStatus
     * @return int : shuffleStatus
     */
    public int getShuffleStatus() {
        return mShuffleStatus;
    }

    /**
     * @brief Method to set shuffleStatus
     * @param shuffleStatus : parameter to be set
     */
    public void setShuffleStatus(int shuffleStatus) {
        mShuffleStatus = shuffleStatus;
    }

    /**
     * @brief Method to get muteState
     * @return int : muteState
     */
    public int getMuteState() {
        return mMuteState;
    }

    /**
     * @brief Method to set muteState
     * @param muteState : parameter to be set
     */
    public void setMuteState(int muteState) {
        mMuteState = muteState;
    }

    /**
     * @brief Method to get repeatStatus
     * @return int : repeatStatus
     */
    public int getRepeatStatus() {
        return mRepeatStatus;
    }

    /**
     * @brief Method to set repeatStatus
     * @param repeatStatus : parameter to be set
     */
    public void setRepeatStatus(int repeatStatus) {
        mRepeatStatus = repeatStatus;
    }

    /**
     * @brief Method to get authentication state of Alexa.
     * @return boolean : auth state.
     */
    public boolean getAuthState() {
        return  mAuthState;
    }

    /**
     * @brief Method to set authentication state of Alexa.
     * @param authState : auth state.
     */
    public void setAuthState(boolean authState) {
        mAuthState = authState;
    }

    /**
     * @brief Method to get mspLogoPath
     * @return String : msp logo path
     */
    public String getMspLogoPath() {
        return mMspLogoPath;
    }

    /**
     * @brief Method to set mspLogoPath
     * @param mspLogoPath : parameter to be set
     */
    public void setMspLogoPath(String mspLogoPath) {
        mMspLogoPath = mspLogoPath;
    }

    /**
     * @brief Method to get controllerList
     * @return ControllerList : controllerList
     */
    public ControllerList getControllerList() {
        return mControllerList;
    }

    /**
     * @brief Method to set controllerList
     * @param controllerList : parameter to be set
     */
    public void setControllerList(ControllerList controllerList) {
        mControllerList = controllerList;
    }

    /**
     * @brief Method to get thumbDownState
     * @return boolean : thumbDownState
     */
    public boolean getThumbDownState() {
        return mThumbDownState;
    }

    /**
     * @brief Method to set thumbDownState
     * @param thumbDownState : parameter to be set
     */
    public void setThumbDownState(boolean thumbDownState) {
        mThumbDownState = thumbDownState;
    }

    /**
     * @brief Method to get thumbUpState
     * @return boolean : thumbUpState
     */
    public boolean getThumbUpState() {
        return mThumbUpState;
    }

    /**
     * @brief Method to set thumbUpState
     * @param thumbUpState : parameter to be set
     */
    public void setThumbUpState(boolean thumbUpState) {
        mThumbUpState = thumbUpState;
    }

    /**
     * @brief Method to get device type
     * @return int : Value of device type
     */
    public int getUsb1DeviceType() {
        return mUsb1DeviceType;
    }

    /**
     * @brief Method to set device type
     * @param deviceType : Type of device
     */
    public void setUsb1DeviceType(int deviceType) {
        mUsb1DeviceType = deviceType;
    }

    /**
     * @brief Method to get usbConnectionStatus
     * @return int : usbConnectionStatus
     */
    public int getUsb2ConnectionStatus() {
        return mUsb2ConnectionStatus;
    }

    /**
     * @brief Method to set usb1ConnectionStatus
     * @param usb2ConnectionStatus : parameter to be set
     */
    public void setUsb2ConnectionStatus(int usb2ConnectionStatus) {
        mUsb2ConnectionStatus = usb2ConnectionStatus;
    }

    /**
     * @brief Method to get device type
     * @return int : Value of device type
     */
    public int getUsb2DeviceType() {
        return mUsb2DeviceType;
    }

    /**
     * @brief Method to set device type
     * @param deviceType : Type of device
     */
    public void setUsb2DeviceType(int deviceType) {
        mUsb2DeviceType = deviceType;
    }

    /**
     * @brief Method to set wireless projection device type
     * @param deviceType : Type of device
     */
    public void setWirelessProjectionDeviceType(int deviceType) {
        mWirelessProjectionDeviceType = deviceType;
    }

    /**
     * @brief Method to get wireless projection device type
     * @return int : Value of device type
     */
    public int getWirelessProjectionDeviceType() {
        return mWirelessProjectionDeviceType;
    }

    /**
     * @brief Method to get CarPlay connection status.
     * @return int : Value of device type
     */
    public int getCarPlayConnectionStatus() {
        return mCarPlayConnectionStatus;
    }

    /**
     * @brief Method to set CarPlay connection status
     * @param connectionStatus : connection status of the device
     */
    public void setCarPlayConnectionStatus(int connectionStatus) {
        mCarPlayConnectionStatus = connectionStatus;
    }

    /**
     * @brief Method to get AndroidAuto connection status.
     * @return int : Value of device type
     */
    public int getAndroidAutoConnectionStatus() {
        return mAndroidAutoConnectionStatus;
    }

    /**
     * @brief Method to set AndroidAuto connection status
     * @param connectionStatus : connection status of the device
     */
    public void setAndroidAutoConnectionStatus(int connectionStatus) {
        mAndroidAutoConnectionStatus = connectionStatus;
    }

    /**
     * @brief Method to get CarLife connection status.
     * @return int : Value of device type
     */
    public int getCarLifeConnectionStatus() {
        return mCarLifeConnectionStatus;
    }

    /**
     * @brief Method to set CarLife connection status
     * @param connectionStatus : connection status of the device
     */
    public void setCarLifeConnectionStatus(int connectionStatus) {
        mCarLifeConnectionStatus = connectionStatus;
    }
}