/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.environment;

import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ESTABLISHMENT_TIMEOUT_MS;
import static org.mockito.Mockito.spy;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppConfigurationHelper;
import org.junit.Before;
import org.mockito.Mock;

public class PppEnvironment {

    @Mock protected PppConfigurationHelper mPppConfigurationHelper;
    @Mock protected IResultCallback mCallback;

    protected MockActionWrapper mActionWrapper;
    protected MockServiceBinder mServiceBinder;
    protected MockControllerBinder mControllerBinder;

    @Before
    public void setUp() {
        Properties.set(PROP_PPP_ESTABLISHMENT_TIMEOUT_MS, 25);
        mActionWrapper = new MockActionWrapper();

        mServiceBinder = spy(new MockServiceBinder());
        mControllerBinder = spy(new MockControllerBinder(mServiceBinder));

        ExtNetworkManager.setBinder(mServiceBinder);
        ExtNetworkControllerManager.setBinder(mControllerBinder);
    }

    public @interface DiagramReference {
        String value();
    }
}
