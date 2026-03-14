/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static org.junit.Assert.assertSame;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IFsmContext;

import org.junit.Test;
import org.mockito.Mockito;

public class FsSmContextTest {

    private SharedPreferences mPreferences;
    private CmsUEventObserver mObserver;
    private FilesystemObserver mFsObserver;

    @Test
    public void testGetResource() {
        IFsmContext context = getContext();

        SharedPreferences collectedPreferences = context.getResource(SharedPreferences.class);
        CmsUEventObserver collectedObserver = context.getResource(CmsUEventObserver.class);
        FilesystemObserver collectedFsObserver = context.getResource(FilesystemObserver.class);

        checkThatObjectsAreTheSame(collectedPreferences, collectedObserver, collectedFsObserver);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetResourceException() {
        final class TestClass {
        }
        getContext().getResource(TestClass.class);
    }

    private FsFsmContext getContext() {
        mPreferences = Mockito.mock(SharedPreferences.class);
        mObserver = Mockito.mock(CmsUEventObserver.class);
        mFsObserver = Mockito.mock(FilesystemObserver.class);
        return new FsFsmContext(mPreferences, mObserver, mFsObserver);
    }

    private void checkThatObjectsAreTheSame(SharedPreferences collectedPreferences,
            CmsUEventObserver collectedObserver,
            FilesystemObserver collectedFsObserver) {
        assertSame(mPreferences, collectedPreferences);
        assertSame(mObserver, collectedObserver);
        assertSame(mFsObserver, collectedFsObserver);
    }

}