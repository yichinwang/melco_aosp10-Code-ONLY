/*
 * @file      SmcuListenerTest.java
 * @brief     SiriusXM testing class file for SmcuListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.siriusxm.emma.generated.FirmwareUpdateProgressEvent;
import com.siriusxm.emma.generated.FirmwareUpdateProgressServiceEvent;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        AudioPlayerServiceListener.class})
@PowerMockListener({AnnotationEnabler.class})
public class SmcuListenerTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Member variable for keeping the IServiceListenerWeakPtr instance
     */
    @Mock
    IServiceListenerWeakPtr mWeakPtr;

    FirmwareUpdateProgressServiceEvent firmwareUpdateProgressServiceEvent;

    /**
     * Member variable for keeping the SmcuListener instance
     */

    SmcuListener mSmcuListener;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        mSmcuListener = new SmcuListener(mServiceManager);
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate() throws Exception {
        mSmcuListener.onServiceStateUpdate(ServiceState.READY);
    }

    /**
     * @brief Method to test onServiceConfigurationChange.
     */
    @Test
    public void testOnServiceConfigurationChange() throws Exception {
        IServiceConfiguration serviceConfiguration = mock(IServiceConfiguration.class);
        mSmcuListener.onServiceConfigurationChange(serviceConfiguration);
    }

    /**
     * @brief Method to test onUpdate.
     */
    @Test
    public void testOnUpdate() throws Exception {
        ServiceEvent serviceEvent = mock(ServiceEvent.class);
        mSmcuListener.onUpdate(serviceEvent);
    }

    /**
     * @brief Method to test registerListener.
     */
    @Test
    public void testRegisterListener() throws Exception {
        TestUtils.setFieldValue("mSmcuListener", mSmcuListener, mServiceManager);
        TestUtils.setFieldValue("mWeakPtr", mSmcuListener, mWeakPtr);
        mSmcuListener.registerListener();
    }

    /**
     * @brief Method to test removeListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        TestUtils.setFieldValue("mSmcuListener", mSmcuListener, mServiceManager);
        TestUtils.setFieldValue("mWeakPtr", mSmcuListener, mWeakPtr);
        mSmcuListener.removeListener();
    }
}
