package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

public class REF_6976_registerEsmOnStartCommand extends BaseIntegrationTest {

    public void testWithIntentFromVps() {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        doAnswer(i -> mock(IBinder.class)).when(bundle).getBinder(Const.ESM_SERVICE);
        doAnswer(i -> bundle).when(intent).getExtras();

        CmsContextIntegration cmsContext = getCmsContext();
        int startResult = cmsContext.onStartCommand(intent, 0, 0);
        assertEquals(Service.START_STICKY, startResult);
        assertNotNull(getExtSrvManager().getService(Const.CMS_SERVICE));
    }

    public void testWithEmptyIntentFromVps() {
        CmsContextIntegration cmsContext = getCmsContext();
        int startResult = cmsContext.onStartCommand(null, 0, 0);
        assertEquals(Service.START_STICKY, startResult);
        assertNull(getExtSrvManager().getService(Const.CMS_SERVICE));
    }
}
