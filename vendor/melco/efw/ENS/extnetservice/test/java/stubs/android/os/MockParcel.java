package android.os;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MockParcel {

    private Parcel mParcel;
    private List<Object> mValues = new ArrayList<>(256);
    private int mIndex = 0;

    public MockParcel(Parcel parcel) {
        mParcel = parcel;
    }

    public final int readInt() {
        return (int) mValues.get(mIndex++);
    }

    public Long readLong() {
        return (long) mValues.get(mIndex++);
    }

    public final String readString() {
        return (String) mValues.get(mIndex++);
    }

    public final void writeInt(int i) {
        mValues.add(i);
        mIndex++;
    }

    public final void writeLong(long l) {
        mValues.add(l);
        mIndex++;
    }

    public final void writeString(String s) {
        mValues.add(s);
        mIndex++;
    }

    public void setDataPosition(int pos) {
        mIndex = pos;
    }

    public final void writeIntArray(int[] val) {
        writeInt(val.length);
        for (int i = 0; i < val.length; i++) {
            writeInt(val[i]);
        }
    }

    public final void readIntArray(int[] val) {
        int size = readInt();
        for (int i = 0; i < size; i++) {
            val[i] = readInt();
        }
    }

    public final void writeStringArray(String[] val) {
        writeInt(val.length);
        for (int i = 0; i < val.length; i++) {
            writeString(val[i]);
        }
    }

    public final void readStringArray(String[] val) {
        int size = readInt();
        for (int i = 0; i < size; i++) {
            val[i] = readString();
        }
    }

    public final void writeList(List l) {
        writeInt(l.size());
        for (Object o : l) {
            writeObject(o);
        }
    }

    public final void readList(List l, ClassLoader cl) {
        int size = readInt();
        for (int i = 0; i < size; i++) {
            l.add(readObject(cl));
        }
    }

    private void writeObject(Object o) {
        if (o instanceof String) {
            writeInt(0);
            writeString((String) o);
        } else if (o instanceof Integer) {
            writeInt(1);
            writeInt((Integer) o);
        } else if (o instanceof Parcelable) {
            writeInt(2);
            writeParcelable((Parcelable) o, 0);
        } else {
            throw new RuntimeException("Unknown object to be written");
        }
    }

    public Object readObject(ClassLoader cl) {
        int type = readInt();
        if (type == 0) {
            return readString();
        } else if (type == 1) {
            return readInt();
        } else if (type == 2) {
            return readParcelable(cl);
        } else {
            throw new RuntimeException("Unknown object to be read");
        }
    }

    public final void readMap(Map map, ClassLoader classLoader) {
        int size = readInt();
        for (int i = 0; i < size; i++) {
            Object key = readObject(classLoader);
            Object value = readObject(classLoader);
            map.put(key, value);
        }
    }

    public final void writeMap(Map map) {
        writeInt(map.entrySet().size());
        for (Object k : map.keySet()) {
            writeObject(k);
            writeObject(map.get(k));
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
            return (T) c.createFromParcel(mParcel);
        } else {
            return null;
        }
    }

    public final void writeParcelable(Parcelable p, int parcelableFlags) {
        if (p != null) {
            writeString(p.getClass().getCanonicalName());
            p.writeToParcel(mParcel, parcelableFlags);
        } else {
            writeString(null);
        }
    }
}
