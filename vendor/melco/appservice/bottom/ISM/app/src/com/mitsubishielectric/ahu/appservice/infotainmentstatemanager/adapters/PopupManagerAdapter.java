/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import java.util.Objects;

public final class PopupManagerAdapter implements IPopupManagerAdapter {
    private final PopupManager mPopupManager;

    public PopupManagerAdapter(PopupManager popupManager) {
        mPopupManager =
                Objects.requireNonNull(
                        popupManager,
                        "ISM.PopupManagerAdapter: " + "PopupManager should be not null");
    }

    @Override
    public int show(ExtPopupReqInfo popupReqInfo, ExtPopupNotificationListener listener)
            throws RemoteException {
        return mPopupManager.show(popupReqInfo, listener);
    }

    @Override
    public boolean cancel(int receiptNumber, boolean needReply) throws RemoteException {
        return mPopupManager.cancel(receiptNumber, needReply);
    }
}
