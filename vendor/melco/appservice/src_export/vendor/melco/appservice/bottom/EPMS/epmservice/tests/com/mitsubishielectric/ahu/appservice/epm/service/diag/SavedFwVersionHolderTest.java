/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.diag;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SavedFwVersionHolderTest {
    private SavedFwVersionHolder mSavedFwVersionHolder;
    private FwVersion mFwVersion;

    @Before
    public void setUp() {
        mSavedFwVersionHolder = new SavedFwVersionHolder();
        mFwVersion = new FwVersion();
        mFwVersion.main = "main";
    }

    @Test
    public void getFwVersion() {
        mSavedFwVersionHolder.setFwVersion(mFwVersion);
        assertEquals(mFwVersion, mSavedFwVersionHolder.getFwVersion());
    }
}
