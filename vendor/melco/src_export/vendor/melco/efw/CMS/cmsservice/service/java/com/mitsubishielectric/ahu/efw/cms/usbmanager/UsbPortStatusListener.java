package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;

import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.Objects;

public class UsbPortStatusListener extends CmsListenerAdapter {

    private final ICmsContext mContext;

    public UsbPortStatusListener(ICmsContext context) {
        mContext = Objects.requireNonNull(context);
    }

    @Override
    public void changedDeviceStatus(int id, int reason, @NonNull DeviceInformation info)
            throws RemoteException {
        if (reason == Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY) {
            String portNumber = info.getExtraData(USB_HUBPORTNUM);
            if (portNumber != null) {
                mContext.getLocalService(IUsbManager.class)
                        .updateUsbPortUsageStatus(Integer.parseInt(portNumber));
            }
        }
    }
}
