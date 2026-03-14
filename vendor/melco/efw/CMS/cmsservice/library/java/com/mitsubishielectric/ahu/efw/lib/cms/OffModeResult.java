/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.SparseArray;
import java.util.Arrays;

/** Contains the result of OffMode state or requested OFF mode operation. */
public class OffModeResult implements Parcelable {

    public static final Creator<OffModeResult> CREATOR = new OffModeResultCreator();

    public static final int ADAPTER_ID_WIFI_AP = 0;
    public static final int ADAPTER_ID_WIFI_STA = 1;
    public static final int ADAPTER_ID_BT = 2;
    private static final int MAX_ADAPTER_ID = ADAPTER_ID_BT;
    private static final int MIN_STATE_ADAPTER_ID = ADAPTER_ID_WIFI_AP;

    public static final int ADAPTER_STATE_ENABLED = 1;
    public static final int ADAPTER_STATE_DISABLED = 2;
    public static final int ADAPTER_STATE_ERROR = 0; // cannot be switched to required state

    public static final int OFF_MODE_DISABLED = 0;
    public static final int OFF_MODE_ENABLED = 1;
    public static final int OFF_MODE_REJECTED = -2;

    private final int[] mAdapterToState;
    private int mOffModeState;

    public OffModeResult(int offMode) {
        this(offMode, new int[MAX_ADAPTER_ID + 1]);
    }

    private OffModeResult(int offModeState, int[] adapterToState) {
        mOffModeState = offModeState;
        mAdapterToState = adapterToState;
    }

    /**
     * Returns OFF mode state. Possible value are
     *
     * <ul>
     *   <li>{@link #OFF_MODE_DISABLED} - state of OFF mode is disabled
     *   <li>{@link #OFF_MODE_ENABLED} - state of OFF mode is enabled
     *   <li>{@link #OFF_MODE_REJECTED} - requested action for OFF mode is rejected
     * </ul>
     */
    public int getOffModeState() {
        return mOffModeState;
    }

    public void setOffModeState(int state) {
        mOffModeState = state;
    }

    public void setAdapterState(int adapterId, int state) {
        if (adapterId < MIN_STATE_ADAPTER_ID || adapterId > MAX_ADAPTER_ID) {
            throw new IllegalArgumentException(
                    "adapterId="
                            + adapterId
                            + " should be between "
                            + MIN_STATE_ADAPTER_ID
                            + " and "
                            + MAX_ADAPTER_ID);
        }
        mAdapterToState[adapterId] = state;
    }

    /**
     * Provides adapter state by adapter ID.<br>
     * Adapter id must be passed as int value. Please see the following constants:
     * <ul>
     * <li>{@link #ADAPTER_ID_WIFI_AP} - Wi-Fi AP adapter</li>
     * <li>{@link #ADAPTER_ID_WIFI_STA} - Wi-Fi STA adapter</li>
     * <li>{@link #ADAPTER_ID_BT} - Bluetooth adapter</li>
     * </ul>
     * <br>
     * Possible adapter state is defined with following contains:
     * <ul>
     * <li>{@link #ADAPTER_STATE_DISABLED} - State of adapter is disabled</li>
     * <li>{@link #ADAPTER_STATE_ENABLED} - State of adapter is enabled</li>
     * <li>{@link #ADAPTER_STATE_ERROR} - State of adapter is undefined or in error state</li>
     * </ul>
     * <br>
     * Example:
     * <pre>
     * <code>
     *     OffModeResult result = ....;
     *     int btState = result.getAdapterState(OffModeResult.ADAPTER_ID_BT);
     *     if (btState == OffModeResult.ADAPTER_STATE_ENABLED) {
     *         // state of BT adapter is enabled
     *     }
     * </code>
     *
     * @param adapterId id of wireless adapter
     * @return state of adapter of wireless adapter
     */
    public int getAdapterState(int adapterId) {
        if (adapterId < MIN_STATE_ADAPTER_ID || adapterId > MAX_ADAPTER_ID) {
            throw new IllegalArgumentException(
                    "adapterId="
                            + adapterId
                            + " should be between "
                            + MIN_STATE_ADAPTER_ID
                            + " and "
                            + MAX_ADAPTER_ID);
        }
        return mAdapterToState[adapterId];
    }

    /**
     * Returns all adapters state in OffModeResult as Map "adapter id" to "adapter state". <br>
     * Please see {@link #getAdapterState(int)}
     */
    public SparseArray<Integer> getAdaptersToStates() {
        SparseArray<Integer> result = new SparseArray<>();
        for (int i = 0; i < mAdapterToState.length; ++i) {
            result.append(i, mAdapterToState[i]);
        }
        return result;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mOffModeState);
        out.writeIntArray(mAdapterToState);
    }

    public String asReadableString() {
        StringBuilder sb = new StringBuilder();
        sb.append("OMR{state:").append(offModeStateToString(mOffModeState)).append(", ");
        for (int i = MIN_STATE_ADAPTER_ID; i < MAX_ADAPTER_ID + 1; i++) {
            if (i > MIN_STATE_ADAPTER_ID) {
                sb.append(", ");
            }
            sb.append(adapterIdToString(i))
                    .append(": ")
                    .append(adapterStateToString(mAdapterToState[i]));
        }
        return sb.append("}").toString();
    }

    public static String offModeStateToString(int state) {
        String result;
        switch (state) {
            case OFF_MODE_DISABLED:
                result = "OFF_MODE_DISABLE";
                break;
            case OFF_MODE_ENABLED:
                result = "OFF_MODE_ENABLE";
                break;
            case OFF_MODE_REJECTED:
                result = "OFF_MODE_REJECTED";
                break;
            default:
                throw new IllegalArgumentException("Unknown state: " + state);
        }
        return result;
    }

    public static String adapterStateToString(int state) {
        String result;
        switch (state) {
            case ADAPTER_STATE_DISABLED:
                result = "DISABLED";
                break;
            case ADAPTER_STATE_ENABLED:
                result = "ENABLED";
                break;
            case ADAPTER_STATE_ERROR:
                result = "ERROR";
                break;
            default:
                throw new IllegalArgumentException("Unknown state: " + state);
        }
        return result;
    }

    public static String adapterIdToString(int id) {
        String result;
        switch (id) {
            case ADAPTER_ID_WIFI_AP:
                result = "AP";
                break;
            case ADAPTER_ID_WIFI_STA:
                result = "STA";
                break;
            case ADAPTER_ID_BT:
                result = "BT";
                break;
            default:
                throw new IllegalArgumentException("Unknown id: " + id);
        }
        return result;
    }

    /**
     * Logdog format string.
     *
     * @return
     */
    @Override
    public String toString() {
        return "OMR{" + "oms:" + mOffModeState + ", as:" + Arrays.toString(mAdapterToState) + '}';
    }

    private static final class OffModeResultCreator implements Creator<OffModeResult> {

        @Override
        public OffModeResult createFromParcel(Parcel in) {
            int offModeState = in.readInt();

            int[] adapterToState = new int[MAX_ADAPTER_ID + 1];
            in.readIntArray(adapterToState);

            return new OffModeResult(offModeState, adapterToState);
        }

        @Override
        public OffModeResult[] newArray(int size) {
            return new OffModeResult[size];
        }
    }
}
