/**
 * @file        PermissionManagerTest.java
 * Class used to handle permission manager tests.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Class used to handle permission manager tests.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaSamManager.class})
public class PermissionManagerTest {

    /**
     * Variable to store the object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of AlexaSamManager.
     */
    @Mock
    private AlexaSamManager mSamManager;

    /**
     * Variable to store the object of PermissionManager.
     */
    private PermissionManager mPermissionManager;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AlexaSamManager.class);
        PowerMockito.suppress(MemberMatcher.constructor(AlexaSamManager.class));
        mPermissionManager = PermissionManager.getInstance();
        Whitebox.setInternalState(mPermissionManager, "mSamManager", mSamManager);
        Whitebox.setInternalState(mPermissionManager, "mContext", mContext);
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        assertEquals(mPermissionManager, PermissionManager.getInstance());
    }

    /**
     * Method to test checkForMelcoPermission_samStateFalse.
     */
    @Test
    public void test_checkForMelcoPermission_samStateFalse() {
        when(mSamManager.getSamState()).thenReturn(false);
        mPermissionManager.checkForMelcoPermission();
        verify(mContext).enforceCallingPermission(Constants.PERMISSION_ACCESS_MELCO_APPS,
                Constants.PERMISSION_MESSAGE);
    }

    /**
     * Method to test checkForMelcoPermission_samStateTrue.
     */
    @Test
    public void test_checkForMelcoPermission_samStateTrue() {
        when(mSamManager.getSamState()).thenReturn(true);
        mPermissionManager.checkForMelcoPermission();
        verify(mContext, never()).enforceCallingPermission(Constants.PERMISSION_ACCESS_MELCO_APPS,
                Constants.PERMISSION_MESSAGE);
    }

    /**
     * Method to test checkForAlexaAppPermission_samStateFalse.
     */
    @Test
    public void test_checkForAlexaAppPermission_samStateFalse() {
        when(mSamManager.getSamState()).thenReturn(false);
        mPermissionManager.checkForAlexaAppPermission();
        verify(mContext).enforceCallingPermission(Constants.PERMISSION_FCA_PERMISSION_ALEXA_APPS,
                Constants.PERMISSION_MESSAGE);
    }

    /**
     * Method to test checkForAlexaAppPermission_samStateTrue.
     */
    @Test
    public void test_checkForAlexaAppPermission_samStateTrue() {
        when(mSamManager.getSamState()).thenReturn(true);
        mPermissionManager.checkForAlexaAppPermission();
        verify(mContext, never()).enforceCallingPermission(Constants.PERMISSION_FCA_PERMISSION_ALEXA_APPS,
                Constants.PERMISSION_MESSAGE);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        mPermissionManager.init(mContext);
        assertEquals(mContext, Whitebox.getInternalState(mPermissionManager, "mContext"));
    }

    @After
    public void after() {
        mPermissionManager = null;
        mContext = null;
        mSamManager = null;
    }
}