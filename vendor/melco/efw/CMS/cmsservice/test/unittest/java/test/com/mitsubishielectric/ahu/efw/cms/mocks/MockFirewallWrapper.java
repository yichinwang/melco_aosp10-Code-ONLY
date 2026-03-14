package com.mitsubishielectric.ahu.efw.cms.mocks;

import com.mitsubishielectric.ahu.efw.cms.FirewallWrapper;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;

import static org.mockito.Mockito.mock;

import android.support.annotation.NonNull;

public class MockFirewallWrapper extends FirewallWrapper {

    FirewallServiceManager mFirewallServiceManagerMock;

    public MockFirewallWrapper(ICmsContext context) {
        super(context);
    }

    public FirewallServiceManager getFirewallServiceManagerMock() {
        return mFirewallServiceManagerMock;
    }

    @NonNull
    @Override
    protected FirewallServiceManager createFirewallServiceManager() {
        mFirewallServiceManagerMock = mock(FirewallServiceManager.class);

        return mFirewallServiceManagerMock;
    }
}