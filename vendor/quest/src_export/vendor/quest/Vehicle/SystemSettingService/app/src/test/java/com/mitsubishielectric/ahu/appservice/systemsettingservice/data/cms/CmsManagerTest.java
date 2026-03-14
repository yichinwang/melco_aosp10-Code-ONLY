/**
 * @file       CmsManagerTest.java
 * @brief      This file contains the Junit test cases for CmsManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cms;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Class contains the JUnit test cases for CmsManager class.
 *        All the test cases for methods in the CmsManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CmsManager.class , ConnectionManagementServiceManager.class ,LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
@PowerMockIgnore("org.mockito.*")
public class CmsManagerTest {

    /**
     * Variable to store mocked object of CmsManager.
     */
    @Mock
    CmsManager cmsManager;

    /**
     * Member variable to hold mocked object of Context.
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    private IBinder binder;

    /**
     * Variable to store mocked object of ConnectionManagementServiceManager.
     */
    @Mock
    ConnectionManagementServiceManager mConnectionManagementServiceManager;

    /**
     * Variable to store mocked object of IConnectionManagementServiceCallback.
     */
    @Mock
    IConnectionManagementServiceCallback mIConnectionManagementServiceCallback;


    @Mock
    LogUtility mLogUtility;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mockStatic(LogUtility.class);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        cmsManager = CmsManager.getInstance();
    }

    /**
     * Method to test the resetWifiPasswordForProjection when ConnectionManagementServiceManager is not null
     */
    @Test
    public void testResetWifiPasswordForProjection()  {
        mockStatic(ConnectionManagementServiceManager.class);
        cmsManager.resetWifiPasswordForProjection(mIConnectionManagementServiceCallback);
    }

    /**
     * Method to test the resetWifiPasswordForProjection when ConnectionManagementServiceManager is null
     */
    @Test
    public void testResetWifiPasswordForProjectionNullCheck()  {
        mockStatic(ConnectionManagementServiceManager.class);
        mConnectionManagementServiceManager = null;
        cmsManager.resetWifiPasswordForProjection(mIConnectionManagementServiceCallback);
    }

    /**
     * Method to test the SetCmsBinder
     */
    @Test
    public void testSetCmsBinder()  {
        mockStatic(ConnectionManagementServiceManager.class);
        cmsManager.setCmsBinder(binder);
    }

    /**
     * Method to test the SetCmsBinder with null data.
     */
    @Test
    public void testSetCmsBinderNull()  {
        mockStatic(ConnectionManagementServiceManager.class);
        cmsManager.setCmsBinder(null);
    }

    /**
     * Method to test the setContext.
     */
    @Test
    public void testSetContext()  {
        cmsManager.setContext(mContext);
    }

    /**
     * Method to test the resetWifiPasswordForProjection with null data.
     */
    @Test
    public void testResetWifiPasswordForProjectionNull()  {
        mockStatic(ConnectionManagementServiceManager.class);
        cmsManager.resetWifiPasswordForProjection(null);
    }
}
