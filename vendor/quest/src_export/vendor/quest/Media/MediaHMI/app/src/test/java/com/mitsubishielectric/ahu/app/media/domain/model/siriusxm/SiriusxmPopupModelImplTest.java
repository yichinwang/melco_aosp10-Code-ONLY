/**
 * @file SiriusxmPopupModelImplTest.java
 * @brief Implementation of SiriusxmPopupModelImplTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.BuildConfig;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPopupPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * @brief Interface denoting for SiriusxmPopupModelImplTest.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmPopupModelImpl.class, ServiceInterfaceManager.class,
        SiriusxmHmiServiceInterface.class, MediaHmiServiceInterface.class,
        PopupManager.class, LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmPopupModelImplTest {

    /**
     * Variable to store the mock object of Context.
     */
    @Mock
    private Context context;

    /**
     * Variable to store the mock object of intentList.
     */
    @Mock
    private List<Intent> intentList;

    /**
     * Variable to store the mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store the mock object of PopupManager.
     */
    @Mock
    private PopupManager mPopupManager;

    /**
     * Variable to store the mock object of PopupManager.
     */
    @Mock
    private MediaHmiData mMediaHmiData;

    /**
     * Variable to store the mock object of ISiriusxmPopupPresenter.
     */
    @Mock
    private ISiriusxmPopupPresenter siriusxmPopupPresenter;

    /**
     * Variable to store Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo extPopupReqInfo;

    /**
     * Variable to store Instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener extPopupNotificationListener;

    /**
     * Variable to store Instance of SiriusxmPopupModelImpl.
     */
    @InjectMocks
    private SiriusxmPopupModelImpl mSpyModel;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    private ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store the mock object of Context.
     */
    @Mock
    private ExtPopupUpdateInfo updateInfo;

    /**
     * Variable to store the mock object of MediaHmiServiceInterface.
     */
    @Mock
    private MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * @brief Method to setUp().
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mSiriusxmHmiServiceInterface = mock(SiriusxmHmiServiceInterface.class);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        serviceInterfaceManager = mock(ServiceInterfaceManager.class);
        mPopupManager = mock(PopupManager.class);
        when(ServiceInterfaceManager.getInstance())
                .thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(serviceInterfaceManager.getSiriusHmiData()).thenReturn(mock(SiriusxmHmiData.class));
        when(serviceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        when(PopupManager.getInstance())
                .thenReturn(mPopupManager);
        mSpyModel = new SiriusxmPopupModelImpl(siriusxmPopupPresenter);
    }

    /**
     * @brief Method to test showPopup.
     */
    @Test
    public void test_showPopupFalseBindValue() {
        mSpyModel.showPopup(1, extPopupReqInfo, extPopupNotificationListener);
    }

    /**
     * @brief Method to test playConfirmationTone.
     */
    @Test
    public void test_playConfirmationTone() throws Exception {
        mSpyModel.playConfirmationTone(1);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void test_playSoundEffect() throws Exception {
        mSpyModel.playSoundEffect(1);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void test_playAlert() throws Exception {
        mSpyModel.playAlert(1);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSpyModel.getKeySenseValue();
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        mSiriusxmHmiServiceInterface.playSoundEffect(9);
    }

    /**
     * @brief Method to test showPopup.
     */
    @Test
    public void test_showPopupTrueBindValue() {
        when(serviceInterfaceManager.getPopupBindStatus()).thenReturn(true);
        mSpyModel.showPopup(1, extPopupReqInfo, extPopupNotificationListener);
    }


    /**
     * @brief Method to test showPopup.
     */
    @Test
    public void test_showPopupInvalidPopupNumber() {
        mSpyModel.showPopup(3, extPopupReqInfo, extPopupNotificationListener);
    }


    /**
     * @brief Method to test dismissPopup.
     */
    @Test
    public void dismissPopup() throws RemoteException {
        mPopupManager.cancel(1, true);
        mSpyModel.dismissPopup(1);
    }

    /**
     * @brief Method to test dismissAllPopup.
     */
    @Test
    public void dismissAllPopup() throws RemoteException {
        mSpyModel.dismissAllPopup();
        HashMap<Integer, Integer> mPopupStatusList = new HashMap<>();
        mPopupStatusList.put(1, 2);
        mPopupStatusList.put(2, 3);
        TestUtils.setFieldValue("mPopupStatusList", mSpyModel, mPopupStatusList);
        mPopupManager.cancel(1, true);
    }

    /**
     * @brief Method to test registerIntent.
     */
    @Test
    public void registerIntent() {
        mPopupManager.registerIntent(intentList, 3);
    }

    /**
     * @brief Method to test get instance.
     */
    @Test
    public void test_getInstance() {
        SiriusxmPopupPresenterImpl.getInstance(context);
    }

    /**
     * @brief Method to test getRadioId.
     */
    @Test
    public void test_getRadioId() {
        mSiriusxmHmiServiceInterface.getRadioId();
        mSpyModel.getRadioId(context, true, 1);
    }

    /**
     * @brief Method to test setUserMessageEventFeedback.
     */
    @Test
    public void test_setUserMessageEventFeedback() {
        mSiriusxmHmiServiceInterface.setUserMessageEventFeedback(1, 1);
        mSpyModel.setUserMessageEventFeedback(1, 1, 1);
    }

    /**
     * @brief Method to test setCurrentMessageEventVisible.
     */
    @Test
    public void test_setCurrentMessageEventVisible() {
        mSpyModel.setCurrentMessageEventVisible(1);
    }

    /**
     * @brief Method to test setManageNotificationPopupStatus.
     */
    @Test
    public void test_setManageNotificationPopupStatus() {
        mSpyModel.setManageNotificationPopupStatus(true);
    }

    /**
     * @brief Method to test getActivePhone.
     */
    @Test
    public void test_getActivePhone() {
        mSpyModel.getActivePhone();
    }

    /**
     * @brief Method to test dial.
     */
    @Test
    public void test_dial() {
        mSpyModel.dial("number", "deviceId");
    }

    /**
     * @brief Method to test setUpsellPopupStatus.
     */
    @Test
    public void test_setUpsellPopupStatus() {
        mSpyModel.setUpsellPopupStatus(true);
    }

    /**
     * @brief Method to test setSubscriptionPopupStatus.
     */
    @Test
    public void test_setSubscriptionPopupStatus() {
        mSpyModel.setSubscriptionPopupStatus(true);
    }

    /**
     * @brief Method to test setActivePopupReceiptNumber.
     */
    @Test
    public void test_setActivePopupReceiptNumber() {
        mSpyModel.setActivePopupReceiptNumber(1);
    }

    /**
     * @brief Method to test isActiveCallAvailable.
     */
    @Test
    public void test_isActiveCallAvailable() {
        mSpyModel.isActiveCallAvailable();
    }

    /**
     * @brief Method to test setNoDataModalStatus.
     */
    @Test
    public void test_setNoDataModalStatus() {
        mSpyModel.setNoDataModalStatus(true);
    }

    /**
     * @brief Method to test getNoDataModalStatus.
     */
    @Test
    public void test_getNoDataModalStatus() {
        mSpyModel.getNoDataModalStatus();
    }

    /**
     * @brief Method to test setBlockExplicitPopupStatus.
     */
    @Test
    public void test_setBlockExplicitPopupStatus() {
        mSpyModel.setBlockExplicitPopupStatus(true);
    }

    /**
     * @brief Method to test switchToSettingsFromPreset.
     */
    @Test
    public void test_switchToSettingsFromPreset() {
        mSpyModel.switchToSettingsFromPreset(1, context);
    }

    /**
     * @brief Method to test removeInboxMessage.
     */
    @Test
    public void test_removeInboxMessage() throws RemoteException {
        mSpyModel.removeInboxMessage("guId");
    }

    /**
     * @brief Method to test getCurrentSource.
     */
    @Test
    public void test_getCurrentSource() throws RemoteException {
        mSpyModel.getCurrentSource();
    }

    /**
     * @brief Method to test switchSourceToSxm.
     */
    @Test
    public void test_switchSourceToSxm() throws RemoteException {
        mSpyModel.switchSourceToSxm();
    }

    /**
     * @brief Method to test onNotifyIvsmAudioPlayCompleteEvent.
     */
    @Test
    public void test_onNotifyIvsmAudioPlayCompleteEvent() throws RemoteException {
        mSpyModel.onNotifyIvsmAudioPlayCompleteEvent();
    }

    /**
     * @brief Method to test handlePopUpDisplay.
     */
    @Test
    public void test_handlePopUpDisplay() throws Exception {
        Whitebox.invokeMethod(mSpyModel, "handlePopUpDisplay", 1);
    }

    /**
     * @brief Method to test registerIntent.
     */
    @Test
    public void test_registerIntent() throws RemoteException {
        mSpyModel.registerIntent(intentList, 1);
    }

    /**
     * @brief Method to test setUserMessageEventFeedbackWithGuId.
     */
    @Test
    public void test_setUserMessageEventFeedbackWithGuId() throws RemoteException {
        mSpyModel.setUserMessageEventFeedbackWithGuId(1, 1, "guId");
    }

    /**
     * @brief Method to test updatePopup.
     */
    @Test
    public void test_updatePopup() throws RemoteException {
        mSpyModel.updatePopup(1, updateInfo);
    }

}