/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.os.Bundle;
import android.content.ComponentName;

/**
 * Mock of Intent class from android.content SDK
 */
public class Intent {

    public ComponentName componentName;
    public static boolean m_hasextra;
    public static boolean m_ret;

    public Intent () {
    }

    public Intent (String action) {
    }

    public void setComponent(ComponentName component) {
        componentName = component;
    }

    public void putExtras(Bundle bundle) {
    }

    public void setAction(String rebootIntentAction) {
    }

    public boolean hasExtra (String name) {
        return m_hasextra;
    }

    public boolean getBooleanExtra (String name, boolean defaultValue) {
        if (m_hasextra)
            return m_ret;
        return false;
    }

    public Intent setPackage (String packageName) {
        return this;
    }

    public Intent putExtra (String name, String value) {
        return this;
    }
}
