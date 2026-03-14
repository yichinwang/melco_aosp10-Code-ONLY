/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.os.Bundle;

/**
 * Mock of Intent class from android.content SDK
 */
public class Intent {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;

    static int m_retmode = TST_RETMODE_TRUE;

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    public void setClassName(String action, String action2) {
    }

    public Bundle getExtras() {
        if (m_retmode == TST_RETMODE_TRUE) {
            return new Bundle();
        } else return null;
    }
}
