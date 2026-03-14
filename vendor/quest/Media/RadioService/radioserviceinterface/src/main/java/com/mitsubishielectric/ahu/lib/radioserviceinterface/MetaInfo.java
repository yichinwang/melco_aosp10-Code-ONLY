/**
 * @file      MetaInfo.java
 * @brief     This is the class for radio stations MetaData
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio MetaInfo class
 */
public class MetaInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<MetaInfo> CREATOR = new Creator<MetaInfo>() {

        // Return the instances of  StationInfo Parcelable class.
        public MetaInfo createFromParcel(Parcel source) {
            return new MetaInfo(source);
        }

        //Return the the size of StationInfo
        public MetaInfo[] newArray(int size) {
            return new MetaInfo[size];
        }
    };

    /**
     * Member variable for keeping the title name.
     */
    private String mTitle;

    /**
     * Member variable for keeping the artist name.
     */
    private String mArtist;

    /**
     * Member variable for keeping the album name.
     */
    private String mAlbum;

    /**
     * Member variable for keeping station name.
     */
    private String mProgramName;

    /**
     * Member variable for keeping icon.
     */
    private String mIcon;

    /**
     * Member variable for keeping StationInfo.
     */
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the composer name.
     */
    private String mComposer;

    /**
     * Member variable for keeping the conductor name.
     */
    private String mConductor;

    /**
     * Member variable for keeping the band name.
     */
    private String mBand;

    /**
     * Member variable for keeping the comment.
     */
    private String mComment;

    /**
     * Member variable for keeping the composition type.
     */
    private String mComposition;

    /**
     * Member variable for keeping the movement form.
     */
    private String mMovement;

    /**
     * Member variable for keeping the radio text.
     */
    private String mRadioText;

    /**
     * Member variable for keeping album art Id
     */
    private int mAlbumArtId;

    /**
     * Member variable for keeping Album Art bitmap
     */
    private Bitmap mAlbumArtBitmap;

    /**
     * Member variable for keeping genre name
     */
    private String mGenre;

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mTitle : " + mTitle);
        strBuffer.append(", mArtist : " + mArtist);
        strBuffer.append(", mAlbum : " + mAlbum);
        strBuffer.append(", mComposer : " + mComposer);
        strBuffer.append(", mConductor : " + mConductor);
        strBuffer.append(", mBand : " + mBand);
        strBuffer.append(", mComment : " + mComment);
        strBuffer.append(", mComposition : " + mComposition);
        strBuffer.append(", mMovement : " + mMovement);
        strBuffer.append(", mProgramName : " + mProgramName);
        strBuffer.append(", mIcon : " + mIcon);
        strBuffer.append(", mStationInfo : " + mStationInfo);
        strBuffer.append(", mRadioText : " + mRadioText);
        strBuffer.append(", mAlbumArtBitmap : " + mAlbumArtBitmap);
        strBuffer.append(", mGenre : " + mGenre);
        return strBuffer.toString();
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected MetaInfo(Parcel in) {
        mTitle = in.readString();
        mArtist = in.readString();
        mAlbum = in.readString();
        mProgramName = in.readString();
        mIcon = in.readString();
        mComposer = in.readString();
        mConductor = in.readString();
        mBand = in.readString();
        mComment = in.readString();
        mComposition = in.readString();
        mMovement = in.readString();
        mStationInfo = in.readParcelable(StationInfo.class.getClassLoader());
        mRadioText = in.readString();
        mAlbumArtId = in.readInt();
        mAlbumArtBitmap = in.readParcelable(Bitmap.class.getClassLoader());
        mGenre = in.readString();
    }

    /**
     * @brief  This is the default constructor for MetaInfo.
     */
    public MetaInfo() {
    }

    /**
     * @brief  This is the parametrized constructor for MetaInfo.
     * @param  title: playing program title name.
     * @param  artist: playing program artist name.
     * @param  album: playing program album name.
     * @param  composer: playing program composer name.
     * @param  conductor: playing program conductor name.
     * @param  band: playing program band name.
     * @param  comment: playing program comments.
     * @param  composition: playing program composition name.
     * @param  movement: playing program movement form.
     */
    public MetaInfo(String title, String artist, String album, String composer, String conductor
            , String band, String comment, String composition, String movement, String radioText, String genre) {
        mTitle = title;
        mArtist = artist;
        mAlbum = album;
        mComposer = composer;
        mConductor = conductor;
        mBand = band;
        mComment = comment;
        mComposition = composition;
        mMovement = movement;
        mRadioText = radioText;
        mGenre = genre;
    }

    /**
     * @brief  This method is called for getting genre name
     * @return String: returns genre name
     */

    public String getGenre() {
        return mGenre;
    }

    /**
     * @brief  This method is called for set the genre name
     * @param  genre: genre name
     */

    public void setGenre(String genre) {
        mGenre = genre;
    }

    /**
     * @brief  This method is called for getting title name
     * @return String: returns title name
     */
    public String getTitle() {
        return mTitle;
    }

    /**
     * @brief  This method is called for set the title name
     * @param  title: title name
     */
    public void setTitle(String title) {
        mTitle = title;
    }

    /**
     * @brief  This method is called for getting artist name
     * @return String: returns artist name
     */
    public String getArtist() {
        return mArtist;
    }

    /**
     * @brief  This method is called for set artist name
     * @param  artist: artist name
     */
    public void setArtist(String artist) {
        mArtist = artist;
    }

    /**
     * @brief  This method is called for getting album name
     * @return String: returns album name
     */
    public String getAlbum() {
        return mAlbum;
    }

    /**
     * @brief  This method is called for set album name
     * @param  album: album name
     */
    public void setAlbum(String album) {
        mAlbum = album;
    }

    /**
     * @brief  This method is called for getting station name.
     * @return String : Returns station name.
     */
    public String getProgramName() {
        return mProgramName;
    }

    /**
     * @brief This method is called to set station name.
     * @param programName : Station name.
     */
    public void setProgramName(String programName) {
        mProgramName = programName;
    }

    /**
     * @brief  This method is called to get icon.
     * @return String : Returns icon.
     */
    public String getIcon() {
        return mIcon;
    }

    /**
     * @brief This method is called to set icon.
     * @param icon : Icon name.
     */
    public void setIcon(String icon) {
        mIcon = icon;
    }

    /**
     * @brief  This method is called to get StationInfo.
     * @return StationInfo : Returns StationInfo.
     */
    public StationInfo getStationInfo() {
        return mStationInfo;
    }

    /**
     * @brief Ths method is called to set StationInfo.
     * @param stationInfo : Instance of StationInfo.
     */
    public void setStationInfo(StationInfo stationInfo) {
        mStationInfo = stationInfo;
    }

    /**
     * @brief  This method is called for getting composer name.
     * @return String: Returns composer name.
     */
    public String getComposer() {
        return mComposer;
    }

    /**
     * @brief  This method is called for set composer name.
     * @param  composer: Composer name.
     */
    public void setComposer(String composer) {
        mComposer = composer;
    }

    /**
     * @brief  This method is called for getting conductor name.
     * @return String: Returns conductor name.
     */
    public String getConductor() {
        return mConductor;
    }

    /**
     * @brief  This method is called for set conductor name.
     * @param  conductor: Conductor name.
     */
    public void setConductor(String conductor) {
        mConductor = conductor;
    }

    /**
     * @brief  This method is called for getting band name.
     * @return String: Returns band name.
     */
    public String getBand() {
        return mBand;
    }

    /**
     * @brief  This method is called for set band name.
     * @param  band: Band name.
     */
    public void setBand(String band) {
        mBand = band;
    }

    /**
     * @brief  This method is called for getting comment metadata.
     * @return String: Returns comment metadata.
     */
    public String getComment() {
        return mComment;
    }

    /**
     * @brief  This method is called for set comment metadata.
     * @param  comment: Metadata comment.
     */
    public void setComment(String comment) {
        mComment = comment;
    }

    /**
     * @brief  This method is called for getting composition type.
     * @return String: Returns composition type.
     */
    public String getComposition() {
        return mComposition;
    }

    /**
     * @brief  This method is called for set composition type.
     * @param  composition: Composition type.
     */
    public void setComposition(String composition) {
        mComposition = composition;
    }

    /**
     * @brief  This method is called for getting movement form.
     * @return String: Returns movement form.
     */
    public String getMovement() {
        return mMovement;
    }

    /**
     * @brief  This method is called for set movement form.
     * @param  movement: Movement form.
     */
    public void setMovement(String movement) {
        mMovement = movement;
    }

    /**
     * @brief  This method is called for getting album art id.
     * @return int: Returns album art id.
     */
    public int getAlbumArtId() {
        return mAlbumArtId;
    }

    /**
     * @brief  This method is called for setting album art id.
     * @param  albumArtId: Station logo id.
     */
    public void setAlbumArtId(int albumArtId) {
        mAlbumArtId = albumArtId;
    }

    /**
     * @brief  This method is called for getting album art bitmap.
     * @return Uri: Returns album art bitmap.
     */
    public Bitmap getAlbumArtBitmap() {
        return mAlbumArtBitmap;
    }

    /**
     * @brief  This method is called for setting album art bitmap.
     * @param  albumArtBitmap: Station logo bitmap.
     */
    public void setAlbumArtBitmap(Bitmap albumArtBitmap) {
        mAlbumArtBitmap = albumArtBitmap;
    }

    /**
     * @brief  This method is called for getting radio text.
     * @return String: Returns radio text.
     */
    public String getRadioText() {
        return mRadioText;
    }

    /**
     * @brief  This method is called for set radio text.
     * @param  radioText: Radio text.
     */
    public void setRadioText(String radioText) {
        mRadioText = radioText;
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
        dest.writeString(mTitle);
        dest.writeString(mArtist);
        dest.writeString(mAlbum);
        dest.writeString(mProgramName);
        dest.writeString(mIcon);
        dest.writeString(mComposer);
        dest.writeString(mConductor);
        dest.writeString(mBand);
        dest.writeString(mComment);
        dest.writeString(mComposition);
        dest.writeString(mMovement);
        dest.writeParcelable(mStationInfo,flags);
        dest.writeString(mRadioText);
        dest.writeInt(mAlbumArtId);
        dest.writeParcelable(mAlbumArtBitmap, flags);
        dest.writeString(mGenre);
    }
}
