/**
 * @file        BalanceFadeValues.java
 * @brief       Class for audio settings balance and fade
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for holding  audio settings balance and fade values.
 */
public class BalanceFadeValues implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<BalanceFadeValues> CREATOR = new Creator<BalanceFadeValues>() {
        @Override
        public BalanceFadeValues createFromParcel(Parcel in) {
            return new BalanceFadeValues(in);
        }

        @Override
        public BalanceFadeValues[] newArray(int size) {
            return new BalanceFadeValues[size];
        }
    };

    /**
     * Variable to store key event.
     */
    private int mKeyEvent;

    /**
     * Variable to store balance value.
     */
    private int mBalance;

    /**
     * Variable to store fade value.
     */
    private int mFade;

    /**
     * Variable to store balance pixel value.
     */
    private float mBalancePixelPosition;

    /**
     * Variable to store balance pixel value.
     */
    private float mFadePixelPosition;

    /**
     * @brief Constructor for this class.
     * @param keyEvent : Key event for balance and fade.
     * @param balance :  Balance value
     * @param fade : Fade value
     */
    public BalanceFadeValues(int keyEvent, int balance, int fade, float balancePixelPosition,
                             float fadePixelPosition) {
        mKeyEvent = keyEvent;
        mBalance = balance;
        mFade = fade;
        mBalancePixelPosition = balancePixelPosition;
        mFadePixelPosition = fadePixelPosition;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public BalanceFadeValues(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeInt(mKeyEvent);
            dest.writeInt(mBalance);
            dest.writeInt(mFade);
            dest.writeFloat(mBalancePixelPosition);
            dest.writeFloat(mFadePixelPosition);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object dest is null");
        }
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mKeyEvent = in.readInt();
            mBalance = in.readInt();
            mFade = in.readInt();
            mBalancePixelPosition = in.readFloat();
            mFadePixelPosition = in.readFloat();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to get key event
     * @return int : key event
     */
    public int getKeyEvent() {
        return mKeyEvent;
    }

    /**
     * @brief Method to set key event
     * @param keyEvent : Key event
     */
    public void setKeyEvent(int keyEvent) {
        mKeyEvent = keyEvent;
    }

    /**
     * @brief Method to get balance
     * @return int : balance
     */
    public int getBalance() {
        return mBalance;
    }

    /**
     * @brief Method to set balance
     * @param balance : Balance
     */
    public void setBalance(int balance) {
        mBalance = balance;
    }

    /**
     * @brief Method to get fade
     * @return int : fade
     */
    public int getFade() {
        return mFade;
    }

    /**
     * @brief Method to set fade
     * @param fade : Fade
     */
    public void setFade(int fade) {
        mFade = fade;
    }

    /**
     * @brief Method to get balance pixel position value
     * @return float : balance pixel position value
     */
    public float getBalancePixelPosition() {
        return mBalancePixelPosition;
    }

    /**
     * @brief Method to set balance pixel position value
     * @param balancePixelPosition : balance pixel position value
     */
    public void setBalancePixelPosition(float balancePixelPosition) {
        mBalancePixelPosition = balancePixelPosition;
    }

    /**
     * @brief Method to get fade pixel position value
     * @return float : Fade pixel position value
     */
    public float getFadePixelPosition() {
        return mFadePixelPosition;
    }

    /**
     * @brief Method to set fade pixel position value
     * @param fadePixelPosition : Fade pixel position value
     */
    public void setFadePixelPosition(float fadePixelPosition) {
        mFadePixelPosition = fadePixelPosition;
    }
}