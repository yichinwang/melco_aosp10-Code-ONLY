package android.os;

import java.lang.reflect.Field;
import java.util.Map;

public class Parcel {
    public static int SIZE = 256;
    private final Integer[] mIntArr;
    private final String[] mStrArr;
    private int pr;
    private int pw;

    public Parcel() {
        mIntArr = new Integer[SIZE];
        mStrArr = new String[SIZE];
        pr = 0;
        pw = 0;
    }

    public static Parcel obtain() {
        return new Parcel();
    }

    public void recycle() {
        pr = 0;
        pw = 0;
    }

    public void writeInterfaceToken(String s) {}

    public final int readInt() {
        return mIntArr[pr++];
    }

    public final String readString() {
        return mStrArr[pr++];
    }

    public final boolean readBoolean() {
        return mIntArr[pr++] == 1;
    }

    public final void writeInt(int i) {
        mIntArr[pw++] = i;
    }

    public final void writeString(String s) {
        mStrArr[pw++] = s;
    }

    public final void writeBoolean(boolean b) {
        mIntArr[pw++] = b ? 1 : 0;
    }

    public final void writeIntArray(int[] val) {
        for (int i = 0; i < val.length; i++) {
            mIntArr[pw++] = val[i];
        }
    }

    public final void readIntArray(int[] val) {
        for (int i = 0; i < val.length; i++) {
            val[i] = mIntArr[pr++];
        }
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

    public final <T extends Parcelable> void writeParcelable(T p, int parcelableFlags) {
        if (p != null) {
            writeString(p.getClass().getCanonicalName());
            p.writeToParcel(this, parcelableFlags);
        } else {
            writeString(null);
        }
    }
}
