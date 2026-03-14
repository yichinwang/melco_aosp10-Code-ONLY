/**
 * @file      StationInfo.java
 * @brief     This is the class for radio station information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * @brief Radio StationInfo class
 */
public class StationInfo implements Parcelable, Comparable<StationInfo> {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<StationInfo> CREATOR = new Creator<StationInfo>() {

        // Return the instances of  StationInfo Parcelable class.
        public StationInfo createFromParcel(Parcel source) {
            return new StationInfo(source);
        }

        //Return the the size of StationInfo
        public StationInfo[] newArray(int size) {
            return new StationInfo[size];
        }
    };

    /**
     * Member variable for keeping the object of StationIdInfo.
     */
    private StationIdInfo mId;

    /**
     * Member variable for keeping the band mode
     */
    private int mBandMode;

    /**
     * Member variable for keeping the frequency
     */
    private int mFrequency;

    /**
     * Member variable for keeping the station name.
     */
    private String mStationName;

    /**
     * Member variable for keeping the short station name.
     */
    private String mStationShortName;

    /**
     * Member variable for keeping the genre name
     */
    private String mGenreName;

    /**
     * Member variable for keeping the EnsembleInfo
     */
    private EnsembleInfo mEnsembleInfo;

    /**
     * Member variable for keeping the DabComponentInfo
     */
    private DabComponentInfo mDabComponentInfo;

    /**
     * Member variable for keeping the DabServiceInfo
     */
    private DabServiceInfo mDabServiceInfo;

    /**
     * Member variable for keeping the signal strength
     */
    private int mSignalStrength;

    /**
     * Member variable for keeping information about traffic program.
     */
    private boolean mTrafficProgram;

    /**
     * Member variable for keeping information about traffic announcement active.
     */
    private boolean mTrafficAnnouncemnt;

    /**
     * Member variable for keeping station logo Id
     */
    private int mStationLogoId;

    /**
     * Member variable for keeping Station Logo Bitmap
     */
    private Bitmap mStationLogoBitmap;

    /**
     * Variable to store dab link status
     */
    private boolean isDabLink;

    /**
     * Variable to store fm link status
     */
    private boolean isFmLink;

    /**
     * Variable to store siriusxm channel content.
     */
    private ChannelContent mSxmChannelContent;

    /**
     * Variable to store source type.
     */
    private int mSourceType;

    /**
     * Variable to store service Link
     */
    private boolean isServiceLink;

    /**
     * Variable to store the reception state.
     */
    private int mReception = RadioConstants.Reception.RECEPTION_UNKNOWN;

    /*
     * Service identifier information of the primary component.
     */
    private StationIdInfo mPrimaryId;

    /**
     * Variable to store RDS availability.
     */
    private boolean isRds;

    /**
     * Variable to store BroadcastId.
     */
    private int mBroadcastId;

    /**
     * Variable to indicates that the station is playing digital audio.
     */
    private boolean mDigitalAudioAcquired;

    /**
     * Variable to indicates that the station is a sub broadcast.
     */
    private int mSubCh;

    /**
     * Variable to store StationLogo ID.
     */
    private int mImageStatonLogo;

    /**
     * Member variable for keeping the PtyInfo.
     */
    private PtyInfo mPtyInfo;

    /**
     * @brief  This is the parametrized constructor for StationInfo
     * @param  bandMode: current radio band
     * @param  freq: station frequency
     * @param  programType: program played in the station
     * @param  displayFreq: displaying frequency
     * @param  stationName: radio station name
     * @param  genreName: playing station genre name
     * @param  signalStrength: playing station signal strength
     */

    /**
     * @brief This is empty constructor for StationInfo.
     */
    public StationInfo() {
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBandMode : " + mBandMode);
        strBuffer.append(", mFrequency : " + mFrequency);
        strBuffer.append(", mStationName : " + mStationName);
        strBuffer.append(", mStationShortName : " +mStationShortName);
        strBuffer.append(", mGenreName : " +mGenreName);
        strBuffer.append(", mId : " + mId);
        strBuffer.append(", mSignalStrength : " + mSignalStrength);
        strBuffer.append(", mTrafficProgram : " + mTrafficProgram);
        strBuffer.append(", mTrafficAnnouncement : " + mTrafficAnnouncemnt);
        strBuffer.append(", mStationLogoId : " + mStationLogoId);
        strBuffer.append(", isDabLink : " + isDabLink);
        strBuffer.append(", isFmLink : " + isFmLink);
        strBuffer.append(", mSxmChannelContent : " + mSxmChannelContent);
        strBuffer.append(", mSourceType : " + mSourceType);
        strBuffer.append(", isServiceLink : " + isServiceLink);
        strBuffer.append(", mDabComponentInfo : " + mDabComponentInfo);
        strBuffer.append(", mDabServiceInfo : " + mDabServiceInfo);
        strBuffer.append(", mReception : " + mReception);
        strBuffer.append(", mPrimaryId : " + mPrimaryId);
        strBuffer.append(", isRds : " + isRds);
        strBuffer.append(", mBroadcastId : " + mBroadcastId);
        strBuffer.append(", mDigitalAudioAcquired : " + mDigitalAudioAcquired);
        strBuffer.append(", mSubCh : " + mSubCh);
        strBuffer.append(", mImageStatonLogo : " + mImageStatonLogo);
        return strBuffer.toString();
    }

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    protected StationInfo(Parcel in) {
        mBandMode = in.readInt();
        mFrequency = in.readInt();
        mStationName = in.readString();
        mStationShortName = in.readString();
        mGenreName = in.readString();
        mId = in.readParcelable(StationIdInfo.class.getClassLoader());
        mSignalStrength = in.readInt();
        mTrafficProgram = in.readInt() == RadioConstants.DEFAULT_ONE ;
        mTrafficAnnouncemnt = in.readInt() == RadioConstants.DEFAULT_ONE;
        mStationLogoId = in.readInt();
        mStationLogoBitmap = in.readParcelable(Bitmap.class.getClassLoader());
        isDabLink = in.readInt() == RadioConstants.DEFAULT_ONE ;
        isFmLink = in.readInt() == RadioConstants.DEFAULT_ONE ;
        mEnsembleInfo = in.readParcelable(EnsembleInfo.class.getClassLoader());
        mDabComponentInfo = in.readParcelable(DabComponentInfo.class.getClassLoader());
        mDabServiceInfo = in.readParcelable(DabServiceInfo.class.getClassLoader());
        mSxmChannelContent = in.readParcelable(ChannelContent.class.getClassLoader());
        mSourceType = in.readInt();
        isServiceLink = in.readInt() == RadioConstants.DEFAULT_ONE ;
        mReception = in.readInt();
        mPrimaryId = in.readParcelable(StationIdInfo.class.getClassLoader());
        isRds = in.readInt() == RadioConstants.DEFAULT_ONE ;
        mBroadcastId = in.readInt();
        mDigitalAudioAcquired = in.readInt() == RadioConstants.DEFAULT_ONE ;
        mSubCh = in.readInt();
        mImageStatonLogo = in.readInt();
        mPtyInfo = in.readParcelable(PtyInfo.class.getClassLoader());
    }

    /**
     * @brief  This method is called for getting station name.
     * @return String: returns station name.
     */
    public String getStationName() {
        return mStationName;
    }

    /**
     * @brief  This method is called for getting Ensemble info.
     * @return EnsembleInfo : returns ensembleInfo
     */
    public EnsembleInfo getEnsembleInfo() {
        return mEnsembleInfo;
    }

    /**
     * @brief  This method is called for set the Ensemble Info
     * @param  ensembleInfo : Ensemble Info
     */
    public void setEnsembleInfo(EnsembleInfo ensembleInfo) {
        mEnsembleInfo = ensembleInfo;
    }

    /**
     * @brief  This method is called for set the station name.
     * @param  stationName: Station name
     */
    public void setStationName(String stationName) {
        mStationName = stationName;
    }

    /**
     * @brief  This method is called for getting frequency
     * @return int: returns frequency
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief  This method is called for set the frequency
     * @param  frequency: frequency
     */
    public void setFrequency(int frequency) {
        mFrequency = frequency;
    }

    /**
     * @brief  This method is called for getting short station name.
     * @return String: returns short station name.
     */
    public String getStationShortName() {
        return mStationShortName;
    }

    /**
     * @brief  This method is called for set the short station name.
     * @param  stationShortName: Short station name.
     */
    public void setStationShortName(String stationShortName) {
        mStationShortName = stationShortName;
    }

    /**
     * @brief  This method is called for getting genre name
     * @return String: returns genre name
     */
    public String getGenreName() {
        return mGenreName;
    }

    /**
     * @brief  This method is called for set the genre name
     * @param  genreName: genre name
     */
    public void setGenreName(String genreName) {
        mGenreName = genreName;
    }

    /**
     * @brief  This method is called for getting band name
     * @return int: returns band name
     */
    public int getBandMode() {
        return mBandMode;
    }

    /**
     * @brief  This method is called for set the band name
     * @param  bandMode: band name
     */
    public void setBandMode(int bandMode) {
        mBandMode = bandMode;
    }

    /**
     * @brief  This method is called for getting station id info.
     * @return StationIdInfo: object of stationIdInfo.
     */
    public StationIdInfo getId() {
        return mId;
    }

    /**
     * @brief  This method is called for set the station id info.
     * @param  stationIdInfo: Object of stationIdInfo.
     */
    public void setId(StationIdInfo stationIdInfo) {
        mId = stationIdInfo;
    }

    /**
     * @brief  This method is called for getting signal strength
     * @return int : returns signal strength
     */
    public int getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @brief  This method is called for set the signal strength
     * @param  signalStrength : signal strength
     */
    public void setSignalStrength(int signalStrength) {
        mSignalStrength = signalStrength;
    }

    /**
     * @brief  This method is to get traffic programme information.
     * @return boolean : Returns traffic program.
     */
    public boolean getTp() {
        return mTrafficProgram;
    }

    /**
     * @brief This method is to set traffic program information.
     * @param trafficProgram : Boolean value to represent traffic program.
     */
    public void setTp(boolean trafficProgram) {
        mTrafficProgram = trafficProgram;
    }

    /**
     * @brief  This method is to get traffic announcement active information.
     * @return boolean : Returns traffic announcement active status
     */
    public boolean getTa() {
        return mTrafficAnnouncemnt;
    }

    /**
     * @brief This method is to set traffic announcement active information.
     * @param trafficAnnouncement : Boolean value to represent traffic announcement active information.
     */
    public void setTa(boolean trafficAnnouncement) {
        mTrafficAnnouncemnt = trafficAnnouncement;
    }

    /**
     * @brief  This method is called for getting station logo id.
     * @return int: Returns station logo id.
     */
    public int getStationLogoId() {
        return mStationLogoId;
    }

    /**
     * @brief  This method is called for setting station logo id.
     * @param  stationLogoId: Station logo id.
     */
    public void setStationLogoId(int stationLogoId) {
        mStationLogoId = stationLogoId;
    }

    /**
     * @brief  This method is called for getting station logo bitmap.
     * @return Uri: Returns station logo bitmap.
     */
    public Bitmap getStationLogoBitmap() {
        return mStationLogoBitmap;
    }

    /**
     * @brief  This method is called for setting station logo bitmap.
     * @param  stationLogoBitmap: Station logo Bitmap.
     */
    public void setStationLogoBitmap(Bitmap stationLogoBitmap) {
        mStationLogoBitmap = stationLogoBitmap;
    }

    /**
     * @brief  This method to set DAB link status.
     * @param  dabLink: dabLink status.
     */
    public void setDabLink(boolean dabLink) {
        isDabLink = dabLink;
    }

    /**
     * @brief  This method to set FM link status.
     * @param  fmLink: fmLink status.
     */
    public void setFmLink(boolean fmLink) {
        isFmLink = fmLink;
    }

    /**
     * @brief  This method is called for getting DAB link status.
     * @return Uri: Returns DAB link status.
     */
    public boolean isDabLink() {
        return isDabLink;
    }

    /**
     * @brief  This method is called for getting FM link status.
     * @return Uri: Returns FM link status.
     */
    public boolean isFmLink() {
        return isFmLink;
    }

    /**
     * @brief  This method is called for getting Service link status.
     * @return Uri: Returns service link status.
     */
    public boolean isServiceLink() {
        return isServiceLink;
    }

    /**
     * @brief  This method to set Service link status.
     * @param  serviceLink: serviceLink status.
     */
    public void setServiceLink(boolean serviceLink) {
        isServiceLink = serviceLink;
    }

    /**
     * @brief  This method is called to get reception state.
     * @return int : Returns the reception state.
     */
    public int getReception() {
        return mReception;
    }

    /**
     * @brief : This method is called to set reception state.
     * @param reception : Reception state.
     */
    public void setReception(int reception) {
       mReception = reception;
    }

    /**
     * @brief This method is called to set SXM channel content.
     * @param channelContent : Object of ChannelContent
     */
    public void setSxmChannelContent(ChannelContent channelContent) {
        mSxmChannelContent = channelContent;
    }

    /**
     * @brief  This method is called to get Sxm channel content.
     * @return ChannelContent : Object of ChannelContent.
     */
    public ChannelContent getSxmChannelContent() {
        return mSxmChannelContent;
    }

    /**
     * @brief This method is called to get Source type.
     * @param sourceType : Source type.
     */
    public void setSourceType(int sourceType) {
        mSourceType = sourceType;
    }

    /**
     * @brief  This method is called to fetch source type.
     * @return int : Source type is SXM or AM/FM/DAB.
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief  This method is called for getting Dab service info
     * @return DabServiceInfo : returns Dab service info
     */
    public DabServiceInfo getDabServiceInfo() {
        return mDabServiceInfo;
    }

    /**
     * @brief  This method is called for set the Dab service info
     * @param  dabServiceInfo : Dab service info
     */
    public void setDabServiceInfo (DabServiceInfo dabServiceInfo) {
        mDabServiceInfo = dabServiceInfo;
    }

    /**
     * @brief  This method is called for getting Dab component info
     * @return DabComponentInfo : returns Dab component info
     */
    public DabComponentInfo getDabComponentInfo() {
        return mDabComponentInfo;
    }

    /**
     * @brief  This method is called for set the Dab component info
     * @param  dabComponentInfo : Dab component info
     */
    public void setDabComponentInfo (DabComponentInfo dabComponentInfo) {
        mDabComponentInfo = dabComponentInfo;
    }

    /**
     * @brief  Method to get Service identifier information of the primary component.
     * @return StationIdInfo : Service identifier information of the primary component.
     */
    public StationIdInfo getPrimaryId() {
        return mPrimaryId;
    }

    /**
     * @brief Method to set Service identifier information of the primary component.
     * @param primaryId : Service identifier information of the primary component.
     */
    public void setPrimaryId(StationIdInfo primaryId) {
        mPrimaryId = primaryId;
    }

    /**
     * @brief  Method to get RDS availability.
     * @return boolean : true if RDS is available else false.
     */
    public boolean isRds() {
        return isRds;
    }

    /**
     * @brief Method to set RDS availability.
     * @param rds : RDS availability.
     */
    public void setRds(boolean rds) {
        isRds = rds;
    }

    /**
     * @brief  Method to get BroadcastId.
     * @return int : BroadcastId.
     */
    public int getBroadcastId() {
        return mBroadcastId;
    }

    /**
     * @brief Method to set BroadcastId.
     * @param broadcastId : BroadcastId.
     */
    public void setBroadcastId(int broadcastId) {
        mBroadcastId = broadcastId;
    }

    /**
     * @brief  Method to get DigitalAudioAcquired.
     * @return boolean : DigitalAudioAcquired.
     */
    public boolean getDigitalAudioAcquired() {
        return mDigitalAudioAcquired;
    }

    /**
     * @brief Method to set digitalAudioAcquired.
     * @param digitalAudioAcquired : digitalAudioAcquired.
     */
    public void setDigitalAudioAcquired(boolean digitalAudioAcquired) {
        mDigitalAudioAcquired = digitalAudioAcquired;
    }

    /**
     * @brief  Method to get SubChannel.
     * @return int : SubChannel.
     */
    public int getSubCh() {
        return mSubCh;
    }

    /**
     * @brief Method to set subChannel.
     * @param subCh : subCh.
     */
    public void setSubCh(int subCh) {
        mSubCh = subCh;
    }

    /**
     * @brief  Method to get ImageStatonLogo.
     * @return int : ImageStatonLogo id.
     */
    public int getImageStatonLogo() {
        return mImageStatonLogo;
    }

    /**
     * @brief Method to set ImageStatonLogo.
     * @param imageStatonLogo : ImageStatonLogo id.
     */
    public void setImageStatonLogo(int imageStatonLogo) {
        mImageStatonLogo = imageStatonLogo;
    }

    /**
     * @brief  This method is called for getting PtyInfo.
     * @return PtyInfo : Returns the instance of PtyInfo.
     */
    public PtyInfo getPty() {
        return mPtyInfo;
    }

    /**
     * @brief Method to set the instance of ptyInfo.
     * @param pty : Instance of ptyInfo.
     */
    public void setPty(PtyInfo pty) {
        mPtyInfo = pty;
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
     * @brief  Flatten this object in to a Parcel.
     * @param  dest: The Parcel in which the object should be written.
     * @param  flags: Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mBandMode);
        dest.writeInt(mFrequency);
        dest.writeString(mStationName);
        dest.writeString(mStationShortName);
        dest.writeString(mGenreName);
        dest.writeParcelable(mId, flags);
        dest.writeInt(mSignalStrength);
        dest.writeInt(mTrafficProgram ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeInt(mTrafficAnnouncemnt ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeInt(mStationLogoId);
        dest.writeParcelable(mStationLogoBitmap, flags);
        dest.writeInt(isDabLink ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeInt(isFmLink ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeParcelable(mEnsembleInfo, flags);
        dest.writeParcelable(mDabComponentInfo, flags);
        dest.writeParcelable(mDabServiceInfo, flags);
        dest.writeParcelable(mSxmChannelContent, flags);
        dest.writeInt(mSourceType);
        dest.writeInt(isServiceLink ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeInt(mReception);
        dest.writeParcelable(mPrimaryId, flags);
        dest.writeInt(isRds ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeInt(mBroadcastId);
        dest.writeInt(mDigitalAudioAcquired ? RadioConstants.DEFAULT_ONE : RadioConstants.DEFAULT_VALUE);
        dest.writeInt(mSubCh);
        dest.writeInt(mImageStatonLogo);
        dest.writeParcelable(mPtyInfo, flags);
    }

    @Override
    public int compareTo(@NonNull StationInfo stationInfo) {
        return (this.getStationName()).compareTo(stationInfo.getStationName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        StationInfo that = (StationInfo) o;
        return (mId.getLogicalid()==that.mId.getLogicalid() && (mId.getPhysicalid() == that.getId().getPhysicalid()));
    }

    @Override
    public int hashCode() {
        return Objects.hash(mId);
    }
}
