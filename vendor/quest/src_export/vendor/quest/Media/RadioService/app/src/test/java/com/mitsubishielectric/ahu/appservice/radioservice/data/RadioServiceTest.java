/**
 * @file      RadioServiceTest.java
 * @brief     This class contains the Junit test case for RadioService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.content.Context;
import android.content.Intent;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.radioservice.RadioService;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyEventListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceHandler;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.receiver.FwRebootBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioInfotainmentStateManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Junit Test class for RadioService
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioExtendedServiceManager.class,LogUtility.class,
        ExternalInputKeyServiceManager.class,RadioCommonInfo.class,RadioFrameworkDiagEngListener.class,RadioService.class,ServiceLog.class, RadioFrameworkListener.class,IAvailabilityChangeListener.class,FwRebootBroadcastReceiver.class,
        IpcRadioServiceManager.class,ExternalInputKeyServiceManager.class,
        RadioCommonInfo.class,
        ExtSrvManager.class,
        ExternalInputKeyManager.class,
        RadioInfotainmentStateManager.class,
        KeyPriorityPair.class,RadioMetadata.class,
        RadioTuner.Callback.class,
        RadioAudioManager.class,
        RadioFrameworkListener.class,
        RadioFrameworkDiagEngListener.class,
        RadioServiceManager.class,
        RadioFrameworkInterface.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioServiceTest {

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;
    /**
     * Member variable for keeping the RadioService instance
     */
    private RadioService mRadioService;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the Intent instance
     */
    @Mock
    private Intent mIntent;

    /**
     * Member variable for keeping the LogUtility instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of IAvailabilityChangeListener.
     */
    @Mock
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Member variable for keeping the instance of RadioBandManager.
     */
    @Mock
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of ExternalInputKeyEventListener.
     */
    @Mock
    private ExternalInputKeyEventListener mExternalInputKeyEventListener;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IExternalInputKeyCallback> mCallbackList;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    @Mock
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    @Mock
    private IExternalInputKeyServiceListener mExtRadioInputKeyServiceListener;

    /**
     * Member variable for keeping the instance of RadioAudioManager.
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    private StationInfo mCurrentStationInfo;

    /**
     * Member variable for keeping the instance of RadioTuner.
     */
    @Mock
    private RadioTuner mRadioTuner;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of ProgramInfo.
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of ServiceLog.
     */
    private  ServiceLog mServiceLog;
    /**
     * Member variable for keeping the instance of RadioFrameworkListener.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener.
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;
    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceLog.class);
        mServiceLog=mock(ServiceLog.class);
        mLogUtility=mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        whenNew(ServiceLog.class).withArguments(LogUtility.RADIO_SRV_FUNCTION_ID,"RadioService").thenReturn(mServiceLog);
        MockitoAnnotations.initMocks(this);
        mRadioService = new RadioService();
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        Mockito.when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        Mockito.when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));


        PowerMockito.whenNew(ExternalInputKeyEventListener.class)
                .withArguments(any(ExternalInputKeyServiceHandler.class), any(ExternalInputKeyServiceManager.class))
                .thenReturn(mExternalInputKeyEventListener);
        Mockito.when(mExternalInputKeyEventListener.getExtInputKeyServiceListener()).thenReturn(mExtRadioInputKeyServiceListener);
        Mockito.when(mExternalInputKeyEventListener.getInfotainmentServiceListener()).thenReturn(mAvailabilityChangeListener);

        PowerMockito.mockStatic(RadioCommonInfo.class);
        Mockito.when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        mExternalInputKeyServiceManager= ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, mExtKeyManager);
        Field fieldContext2 = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExternalInputKeyCallbackList");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext2, mCallbackList);
        Field fieldContext3 = mExternalInputKeyServiceManager.getClass().getDeclaredField("mRadioBandManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext3, mRadioBandManager);

        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(KeyPriorityPair.class);
        PowerMockito.mockStatic(RadioTuner.Callback.class);
        suppress(MemberMatcher.constructor(RadioTuner.Callback.class));
        PowerMockito.mockStatic(RadioInfotainmentStateManager.class);
        RadioInfotainmentStateManager stateManager = Mockito.mock(RadioInfotainmentStateManager.class);
        PowerMockito.whenNew(RadioInfotainmentStateManager.class).withNoArguments()
                .thenReturn(stateManager);
        PowerMockito.when(RadioInfotainmentStateManager.getInstance())
                .thenReturn(stateManager);
        PowerMockito.whenNew(KeyPriorityPair.class)
                .withNoArguments().thenReturn(Mockito.mock(KeyPriorityPair.class));
        mCurrentStationInfo = Mockito.mock(StationInfo.class);
        Mockito.when(mRadioBandManager.getCurrentStationInfo()).thenReturn(mCurrentStationInfo);

        PowerMockito.mockStatic(RadioAudioManager.class);
        Mockito.when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        Mockito.when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameworkInterface);

        Mockito.when(mRadioTuner.getLinkProgramInformation()).thenReturn(mProgramInfo);
        Mockito.when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(mCurrentStationInfo);
        Mockito.when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);

    }

    /**
     * @brief Method to test onCreate.
     */
    @Test
    public void test_onCreate() throws Exception {

        try {
            ExternalInputKeyServiceManager.getInstance().setContext(mContext);
            IpcRadioServiceManager.getInstance().registerIpcService(mContext);

        } catch (Exception e) {
            e.printStackTrace();
        }
        PowerMockito.mockStatic(IAvailabilityChangeListener.Stub.class);
        PowerMockito.mockStatic(IpcRadioServiceManager.class);
        PowerMockito.mockStatic(RadioExtendedServiceManager.class);
        IpcRadioServiceManager ipcRadioServiceManager = mock(IpcRadioServiceManager.class);
        RadioExtendedServiceManager radioExtendedServiceManager = mock(RadioExtendedServiceManager.class);
        PowerMockito.mockStatic(RadioMetadata.class);
        when(IpcRadioServiceManager.getInstance()).thenReturn(ipcRadioServiceManager);
        when(RadioExtendedServiceManager.getInstance()).thenReturn(radioExtendedServiceManager);
        mRadioService.onCreate();
    }

    /**
     * @brief Method to test onStartCommand.
     */
    @Test
    public void test_onStartCommand() throws Exception {
        //Field stepExprField = mRadioService.getClass().getDeclaredField("mServiceLog");
        //FieldSetter.setField(mRadioService, stepExprField, mServiceLog);
        PowerMockito.mockStatic(IAvailabilityChangeListener.Stub.class);
        PowerMockito.mockStatic(IpcRadioServiceManager.class);
        PowerMockito.mockStatic(RadioExtendedServiceManager.class);
        IpcRadioServiceManager ipcRadioServiceManager = mock(IpcRadioServiceManager.class);
        RadioExtendedServiceManager radioExtendedServiceManager = mock(RadioExtendedServiceManager.class);
        PowerMockito.mockStatic(RadioMetadata.class);
        when(IpcRadioServiceManager.getInstance()).thenReturn(ipcRadioServiceManager);
        when(RadioExtendedServiceManager.getInstance()).thenReturn(radioExtendedServiceManager);
        mRadioService.onStartCommand(mIntent, 5, 6);
    }

    /**
     * @brief Method to test onBind.
     */
    @Test
    public void test_onBind() throws Exception {

        PowerMockito.mockStatic(IAvailabilityChangeListener.Stub.class);
        PowerMockito.mockStatic(IpcRadioServiceManager.class);
        PowerMockito.mockStatic(RadioExtendedServiceManager.class);
        IpcRadioServiceManager ipcRadioServiceManager = mock(IpcRadioServiceManager.class);
        RadioExtendedServiceManager radioExtendedServiceManager = mock(RadioExtendedServiceManager.class);
        PowerMockito.mockStatic(RadioMetadata.class);
        when(IpcRadioServiceManager.getInstance()).thenReturn(ipcRadioServiceManager);
        when(RadioExtendedServiceManager.getInstance()).thenReturn(radioExtendedServiceManager);
        assertNotNull(mRadioService.onBind(mIntent));
    }

    /**
     * @brief Method to test OnDestroy.
     */
    @Test
    public void test_onDestroy() {
        mRadioService.onDestroy();
    }

    /**
     * @brief Method to test OnDestroy.
     */
    @Test
    public void test_onCreate1() {
        mRadioService.onCreate();
    }

    /**
     * @brief Method to test initRadioStartupSeq
     */
    @Test (expected = NullPointerException.class)
    public void test_initRadioStartupSeq() throws Exception {
        Whitebox.invokeMethod(mRadioService, "initRadioStartupSeq", mIntent );
    }


    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mRadioService = null;
    }
}
