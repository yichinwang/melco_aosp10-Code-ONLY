package android.os;

import java.util.UUID;

public class ParcelUuid implements Parcelable {

    private final UUID mUuid;

    /**
     * Constructor creates a ParcelUuid instance from the given {@link UUID}.
     *
     * @param uuid UUID
     */
    public ParcelUuid(UUID uuid) {
        mUuid = uuid;
    }

    /**
     * Creates a new ParcelUuid from a string representation of {@link UUID}.
     *
     * @param uuid the UUID string to parse.
     * @return a ParcelUuid instance.
     * @throws NullPointerException if {@code uuid} is {@code null}.
     * @throws IllegalArgumentException if {@code uuid} is not formatted correctly.
     */
    public static ParcelUuid fromString(String uuid) {
        return new ParcelUuid(UUID.fromString(uuid));
    }

    /**
     * Get the {@link UUID} represented by the ParcelUuid.
     *
     * @return UUID contained in the ParcelUuid.
     */
    public UUID getUuid() {
        return mUuid;
    }

    /**
     * Returns a string representation of the ParcelUuid For example:
     * 0000110B-0000-1000-8000-00805F9B34FB will be the return value.
     *
     * @return a String instance.
     */
    @Override
    public String toString() {
        return mUuid.toString();
    }

    @Override
    public int hashCode() {
        return mUuid.hashCode();
    }

    /**
     * Compares this ParcelUuid to another object for equality. If {@code object} is not {@code
     * null}, is a ParcelUuid instance, and all bits are equal, then {@code true} is returned.
     *
     * @param object the {@code Object} to compare to.
     * @return {@code true} if this ParcelUuid is equal to {@code object} or {@code false} if not.
     */
    @Override
    public boolean equals(Object object) {
        if (object == null) {
            return false;
        }
        if (this == object) {
            return true;
        }
        if (!(object instanceof ParcelUuid)) {
            return false;
        }
        ParcelUuid that = (ParcelUuid) object;
        return (this.mUuid.equals(that.getUuid()));
    }

    public static final Creator<ParcelUuid> CREATOR =
            new Creator<ParcelUuid>() {
                public ParcelUuid createFromParcel(Parcel source) {
                    long mostSigBits = source.readLong();
                    long leastSigBits = source.readLong();
                    UUID uuid = new UUID(mostSigBits, leastSigBits);
                    return new ParcelUuid(uuid);
                }

                public ParcelUuid[] newArray(int size) {
                    return new ParcelUuid[size];
                }
            };

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(mUuid.getMostSignificantBits());
        dest.writeLong(mUuid.getLeastSignificantBits());
    }
}
