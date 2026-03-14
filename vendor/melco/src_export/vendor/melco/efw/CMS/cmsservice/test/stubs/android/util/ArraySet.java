package android.util;

import java.util.Collection;
import java.util.HashSet;

public class ArraySet<T> extends HashSet<T> {

    public boolean addAll(Collection<? extends T> collection) {
        for (T ci : collection) {
            this.add(ci);
        }
        return true;
    }

    public void addAll(ArraySet<? extends T> array) {
        for (T ci : array) {
            this.add(ci);
        }
    }
}
