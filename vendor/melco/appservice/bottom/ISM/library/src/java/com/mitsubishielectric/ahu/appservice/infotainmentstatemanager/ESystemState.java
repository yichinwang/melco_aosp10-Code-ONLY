/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum ESystemState implements Parcelable {
    UNKNOWN,
    SLEEP,
    STANDBY,
    TIMED,
    IDLE,
    FULL,
    LOGISTIC_IDLE,
    BENCH,
    PARTIAL,
    LOGISTIC_STANDBY,
    LOGISTIC_SLEEP;

    private static final int SLEEP_STATE = 0;
    private static final int STANDBY_STATE = 1;
    private static final int TIMED_STATE = 2;
    private static final int IDLE_STATE = 3;
    private static final int FULL_STATE = 4;
    private static final int LOGISTIC_IDLE_STATE = 5;
    private static final int BENCH_STATE = 6;
    private static final int PARTIAL_STATE = 7;
    private static final int LOGISTIC_STANDBY_STATE = 8;
    private static final int LOGISTIC_SLEEP_STATE = 9;

    public static ESystemState fromInt(int intValue) throws IllegalArgumentException {
        ESystemState state = ESystemState.UNKNOWN;

        switch (intValue) {
            case SLEEP_STATE:
                state = ESystemState.SLEEP;
                break;
            case STANDBY_STATE:
                state = ESystemState.STANDBY;
                break;
            case TIMED_STATE:
                state = ESystemState.TIMED;
                break;
            case IDLE_STATE:
                state = ESystemState.IDLE;
                break;
            case FULL_STATE:
                state = ESystemState.FULL;
                break;
            case LOGISTIC_IDLE_STATE:
                state = ESystemState.LOGISTIC_IDLE;
                break;
            case BENCH_STATE:
                state = ESystemState.BENCH;
                break;
            case PARTIAL_STATE:
                state = ESystemState.PARTIAL;
                break;
            case LOGISTIC_STANDBY_STATE:
                state = ESystemState.LOGISTIC_STANDBY;
                break;
            case LOGISTIC_SLEEP_STATE:
                state = ESystemState.LOGISTIC_SLEEP;
                break;
            default:
                throw new IllegalArgumentException();
        }

        return state;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ESystemState> CREATOR =
            new Creator<ESystemState>() {
                @Override
                public ESystemState createFromParcel(final Parcel source) {
                    return ESystemState.values()[source.readInt()];
                }

                @Override
                public ESystemState[] newArray(final int size) {
                    return new ESystemState[size];
                }
            };
}
