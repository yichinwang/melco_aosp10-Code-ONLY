/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

/**
 * Mock of Bundle class from android.os SDK
 */
public class Bundle {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    static int m_retmode = TST_RETMODE_TRUE;

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    public void putBinder(String logTag, IBinder _Binder) {
    }

    public IBinder getBinder(String _name) {
        if (m_retmode == TST_RETMODE_TRUE) {
            return new Binder();
        } else return null;
    }
}
