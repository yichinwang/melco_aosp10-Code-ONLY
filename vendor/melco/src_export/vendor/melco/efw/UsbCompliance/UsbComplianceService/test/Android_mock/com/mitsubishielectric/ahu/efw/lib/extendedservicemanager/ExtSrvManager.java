/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import android.os.IBinder;
import android.os.Binder;

public class ExtSrvManager {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;

    static int m_retmode = TST_RETMODE_TRUE;

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    public static ExtSrvManager getInstance() {
        if (m_retmode == TST_RETMODE_TRUE) {
            return new ExtSrvManager();
        }
        return null;
    }

    public static void setBinder(IBinder _binder) {

    }

    public static IBinder getService(String _param) {
        if (m_retmode == TST_RETMODE_TRUE) {
            return new Binder();
        } else if (m_retmode == TST_RETMODE_EXCEPTION) {
            throw new NullPointerException();
        } return null;
    }

    public static void addService(String _service, IBinder _binder) {

    }
}
