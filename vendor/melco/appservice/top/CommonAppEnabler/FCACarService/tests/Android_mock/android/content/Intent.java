/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import java.util.Map;
import java.util.HashMap;

import android.os.Bundle;

/**
 * Mock of Intent class from android.content SDK
 */
public class Intent {
    public String mAction = "";
    public String mPack = "";

    public Map<String, Object> mExtra = new HashMap();

    public Intent () {
    }

    public Intent (String action) {
        mAction = action;
    }

    public void setClassName (String pack, String action) {
        mAction = action;
        mPack = pack;
    }

    public boolean hasExtra (String name) {
        return mExtra.containsKey(name);
    }

    public boolean getBooleanExtra (String name, boolean defaultValue) {
        if (mExtra.containsKey(name)) {
            Object value = mExtra.get(name);
            if (value instanceof Boolean) {
                return (Boolean)value;
            }
        }
        return defaultValue;
    }

    public Intent setPackage (String packageName) {
        mPack = packageName;
        return this;
    }

    public <T extends Object> Intent putExtra (String name, T value) {
        mExtra.put(name, value);
        return this;
    }

}
