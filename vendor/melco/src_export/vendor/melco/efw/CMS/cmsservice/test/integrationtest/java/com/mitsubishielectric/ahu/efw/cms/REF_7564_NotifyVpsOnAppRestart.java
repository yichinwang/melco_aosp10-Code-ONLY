package com.mitsubishielectric.ahu.efw.cms;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

import java.util.List;

public class REF_7564_NotifyVpsOnAppRestart extends BaseOnAppStartIntegrationTest {

    public void testVpsReceivesOnAppRestart() throws RemoteException {
        VpsManagerRepr vps = getVpsManager();
        vps.clearAppRestartNotifications();

        vps.getRegisteredService(Const.CMS_SERVICE).onAppRestart();
        List<String> restartNotifications = vps.getAppRestartNotifications();
        assertEquals(1, restartNotifications.size());
        assertEquals(Const.CMS_SERVICE, restartNotifications.get(0));
    }
}
