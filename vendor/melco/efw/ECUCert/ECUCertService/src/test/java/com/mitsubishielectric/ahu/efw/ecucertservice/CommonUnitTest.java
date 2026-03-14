/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Intent.class, Common.class, ConnectivityManager.class})
public class CommonUnitTest {
    private Common common;

    @Before
    public void init() {
        common = new Common();
    }

    @Test
    public void startOnlineService() throws Exception {
        Context mContext = mock(Context.class);
        Intent mIntent = mock(Intent.class);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        common.startOnlineService(mContext, true);
    }

    @Test
    public void stopOnlineService() {
        Context mContext = mock(Context.class);
        common.stopOnlineService(mContext);
    }
}
