/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.util.Set;
import java.util.HashSet;

public class BaseBundle {

    private Set<String> keyset = new HashSet();

    public int size() {
        return 0;
    }

    public Set<String> keySet() {
        return keyset;
    }

    public void setKeySet(Set<String> keyset) {
        this.keyset = keyset;
    }

    public int getInt(String key) {
        return 0;
    }

    public Object get(String key) {
        return null;
    }

    public String getString(String key) {
        return new String();
    }

    public void putString(String key, String value) {

    }
}