/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.content.ComponentName;
import android.os.Bundle;

/**
 * Mock of Intent class from android.content SDK
 */
public class Intent {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    static int m_retmode = TST_RETMODE_TRUE;
    public ComponentName componentName;

    public Intent() {
    }

    public Intent(String action) {
    }

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    public void setClassName(String action, String action2) {
    }

    public void setComponent(ComponentName component) {
        componentName = component;
    }

    public void putExtras(Bundle bundle) {
    }

    public Bundle getExtras() {
        if (m_retmode == TST_RETMODE_TRUE) {
            return new Bundle();
        } else return null;
    }

    public boolean getAction() {
        return true;
    }

    public void setAction(String rebootIntentAction) {
    }
}
