package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.AudioHapStatus;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IServiceManagerListener;
import com.siriusxm.emma.generated.IvsmAudioPlayStatusEvent;
import com.siriusxm.emma.generated.IvsmAudioPlayStatusServiceEvent;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.ServiceStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief SiriusXM testing class file for AudioPlayerServiceListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioHapStatus.class, ServiceState.class,
        ServiceUtil.class, ISatSystemService.class, ServiceStatus.class, IServiceManagerListener.class,
        IvsmAudioPlayStatusEvent.class,
        SatSystemServiceListener.class, LogUtility.class, LogdogCyclic.class})
@PowerMockListener({AnnotationEnabler.class})
public class SatSystemServiceListenerTest {

    /**
     * Member variable for keeping the instance of SatSystemServiceListener.
     */

    SatSystemServiceListener mSatSystemServiceListener;

    @Mock
    ServiceManager mServiceManager;

    @Mock
    ISatSystemService mSatSystemService;

    @Mock
    IServiceListenerWeakPtr mWeakPtr;

    @Mock
    ServiceStatus mServiceStatus;

    @Mock
    IvsmAudioPlayStatusEvent event;

    /**
     * LogUtility Instance
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    AudioHapStatus mAudioStatus;

    @Mock
    IvsmAudioPlayStatusServiceEvent mIvsmAudioPlayStatusServiceEvent;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(AudioHapStatus.class);
        mSatSystemServiceListener = new SatSystemServiceListener(mServiceManager);
        Whitebox.setInternalState(mSatSystemServiceListener, "mLogUtility", mLogUtility);
        MockitoAnnotations.initMocks(this);
        mServiceStatus = mock(ServiceStatus.class);
        Whitebox.invokeMethod(mSatSystemServiceListener,"handleIvsmAudioPlayCompleteEvent",event);
        mIvsmAudioPlayStatusServiceEvent = mock(IvsmAudioPlayStatusServiceEvent.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate() {
        PowerMockito.mockStatic(ServiceState.class);
        ServiceState serviceState = mock(ServiceState.class);
        mSatSystemServiceListener.onServiceStateUpdate(serviceState);
    }

    /**
     * @brief Method to test RegisterListener.
     */
    @Test
    public void testOnUpdate() throws Exception {
        PowerMockito.mockStatic(IvsmAudioPlayStatusEvent.class);
        event = mock(IvsmAudioPlayStatusEvent.class);
        ServiceEvent serviceEvent = mock(ServiceEvent.class);
        when(event.getData()).thenReturn(mAudioStatus);
        mSatSystemServiceListener.onUpdate(serviceEvent);
    }

    /**
     * @brief Method to test RegisterListener.
     */
    @Test
    public void testRegisterListener() {
        ISatSystemService satSystemService = mock(ISatSystemService.class);
        when(mServiceManager.getSatSystemService(any())).thenReturn(mServiceStatus);
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getSatSystemService(any())).thenReturn(satSystemService);
        when(satSystemService.addServiceListener(any())).thenReturn(mServiceStatus);
        when(satSystemService.addServiceListener(any()).isSuccessful()).thenReturn(false);
        mSatSystemServiceListener.registerListener();
        when(satSystemService.addServiceListener(any()).isSuccessful()).thenReturn(true);
        mSatSystemServiceListener.registerListener();
    }

    /**
     * @brief Method to test RemoveListener.
     */
    @Test
    public void testRemoveListener() {
        ISatSystemService satSystemService = mock(ISatSystemService.class);
        when(mServiceManager.getSatSystemService(any())).thenReturn(mServiceStatus);
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getSatSystemService(any())).thenReturn(satSystemService);
        when(satSystemService.removeServiceListener(any())).thenReturn(mServiceStatus);
        when(satSystemService.removeServiceListener(any()).isSuccessful()).thenReturn(false);
        mSatSystemServiceListener.removeListener();
        when(satSystemService.removeServiceListener(any()).isSuccessful()).thenReturn(true);
        mSatSystemServiceListener.removeListener();
    }

}
