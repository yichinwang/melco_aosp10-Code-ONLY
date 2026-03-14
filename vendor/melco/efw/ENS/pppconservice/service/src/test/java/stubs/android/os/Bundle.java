package android.os;

import java.util.HashSet;
import java.util.Set;

public final class Bundle {

    public IBinder getBinder(String name) {
        return null;
    }

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel dest, int flags) {}

    public boolean isEmpty() {
        return true;
    }

    public Set<String> keySet() {
        return new HashSet<>();
    }

    public Object get(String key) {
        return null;
    }
}
