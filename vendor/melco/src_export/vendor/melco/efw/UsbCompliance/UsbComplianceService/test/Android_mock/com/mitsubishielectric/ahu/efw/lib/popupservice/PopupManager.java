/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.os.IBinder;
import android.os.RemoteException;

public class PopupManager {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_REMOTE_EXCEPTION = 2;
    public static final int TST_RETMODE_ILLEGAL_ARGUMENT_EXCEPTION = 3;

    static private int m_retmode_show = TST_RETMODE_TRUE;
    static private int m_retmode_cancel = TST_RETMODE_TRUE;

    public static void setShowRetMode(int value) {
        m_retmode_show = value;
    }

    static public PopupManager getInstance() {
        return new PopupManager();
    }

    public static void setBinder(IBinder iBinder) {
    }

    public int show(ExtPopupReqInfo reqInfo, ExtPopupNotificationListener listener)
            throws RemoteException {

        if (m_retmode_show == TST_RETMODE_REMOTE_EXCEPTION) {
            throw new RemoteException();
        } else if (m_retmode_show == TST_RETMODE_ILLEGAL_ARGUMENT_EXCEPTION) {
            throw new IllegalArgumentException();
        }
        return 1;
    }
}
