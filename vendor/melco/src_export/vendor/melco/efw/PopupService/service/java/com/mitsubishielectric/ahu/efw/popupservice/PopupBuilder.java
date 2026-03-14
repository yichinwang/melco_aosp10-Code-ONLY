/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.lang.RuntimeException;

public class PopupBuilder {

    static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "PopupBuilder";

    private Context mContext;

    private PopupInfo mPopupInfo;

    /**
     * Constructor.
     */
    public PopupBuilder(Context context, PopupInfo popupInfo) {
        mContext = context;
        mPopupInfo = popupInfo;
    }

    /**
     * build.
     *
     * @return popup
     */
    public ExtPopup build() {
        BaseExtPopupReqInfo reqInfo = mPopupInfo.getPopupReqInfo();
        ExtPopupReqInfo extPopupReqInfo = (ExtPopupReqInfo)reqInfo;
        ExtPopup extPopup = new ExtPopup(mContext);
        try {
            extPopup.build(extPopupReqInfo, mPopupInfo.getReceiptNumber(), mPopupInfo.getListener());
        } catch (RuntimeException e) {
            Logger.e(TAG, "build_", e);
            e.printStackTrace();
            IPopupNotificationListener listener = mPopupInfo.getListener();
            if (listener != null) {
                try {
                    listener.onStateChanged(PopupConstants.DISPLAY_STATUS_ERROR,
                            PopupConstants.ERROR_REMOTE_VIEWS,
                            mPopupInfo.getReceiptNumber());
                } catch (RemoteException re) {
                    re.printStackTrace();
                }
            }
            return null;
        }
        return extPopup;
    }
}
