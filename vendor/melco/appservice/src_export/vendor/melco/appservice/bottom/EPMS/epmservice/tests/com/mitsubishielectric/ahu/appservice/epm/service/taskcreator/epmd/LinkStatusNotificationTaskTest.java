/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LinkStatusNotificationTask.class})
public class LinkStatusNotificationTaskTest {
    @Mock private ILinkStatusNotification mockILinkStatusNotification;

    private LinkStatusNotificationTask linkStatusNotificationTask;

    @Before
    public void init() {
        linkStatusNotificationTask =
                new LinkStatusNotificationTask(mockILinkStatusNotification, true);
    }

    @Test
    public void run() throws Exception {
        linkStatusNotificationTask.run();
        verify(mockILinkStatusNotification).notifyLinkStatus(anyBoolean());
    }
}
