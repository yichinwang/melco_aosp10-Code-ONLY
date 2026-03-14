/**
 * @file      DabSettingInfo.java
 * @brief     This is the class for Dab settings info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.HashSet;
import java.util.Set;

/**
 * @brief Radio DabSettingInfo class.
 */
public class DabSettingInfo implements Parcelable {

    /**
     * Member variable for keeping the supported band.
     */
    private boolean mBandSupported;

    /**
     * Member variable for keeping the traffic announcement supported.
     */
    private Set<DabChannelInfo> mDabChannelInfo;

    /**
     * Member variable for keeping the channel type.
     */
    private int mChannelType;

    /**
     * Member variable for keeping service link status.
     */
    private int mServiceLinkTypeSupported;

    /**
     * Member variable for keeping the alternative frequency supported.
     */
    private Set<Integer> mAnnouncementTypeSupported;

    /**
     * Member variable for keeping the step size.
     */
    private boolean mStationLogoSupported;

    /**
     * Member variable for keeping the frequency step width during Scan .
     */
    private boolean mSlideShowSupported;

    /**
     * Member variable for keeping the FM deemphasis type.
     */
    private boolean mEpgSupported;

    /**
     * Member variable for keeping the supported Hd-radio.
     */
    private boolean mJournalineSupported;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DabSettingInfo> CREATOR = new Creator<DabSettingInfo>() {

        // Return the instances of FmSettingInfo Parcelable class.
        @Override
        public DabSettingInfo createFromParcel(Parcel in) {
            return new DabSettingInfo(in);
        }

        //Return the the size of FmSettingInfo.
        @Override
        public DabSettingInfo[] newArray(int size) {
            return new DabSettingInfo[size];
        }
    };

    /**
     * @brief Default constructor.
     */
    public DabSettingInfo() {
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DabSettingInfo(Parcel in) {
        mBandSupported = in.readByte() != 0;
        mChannelType = in.readInt();
        mServiceLinkTypeSupported = in.readInt();
        mStationLogoSupported = in.readByte() != 0;
        mSlideShowSupported = in.readByte() != 0;
        mEpgSupported = in.readByte() != 0;
        mJournalineSupported = in.readByte() != 0;
    }

    /**
     * @brief  This method is to get supported band.
     * @return boolean : returns band.
     */
    public boolean getBandSupported() {
        return mBandSupported;
    }

    /**
     * @brief This method is called to set band supported.
     * @param bandSupported : band supported.
     */
    public void setBandSupported(boolean bandSupported) {
        mBandSupported = bandSupported;
    }

    /**
     * @brief  This method is to get channel info.
     * @return list : channel info.
     */
    public Set<DabChannelInfo> getDabchannelinfo() {
        return new HashSet<>(mDabChannelInfo);
    }

    /**
     * @brief This method is called to set channel info.
     * @param dabChannelInfo : channel info.
     */
    public void setDabchannelinfo(Set<DabChannelInfo> dabChannelInfo) {
        Set<DabChannelInfo> mDabChannelInfoCopy = new HashSet<>(dabChannelInfo);
        mDabChannelInfo = mDabChannelInfoCopy;
    }

    /**
     * @brief  This method is to get channel type.
     * @return int : channel type.
     */
    public int getChanneltype() {
        return mChannelType;
    }

    /**
     * @brief This method is called to set channel type.
     * @param channelType : channel type.
     */
    public void setChanneltype(int channelType) {
        mChannelType = channelType;
    }

    /**
     * @brief  This method is to get supported service link types.
     * @return int : supported service link types.
     */
    public int getServicelinktypesupported() {
        return mServiceLinkTypeSupported;
    }

    /**
     * @brief This method is called to set supported service link types.
     * @param serviceLinkTypeSupported : supported service link types.
     */
    public void setServicelinktypesupported(int serviceLinkTypeSupported) {
        mServiceLinkTypeSupported = serviceLinkTypeSupported;
    }

    /**
     * @brief  This method is to get supported service announcement types.
     * @return list : supported service announcement types.
     */
    public Set<Integer> getAnnouncementtypesupported() {
        return new HashSet<>(mAnnouncementTypeSupported);
    }

    /**
     * @brief  This method is to set supported service announcement types.
     * @param announcementTypeSupported : supported service announcement types.
     */
    public void setAnnouncementtypesupported(Set<Integer> announcementTypeSupported) {
        Set<Integer> announcementTypeSupportedCopy = new HashSet<>(announcementTypeSupported);
        mAnnouncementTypeSupported = announcementTypeSupportedCopy;
    }

    /**
     * @brief  This method is to get station log update status.
     * @return boolean : station log update status.
     */
    public boolean getStationlogosupported() {
        return mStationLogoSupported;
    }

    /**
     * @brief  This method is to set station log update status.
     * @param stationLogoSupported : station log update status.
     */
    public void setStationlogosupported(boolean stationLogoSupported) {
        mStationLogoSupported = stationLogoSupported;
    }

    /**
     * @brief  This method is to get slideshow support status.
     * @return boolean : slideshow support status.
     */
    public boolean getSlideshowsupported () {
        return mSlideShowSupported;
    }

    /**
     * @brief  This method is to set slideshow support status.
     * @param slideShowSupported : slideshow support status.
     */
    public void setSlideshowsupported(boolean slideShowSupported) {
        mSlideShowSupported = slideShowSupported;
    }

    /**
     * @brief  This method is to get EPG support status.
     * @return boolean : EPG support status.
     */
    public boolean getEpgsupported() {
        return mEpgSupported;
    }

    /**
     * @brief  This method is to set EPG support status.
     * @param epgSupported : EPG support status.
     */
    public void setEpgsupported(boolean epgSupported) {
        mEpgSupported = epgSupported;
    }

    /**
     * @brief  This method is to get Journaline support status.
     * @return boolean : Journaline support status.
     */
    public boolean getJournalinesupported() {
        return mJournalineSupported;
    }

    /**
     * @brief  This method is to get Journaline support status.
     * @param journalineSupported : Journaline support status.
     */
    public void setJournalinesupported(boolean journalineSupported) {
        mJournalineSupported = journalineSupported;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "DabSettingInfo{" +
                "mBandSupported=" + mBandSupported +
                ", mDabChannelInfo=" + mDabChannelInfo +
                ", mChannelType=" + mChannelType +
                ", mServiceLinkTypeSupported=" + mServiceLinkTypeSupported +
                ", mAnnouncementTypeSupported=" + mAnnouncementTypeSupported +
                ", mStationLogoSupported=" + mStationLogoSupported +
                ", mSlideShowSupported=" + mSlideShowSupported +
                ", mEpgSupported=" + mEpgSupported +
                ", mJournalineSupported=" + mJournalineSupported +
                '}';
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (mBandSupported ? 1 : 0));
        dest.writeInt(mChannelType);
        dest.writeInt(mServiceLinkTypeSupported);
        dest.writeByte((byte) (mStationLogoSupported ? 1 : 0));
        dest.writeByte((byte) (mSlideShowSupported ? 1 : 0));
        dest.writeByte((byte) (mEpgSupported ? 1 : 0));
        dest.writeByte((byte) (mJournalineSupported ? 1 : 0));
    }
}