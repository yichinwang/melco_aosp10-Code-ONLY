/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.net;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Describes network policy rules.
 *
 */
public final class NetworkPolicyRule implements Parcelable {

    /**
     * Type of network policy rule.
     */
    private final NetworkPolicyType mType;

    /**
     * Exact package name, package regexp or package AID,
     * depends on type argument.
     */
    private final String mValue;

    /**
     * Denies the network access if true, otherwise allows.
     */
    private final boolean mBlock;

    /**
     * Class constructor.
     *
     * @param type  - represent the type of policy
     * @param value - exact package name, package regexp or package AID,
     *                depends on type argument
     * @param block - denies the network access if true, otherwise allows
     */
    public NetworkPolicyRule(NetworkPolicyType type, String value, boolean block) {
        mType = type;
        mValue = value;
        mBlock = block;
    }

    /**
     * Initializes new NetworkPolicyRule from Parcel object.
     *
     * @param in is a parcel object with serialized policy rule.
     */
    private NetworkPolicyRule(Parcel in) {
        mType = NetworkPolicyType.values()[in.readInt()];
        mValue = in.readString();
        mBlock = in.readBoolean();
    }

    /**
     * @return network policy type
     */
    public NetworkPolicyType getType() {
        return mType;
    }

    /**
     * @return exact package name, package regexp or package AID, depends
     *         on type of NetworkPolicyRule
     */
    public String getValue() {
        return mValue;
    }

    /**
     * @return true if access is denied for this value, otherwise returns false
     */
    public boolean isBlocked() {
        return mBlock;
    }

    /**
     * @see Parcelable#describeContents()
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Serializes NetworkPolicyRule to Parcel object.
     *
     * @see Parcelable#writeToParcel(Parcel, int)
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mType.ordinal());
        dest.writeString(mValue);
        dest.writeBoolean(mBlock);
    }

    /**
     * Used by {@link android.os.Binder} object to deserialize NetworkPolicyRule from Parcel.
     */
    public static final Creator<NetworkPolicyRule> CREATOR = new Creator<NetworkPolicyRule>() {
        @Override
        public NetworkPolicyRule createFromParcel(Parcel source) {
            return new NetworkPolicyRule(source);
        }

        @Override
        public NetworkPolicyRule[] newArray(int size) {
            size = Math.max(0, size);
            return new NetworkPolicyRule[size];
        }
    };

    @Override
    public String toString() {
        return "[type=" + mType +
                ", value=" + mValue +
                ", block=" + mBlock + "]";
    }
}
