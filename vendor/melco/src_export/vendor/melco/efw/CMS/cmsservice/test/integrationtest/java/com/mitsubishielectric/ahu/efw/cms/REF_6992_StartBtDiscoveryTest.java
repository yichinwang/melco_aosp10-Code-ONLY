/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.representation.android.BluetoothAdapterRepr;

public class REF_6992_StartBtDiscoveryTest extends BaseOnAppStartIntegrationTest {
    private CmsContextIntegration mCmsContext;
    private BluetoothAdapterRepr mBtAdapter;

    protected void setUp() {
        super.setUp();

        mCmsContext = getCmsContext();
        mBtAdapter = getBluetoothAdapterRepr();
        mCmsContext.setSystemProperty("persist.vendor.bt_allowed", "true");
    }

    public void testEnableBtAdapter() {
        assertFalse(mCmsContext.getBtAdapter().isEnabled());
        mBtAdapter.enable();
        assertTrue(mCmsContext.getBtAdapter().isEnabled());
        assertTrue(mCmsContext.getBtAdapter().isDiscovering());
    }

    public void testDisableDisabledBtAdapter() {
        assertFalse(mCmsContext.getBtAdapter().isEnabled());
        mBtAdapter.disable();
        assertFalse(mCmsContext.getBtAdapter().isEnabled());
        assertFalse(mCmsContext.getBtAdapter().isDiscovering());
    }

    public void testBtAdapterIsNotEnabled() {
        assertFalse(mCmsContext.getBtAdapter().isEnabled());
        assertFalse(mCmsContext.getBtAdapter().isDiscovering());
    }

    public void testBtAdapterEnableAndDisable(){
        mBtAdapter.enable();
        assertTrue(mCmsContext.getBtAdapter().isEnabled());
        assertTrue(mCmsContext.getBtAdapter().isDiscovering());

        mBtAdapter.disable();
        assertFalse(mCmsContext.getBtAdapter().isEnabled());
        assertFalse(mCmsContext.getBtAdapter().isDiscovering());
    }
}
