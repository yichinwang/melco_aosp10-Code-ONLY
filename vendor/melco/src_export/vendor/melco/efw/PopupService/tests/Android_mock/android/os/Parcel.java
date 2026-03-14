/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public final class Parcel {

    public final void writeByte(byte val) {
        //writeInt(val);
    }

    public final byte readByte() {
        //return (byte)(readInt() & 0xff);
        return 0;
    }

    public final void writeInt(int val) {

    }

    public final void writeBundle(Bundle val) {

    }

    public final void writeIntArray(int[] val) {

    }

    public final int readInt() {
        return 0;
    }

    public final Bundle readBundle() {
        return new Bundle();
    }

    public final int[] createIntArray() {
        int[] val = { 1, 2, 3 };
        return val;
    }

    public final void writeParcelable(Parcelable p, int parcelableFlags) {

    }

    public final <T extends Parcelable> T readParcelable(ClassLoader loader) {
        return null;
    }
}