/**
 * @file DriverDistractionManagerTest.java
 * @brief Test class for DriverDistractionManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols;


import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountVehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.COUNTRY_CODE_HONG_KONG;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief class for testing Driver Distraction related functionality
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DriverDistractionManager.class, EJudgmentType.class, ERestrictionState.class, IJudgmentListener.class, DdControlServiceManager.class, ExtSrvManager.class, VCByte.class, PersonalAccountManager.class, PersonalAccountVehicleConfigManager.class})
public class DriverDistractionManagerTest {

    /**
     * Instance of DriverDistractionManager
     */
    @Mock
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of IDdListener
     */
    @Mock
    private DriverDistractionManager.IDriverDistractionListener mIDdListener;

    /**
     * Instance of IJudgmentListener
     */
    @Mock
    private IJudgmentListener mDdListener;

    /**
     * Instance of DdControlServiceManager
     */
    @Mock
    DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of ExtSrvManager
     */
    ExtSrvManager mExtSrvManager;

    /**
     * Instance of EJudgmentType
     */
    EJudgmentType eJudgmentType;

    /**
     * Instance of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DdJudgmentListener
     */
    DdJudgmentListener ddJudgmentListener;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager$DdJudgmentListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);

        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        suppress(constructor(IJudgmentListener.Stub.class));
        mDriverDistractionManager = DriverDistractionManager.getInstance();
        mIDdListener = mock(DriverDistractionManager.IDriverDistractionListener.class);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(IJudgmentListener.class);
        PowerMockito.mockStatic(ERestrictionState.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManager);
        PowerMockito.mockStatic(PersonalAccountVehicleConfigManager.class);
        mDdControlServiceManager = PowerMockito.mock(DdControlServiceManager.class);
//        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        VCByte vcByte = mock(VCByte.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
        mExtSrvManager = mock(ExtSrvManager.class);
        eJudgmentType = mock(EJudgmentType.class);
        PowerMockito.mockStatic(EJudgmentType.class);
        /*PowerMockito.when(EJudgmentType.values()).thenReturn(new EJudgmentType[]{EJudgmentType.Type1,EJudgmentType.Type2,
                EJudgmentType.Type3,EJudgmentType.Type4,EJudgmentType.Type5,EJudgmentType.Type6, eJudgmentType});*/
        PowerMockito.mockStatic(ExtSrvManager.class);
        Mockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
    }


    /**
     * @throws RemoteException      : remote exception
     * @throws NoSuchFieldException : private field exception
     * @brief Method to test registerDdListener()
     */
    @Test
    public void test_Init() {
        DriverDistractionManager driverDistractionManager = DriverDistractionManager.getInstance();
        Assert.assertNotNull(driverDistractionManager);

    }

    /**
     * @throws RemoteException      : remote exception
     * @throws NoSuchFieldException : private field exception
     * @brief Method to test registerDdListener()
     */
    @Test
    public void test_subscribe() throws Exception {
        doThrow(RemoteException.class).when(mDdControlServiceManager).subscribe(EJudgmentType.Type4, ddJudgmentListener);

        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        mDriverDistractionManager.subscribe();

    }

    /**
     * @throws Exception : private field exception
     * @brief Method to test subscribe() - null case
     */
    @Test
    public void test_subscribe_null() throws Exception {

        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(null);
        mDriverDistractionManager.subscribe();
    }

    /**
     * @throws Exception : private field exception
     * @brief Method to test subscribe() - Country code case
     */
    @Test
    public void test_subscribe_CountryCode() throws Exception {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance().getCountryCode()).thenReturn(91);
        mDriverDistractionManager.subscribe();
    }

    /**
     * @brief Method to test getJudgementState()
     */
    @Test
    public void test_getJudgementState() throws Exception {
        doThrow(RemoteException.class).when(mDdControlServiceManager).getJudgmentState(EJudgmentType.Type4);

        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        //Mockito.when(mDriverDistractionManager.getJudgementState(eJudgmentType)).thenReturn(ERestrictionState.NOT_RESTRICTED);
        mDriverDistractionManager.getJudgementState(eJudgmentType);
        assertEquals(null, mDriverDistractionManager.getJudgementState(EJudgmentType.Type4));
        verify(mDdControlServiceManager, atLeast(1)).getJudgmentState(EJudgmentType.Type4);
    }

    /**
     * @brief Method to test getJudgementState() - null case
     */
    @Test
    public void test_getJudgementState_null() throws Exception {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(null);
        mDriverDistractionManager.getJudgementState(eJudgmentType);
        assertEquals(null, mDriverDistractionManager.getJudgementState(EJudgmentType.Type4));
    }

    /**
     * @brief Method to test setDriverDistractionListener success
     */
    @Test
    public void test_setDriverDistractionListener() throws NoSuchFieldException {
        mDriverDistractionManager.setDriverDistractionListener(mIDdListener);
//        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mDriverDistractionListener");
//        //FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, mExtKeyManager);
//        Assert.assertNotNull(fieldContext);
    }

    /**
     * @brief Method to test setDriverDistractionListener fail
     */
    @Test
    public void test_setDriverDistractionListener_Fail() throws NoSuchFieldException, IllegalAccessException {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        mDriverDistractionManager.setDriverDistractionListener(null);
    }

    /**
     * @brief Method to test init()
     */
    @Test
    public void test_stop() throws Exception {
        doThrow(RemoteException.class).when(mDdControlServiceManager).unsubscribe(EJudgmentType.Type4, ddJudgmentListener);

        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        mDriverDistractionManager.unsubscribe();
    }

    /**
     * @throws Exception : private field exception
     * @brief Method to test unsubscribe() - null case
     */
    @Test
    public void test_unsubscribe_null() throws Exception {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(null);
        mDriverDistractionManager.unsubscribe();
    }

    /**
     * @throws Exception : private field exception
     * @brief Method to test unsubscribe() - country code
     */
    @Test
    public void test_unsubscribe_CountryCode() throws Exception {
        doThrow(IllegalStateException.class).when(mDdControlServiceManager).unsubscribe(EJudgmentType.Type1, ddJudgmentListener);

        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mLogUtility);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance().getCountryCode()).thenReturn(91);
        mDriverDistractionManager.unsubscribe();
    }

    /**
     * @brief Test case for OnStateChanged
     */
    @Test
    public void test_onStateChanged_code() throws Exception {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mDriverDistractionListener");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mIDdListener);

        Field fieldContexta = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContexta.setAccessible(true);
        fieldContexta.set(mDriverDistractionManager, mLogUtility);

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager$DdJudgmentListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);
        Object object = constructor.newInstance(mDriverDistractionManager);

        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance().getCountryCode()).thenReturn(COUNTRY_CODE_HONG_KONG);

        Method method = innerClass.getDeclaredMethod("onStateChanged", EJudgmentType.class, ERestrictionState.class);
        method.setAccessible(true);
        method.invoke(object, eJudgmentType, ERestrictionState.RESTRICTED);

    }

    /**
     * @brief Test case for OnStateChanged
     */
    @Test
    public void test_onStateChanged() throws Exception {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mDriverDistractionListener");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, mIDdListener);

        Field fieldContexta = mDriverDistractionManager.getClass().getDeclaredField("mLogUtility");
        fieldContexta.setAccessible(true);
        fieldContexta.set(mDriverDistractionManager, mLogUtility);

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager$DdJudgmentListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);
        Object object = constructor.newInstance(mDriverDistractionManager);

        Method method = innerClass.getDeclaredMethod("onStateChanged", EJudgmentType.class, ERestrictionState.class);
        method.setAccessible(true);
        method.invoke(object, eJudgmentType, ERestrictionState.RESTRICTED);

    }

    /**
     * @brief Test case for OnStateChanged null
     */
    @Test
    public void test_onStateChanged_null() throws Exception {
        Field fieldContext = mDriverDistractionManager.getClass().getDeclaredField("mDriverDistractionListener");
        fieldContext.setAccessible(true);
        fieldContext.set(mDriverDistractionManager, null);


        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager$DdJudgmentListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DriverDistractionManager.class);
        constructor.setAccessible(true);
        Object object = constructor.newInstance(mDriverDistractionManager);

        Method method = innerClass.getDeclaredMethod("onStateChanged", EJudgmentType.class, ERestrictionState.class);
        method.setAccessible(true);
        method.invoke(object, eJudgmentType, ERestrictionState.RESTRICTED);

    }

    /**
     * @brief This listener class is used to listen driver distraction state change.
     */
    private class DdJudgmentListener extends IJudgmentListener.Stub {

        /**
         * @brief This method will called when driver distraction state change occurs.
         * @param eJudgmentType : type of vehicle status judgment.
         * @param eRestrictionState : state of restricted or non restricted.
         */
        @Override
        public void onStateChanged(EJudgmentType eJudgmentType,
                                   ERestrictionState eRestrictionState) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_ENTRY);
            if (mIDdListener != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_TYPE, eJudgmentType.toString());
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_STATE, eRestrictionState.toString());
                int restrictionState = (eRestrictionState.equals(ERestrictionState.RESTRICTED))
                        ? PersonalAccountConstants.JudgmentState.RESTRICTED :
                        PersonalAccountConstants.JudgmentState.NOT_RESTRICTED;
                int countryCode = PersonalAccountManager.getAccountManagerInstance().getCountryCode();
                if (countryCode == COUNTRY_CODE_HONG_KONG) {
                    mIDdListener
                            .notifyRestrictionStateChanged(PersonalAccountConstants.JudgmentType.TYPE_1,
                                    restrictionState);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_JUDGMENT_TYPE,
                            PersonalAccountConstants.JudgmentType.TYPE_1);
                } else {
                    mIDdListener
                            .notifyRestrictionStateChanged(PersonalAccountConstants.JudgmentType.TYPE_4,
                                    restrictionState);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_JUDGMENT_TYPE,
                            PersonalAccountConstants.JudgmentType.TYPE_4);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_ONSTATE_CHNGD_LISTNER_NULL);
            }
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_EXIT);
        }
    }

}
