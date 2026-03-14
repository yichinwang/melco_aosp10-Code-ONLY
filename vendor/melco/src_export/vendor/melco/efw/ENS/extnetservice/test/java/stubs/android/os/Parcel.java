/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import android.support.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Parcel {
    public static int SIZE = 256;
    private Integer[] mIntArr;
    private Long[] mLongArr;
    private String[] mStrArr;
    private byte[] mByteArr;
    private int mReadCounter;
    private int mWriteCounter;

    private Parcel() {
        mIntArr = new Integer[SIZE];
        mLongArr = new Long[SIZE];
        mStrArr = new String[SIZE];
        mByteArr = new byte[SIZE];
        mReadCounter = 0;
        mWriteCounter = 0;
    }

    public static Parcel obtain() {
        return new Parcel();
    }

    public final int readInt() {
        return mIntArr[mReadCounter++];
    }

    public final long readLong() {
        return mLongArr[mReadCounter++];
    }

    public final String readString() {
        return mStrArr[mReadCounter++];
    }

    public final byte readByte() {
        return mByteArr[mReadCounter++];
    }

    public final boolean readBoolean() {
        return mIntArr[mReadCounter++] == 1;
    }

    public final void writeInt(int i) {
        mIntArr[mWriteCounter++] = i;
    }

    public final void writeLong(long i) {
        mLongArr[mWriteCounter++] = i;
    }

    public final void writeString(String s) {
        mStrArr[mWriteCounter++] = s;
    }

    public final void writeByte(byte s) {
        mByteArr[mWriteCounter++] = s;
    }

    public final void writeBoolean(boolean b) {
        mIntArr[mWriteCounter++] = b ? 1 : 0;
    }

    public final void writeIntArray(int[] val) {
        for (int i = 0; i < val.length; i++) {
            mIntArr[mWriteCounter++] = val[i];
        }
    }

    public void writeStringArray(String[] val) {
        for (int i = 0; i < val.length; i++) {
            mStrArr[mWriteCounter++] = val[i];
        }
    }

    public final void readIntArray(int[] val) {
        for (int i = 0; i < val.length; i++) {
            val[i] = mIntArr[mReadCounter++];
        }
    }

    public void readStringArray(String[] val) {
        for (int i = 0; i < val.length; i++) {
            val[i] = mStrArr[mReadCounter++];
        }
    }

    public final void setDataPosition(int pos) {
        mReadCounter = pos;
        mWriteCounter = pos;
    }

    public void recycle() {}

    public final void writeInterfaceToken(String interfaceName) {}

    public final void writeStrongBinder(IBinder val) {}

    public final void readException() {}

    public final void readList(List outVal, @Nullable ClassLoader loader) {
        int N = readInt();
        while (N > 0) {
            Object value = readParcelable(loader);
            outVal.add(value);
            N--;
        }
    }

    public final void writeList(List val) {
        if (val == null) {
            writeInt(-1);
            return;
        }
        int N = val.size();
        int i = 0;
        writeInt(N);

        while (i < N) {
            Object v = val.get(i);
            if (v instanceof String) {
                writeString((String) v);
            } else if (v instanceof Parcelable) {
                writeParcelable((Parcelable) v, 0);
            }
            i++;
        }
    }

    public final void writeStringList(@Nullable List<String> val) {
        if (val == null) {
            writeInt(-1);
            return;
        }
        int N = val.size();
        int i = 0;
        writeInt(N);
        while (i < N) {
            writeString(val.get(i));
            i++;
        }
    }

    public final ArrayList<String> createStringArrayList() {
        int N;
        try {
            N = readInt();
        } catch (Exception e) {
            N = -1;
        }
        if (N < 0) {
            return null;
        }
        ArrayList<String> l = new ArrayList<String>(N);
        while (N > 0) {
            l.add(readString());
            N--;
        }
        return l;
    }

    public final void readMap(Map map, ClassLoader classLoader) {
        int size = readInt();
        while (size-- > 0) {
            String key = readString();
            if (readInt() == 0) {
                String v = readString();
                map.put(key, v);
            } else {
                Integer v = readInt();
                map.put(key, v);
            }
        }
    }

    public final void writeMap(Map map) {

        writeInt(map.entrySet().size());

        for (Map.Entry<String, Object> e : ((Map<String, Object>) map).entrySet()) {
            writeString(e.getKey());

            Object v = e.getValue();
            if (v instanceof String) {
                writeInt(0);
                writeString((String) v);
            } else if (v instanceof Integer) {
                writeInt(1);
                writeInt((Integer) v);
            } else {

            }
        }
    }

    public final <T extends Parcelable> T readParcelable(ClassLoader loader) {
        String className = readString();
        if (className != null) {
            Class<?> aClass = null;
            try {
                aClass = loader.loadClass(className);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
            Field creator = null;
            try {
                creator = aClass.getField("CREATOR");
            } catch (NoSuchFieldException e) {
                e.printStackTrace();
            }
            Parcelable.Creator c = null;
            try {
                c = (Parcelable.Creator) creator.get(null);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
            return (T) c.createFromParcel(this);
        } else {
            return null;
        }
    }

    public final void writeParcelable(Parcelable p, int parcelableFlags) {
        if (p != null) {
            writeString(p.getClass().getCanonicalName());
            p.writeToParcel(this, parcelableFlags);
        } else {
            writeString(null);
        }
    }
}
