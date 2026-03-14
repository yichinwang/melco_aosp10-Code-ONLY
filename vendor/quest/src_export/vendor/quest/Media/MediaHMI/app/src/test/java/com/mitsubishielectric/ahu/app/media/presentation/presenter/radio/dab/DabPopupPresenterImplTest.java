/**
 * @file        DabPopupPresenterImplTest.java
 * @brief       This file contains the test implementation
 *              of the DabPopupPresenterImpl class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabPopupModelImpl;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;


/**
 * @brief Implementation for DabPopupPresenterImplTest class.
 *        It contains the test implementation of the DabPopupPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
//@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PrepareForTest({LogUtility.class,
        DabPopupPresenterImpl.class,
        DabPopupModelImpl.class
})
//@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*", "com.sun.org.*",
//        "com.mitsubishielectric.ahu.*","org.powermock.*","androidx.*"})

//@PowerMockListener(AnnotationEnabler.class)
public class DabPopupPresenterImplTest {

    PowerMockRule mockRule = new PowerMockRule();

    /**
     * Variable to Store the DabPopupPresenterImpl object
     */
    @Mock
    DabPopupPresenterImpl sInstance;

    /**
     * Variable to Store the DabPopupModelImpl object
     */
    @Mock
    DabPopupModelImpl mDabPopupModelImpl;

    @Mock
    ServiceConnectionLog mRadioServiceConnectionLog;

    /**
     * Variable to Store the DabPopupPresenterImpl object
     */
    DabPopupPresenterImpl dabPopupPresenterImpl;

    /**
     * Variable to Store the Context object
     */
    @Mock
    Context mContext;

    /**
     * Variable to Store the ServiceInterfaceManager object
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * @brief Method to invoke constructor of DabBrowseGenreListPresenterImp
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        //ServiceInterfaceManager serviceInterfaceManager = ServiceInterfaceManager.getInstance();
        /*try {
            ServiceConnectionLog spy = PowerMockito.spy(new ServiceConnectionLog(1,"Test"));
            //PowerMockito.whenNew(ServiceConnectionLog.class).withAnyArguments().thenReturn(mRadioServiceConnectionLog);
        } catch (Exception e) {
            e.printStackTrace();
        }*/
        //PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        PowerMockito.mockStatic(DabPopupModelImpl.class);
        when(DabPopupModelImpl.getInstance(mContext)).thenReturn(mDabPopupModelImpl);
        dabPopupPresenterImpl= new DabPopupPresenterImpl(mContext);
    }

    /**
     * @brief Method to check getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        DabPopupPresenterImpl result = DabPopupPresenterImpl.getInstance(mContext);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check showPopup()
     */
    @Test
    public void testShowPopup() throws Exception {
        when(mDabPopupModelImpl.showPopup(anyInt(), any(), any())).thenReturn(0);

        int result = dabPopupPresenterImpl.showPopup(0, null, null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check dismissPopup
     */
    @Test
    public void testDismissPopup() throws Exception {
        try {
            setReflectPrivateField("mDabPopupModelImpl").set(dabPopupPresenterImpl,mDabPopupModelImpl);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        boolean result = dabPopupPresenterImpl.dismissPopup(0);
        verify(mDabPopupModelImpl,times(1)).dismissPopup(0);
        Mockito.verifyNoMoreInteractions(mDabPopupModelImpl);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check dismissAllPopup()
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        dabPopupPresenterImpl.dismissAllPopup();
    }

    /**
     * @brief Method to check registerIntent()
     */
    @Test
    public void testRegisterIntent() throws Exception {
        try {
            setReflectPrivateField("mDabPopupModelImpl").set(dabPopupPresenterImpl,mDabPopupModelImpl);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        List<Intent> intents = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Intent intent = new Intent();
            intents.add(intent);
        }
        Mockito.doNothing().when(mDabPopupModelImpl).registerIntent(intents,0);
        dabPopupPresenterImpl.registerIntent(intents, 0);
        verify(mDabPopupModelImpl,times(1)).registerIntent(intents, 0);
        Mockito.verifyNoMoreInteractions(mDabPopupModelImpl);

    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = dabPopupPresenterImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}
