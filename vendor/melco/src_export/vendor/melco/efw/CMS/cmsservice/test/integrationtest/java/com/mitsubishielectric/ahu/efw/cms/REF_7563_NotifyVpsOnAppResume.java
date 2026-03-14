package com.mitsubishielectric.ahu.efw.cms;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

import java.util.List;

public class REF_7563_NotifyVpsOnAppResume extends BaseOnAppStartIntegrationTest {

    public void testVpsReceivesOnAppResume() throws RemoteException {
        VpsManagerRepr vps = getVpsManager();
        vps.clearAppResumeNotifications();

        vps.getRegisteredService(Const.CMS_SERVICE).onAppResume();
        List<String> resumeNotifications = vps.getAppResumeNotifications();
        assertEquals(1, resumeNotifications.size());
        assertEquals(Const.CMS_SERVICE, resumeNotifications.get(0));
    }

}
