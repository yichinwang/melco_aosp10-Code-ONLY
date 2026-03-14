/**
 * @file        SiriusxmPopupPresenterImplTest.java
 * @brief       Implementation of SiriusxmPopupPresenterImplTest.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.BuildConfig;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPopupModelImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Interface denoting for SiriusxmPopupPresenterImplTest.
 */

@RunWith(PowerMockRunner.class)
@Config(constants = BuildConfig.class)
@PrepareForTest({ServiceInterfaceManager.class, PopupManager.class,
        SiriusxmPopupPresenterImpl.class})
public class SiriusxmPopupPresenterImplTest {

    /**
     * Variable to store the mock object of SiriusxmPopupPresenterImpl.
     */
    private SiriusxmPopupPresenterImpl mSpyPresenter;

    /**
     * Variable to store the mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private SiriusxmHmiServiceInterface sSiriusxmHmiServiceInterface;

    /**
     * Variable to store the mock object of SiriusxmPopupModelImpl.
     */
    @Mock
    private SiriusxmPopupModelImpl mSpyModel;

    /**
     * Variable to store the mock object of Context.
     */
    @Mock
    private Context context;

    /**
     * Variable to store the mock object of Context.
     */
    @Mock
    private SiriusxmPopupModelImpl mSiriusxmPopupModel;

    /**
     * Variable to store the mock object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store the mock object of ISiriusxmPopupPresenter.
     */
    @Mock
    private ISiriusxmPopupPresenter siriusxmPopupPresenter;

    /**
     * Variable to store the mock object of intentList.
     */
    @Mock
    private List<Intent> intentList;

    /**
     * Variable to store the mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private  SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store GameScheduledModelCloseClickListener.
     */
    @Mock
    private SiriusxmPopupPresenterImpl.GameScheduledModelCloseClickListener mGameScheduledModelCloseClickListener;

    /**
     * Variable to store Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo extPopupReqInfo;

    /**
     * Variable to store Instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener extPopupNotificationListener;

    /**
     * Variable to store the mock object of PopupManager.
     */
    @Mock
    private PopupManager mPopupManager;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    private ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store mock object of MediaHmiData.
     */
    @Mock
    private MediaHmiData mediaHmiData;

    /**
     * Variable to store mock object of ExtPopupUpdateInfo.
     */
    @Mock
    ExtPopupUpdateInfo updateInfo;

    /**
     * Variable to store mock object of BlockExplicitModelCloseClickListener.
     */
    @Mock
    SiriusxmPopupPresenterImpl.BlockExplicitModelCloseClickListener mBlockExplicitModelCloseClickListener;

    /**
     * Variable to store mock object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store mock object of MediaHmiData.
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * @brief Method to setUp() the test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(sSiriusxmHmiServiceInterface);
        when(serviceInterfaceManager.getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        mSpyPresenter = new SiriusxmPopupPresenterImpl(context);
        mSpyModel = Mockito.spy(new SiriusxmPopupModelImpl(siriusxmPopupPresenter));
        PowerMockito.mockStatic(PopupManager.class);
        Mockito.when(PopupManager.getInstance()).thenReturn(mPopupManager);
        PowerMockito.when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mediaHmiData);
    }

    /**
     * @brief Method to test get instance.
     */
    @Test
    public void test_getInstance()  {
        SiriusxmPopupPresenterImpl.getInstance(context);
    }

    /**
     * @brief Method to test showPopup.
     */
    @Test
    public void test_showPopup()  {
        TestUtils.setFieldValue("mContext", mSpyPresenter, context);
        mSpyPresenter.showPopup(1, extPopupReqInfo, extPopupNotificationListener );
    }

    /**
     * @brief Method to test showPopup.
     */
    @Test
    public void test_showPopupInvalidPopupType()  {
        TestUtils.setFieldValue("mContext", mSpyPresenter, context);
        mSpyPresenter.showPopup(3, extPopupReqInfo, extPopupNotificationListener );
    }

    /**
     * @brief Method to test dismissPopup.
     */
    @Test
    public void test_dismissPopup() {
        mSpyPresenter.dismissPopup(3);
    }

    /**
     * @brief Method to test dismissPopup.
     */
    @Test
    public void test_dismissPopupInvalidPopupNumber() {
        mSpyPresenter.dismissPopup(-1);
    }

    /**
     * @brief Method to test dismissAllPopup.
     */
    @Test
    public void test_dismissAllPopup() {
        HashMap<Integer, Integer> mPopupStatusList = new HashMap<>();
        mPopupStatusList.put(1,2);
        mPopupStatusList.put(2,3);
        TestUtils.setFieldValue("mPopupStatusList", mSpyModel, mPopupStatusList);
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        mSpyPresenter.dismissAllPopup();
        verify(mSpyModel, atLeastOnce()).dismissAllPopup();
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        sSiriusxmHmiServiceInterface.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSpyPresenter.getKeySenseValue();
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        sSiriusxmHmiServiceInterface.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        sSiriusxmHmiServiceInterface.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        sSiriusxmHmiServiceInterface.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        sSiriusxmHmiServiceInterface.playSoundEffect(9);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        sSiriusxmHmiServiceInterface.playAlert(9);
    }


    /**
     * @brief Method to test registerIntent.
     */
    @Test
    public void test_registerIntent() {
        TestUtils.setFieldValue("intentList", mSpyPresenter, intentList);
        mSpyPresenter.registerIntent(intentList, 3);
    }

    /**
     * @brief Method to test tune channel.
     */
    @Test(expected = Exception.class)
    public void test_tuneChannel() throws Exception {
        Field field = PowerMockito.field(mSpyModel.getClass(), "sSiriusxmHmiServiceInterface");
        field.set(mSpyModel.getClass(), mock(SiriusxmHmiServiceInterface.class));
        //mSpyPresenter.tuneChannel(context, 3, true, 5);
    }

    /**
     * @brief Method to test set message event feed back.
     */
    @Test()
    public void test_setUserMessageEventFeedback() throws RemoteException {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.setUserMessageEventFeedback(0, 0, 0);
        Mockito.verify(mSpyModel, atLeastOnce()).setUserMessageEventFeedback(0, 0, 0);
    }

    /**
     * @brief Method to test setManageNotificationPopupStatus() for true.
     */
    @Test
    public void test_setManageNotificationPopupStatus() throws IllegalAccessException {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.setManageNotificationPopupStatus(true);
        Mockito.verify(mSpyModel, atLeastOnce()).setManageNotificationPopupStatus(true);
    }

    /**
     * @brief Method to test setManageNotificationPopupStatus() for false.
     */
    @Test
    public void test_setManageNotificationPopupStatus_ForFalse() throws IllegalAccessException {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.setManageNotificationPopupStatus(false);
        Mockito.verify(mSpyModel, atLeastOnce()).setManageNotificationPopupStatus(false);
    }

    /**
     * @brief Method to test PlaySoundEffect.
     */
    @Test
    public void test_playSoundEffect() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.playSoundEffect(1);
        verify(mSpyModel, atLeastOnce()).playSoundEffect(1);
    }

    /**
     * @brief Method to test playAlert.
     */
    @Test
    public void test_playAlert() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.playAlert(1);
        verify(mSpyModel, atLeastOnce()).playAlert(1);
    }

    /**
     * @brief Method to test playConfirmationTone.
     */
    @Test
    public void test_playConfirmationTone() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.playConfirmationTone(1);
        verify(mSpyModel, atLeastOnce()).playConfirmationTone(1);
    }

    /**
     * @brief Method to test getDismissListener.
     */
    @Test
    public void test_getDismissListener() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.getDismissListener();
    }

    /**
     * @brief Method to test setDismissListener.
     */
    @Test
    public void test_setDismissListener() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.setDismissListener(mSpyPresenter.getDismissListener());
    }

    /**
     * @brief Method to test setDismissListener.
     */
    @Test
    public void test_getRadioId() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.getRadioId(context,true,1);
        verify(mSpyModel, atLeastOnce()).getRadioId(context,true,1);
    }

    /**
     * @brief Method to test getActivePhone.
     */
    @Test
    public void test_getActivePhone() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.getActivePhone();
        verify(mSpyModel, atLeastOnce()).getActivePhone();
    }

    /**
     * @brief Method to test setCurrentMessageEventVisible.
     */
    @Test
    public void test_setCurrentMessageEventVisible() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.setCurrentMessageEventVisible(1);
        verify(mSpyModel, atLeastOnce()).setCurrentMessageEventVisible(1);
    }

    /**
     * @brief Method to test dial.
     */
    @Test
    public void test_dial() throws Exception {
        String number = "number";
        String deviceId = "deviceId";
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.dial(number,deviceId);
        verify(mSpyModel, atLeastOnce()).dial(number,deviceId);
    }

    /**
     * @brief Method to test setUpsellPopupStatus.
     */
    @Test
    public void test_setUpsellPopupStatus() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        Whitebox.setInternalState(mSpyModel,"mSiriusxmHmiData",mSiriusxmHmiData);
        mSpyPresenter.setUpsellPopupStatus(true);
    }

    /**
     * @brief Method to test autoDismiss.
     */
    @Test
    public void test_autoDismiss() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.autoDismiss();
    }

    /**
     * @brief Method to test onNotifyIvsmAudioPlayCompleteEvent.
     */
    @Test
    public void test_onNotifyIvsmAudioPlayCompleteEvent() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.onNotifyIvsmAudioPlayCompleteEvent();
    }

    /**
     * @brief Method to test switchSourceToSxm.
     */
    @Test
    public void test_switchSourceToSxm() throws Exception {
        mSpyPresenter.switchSourceToSxm();
    }

    /**
     * @brief Method to test getCurrentSource.
     */
    @Test
    public void test_getCurrentSource() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.getCurrentSource();
    }

    /**
     * @brief Method to test setGameScheduledModelCloseClickListener.
     */
    @Test
    public void test_setGameScheduledModelCloseClickListener() throws Exception {
        TestUtils.setFieldValue("mSiriusxmPopupModel", mSpyPresenter, mSpyModel);
        TestUtils.setFieldValue("mSiriusxmHmiServiceInterface", mSpyModel, mSiriusxmHmiServiceInterface);
        mSpyPresenter.setGameScheduledModelCloseClickListener(mGameScheduledModelCloseClickListener);
    }

    /**
     * @brief Method to test setSubscriptionPopupStatus.
     */
    @Test
    public void test_setSubscriptionPopupStatus() throws Exception {
        mSpyPresenter.setSubscriptionPopupStatus(true);
    }

    /**
     * @brief Method to test setActivePopupReceiptNumber.
     */
    @Test
    public void test_setActivePopupReceiptNumber() throws Exception {
        mSpyPresenter.setActivePopupReceiptNumber(1);
    }

    /**
     * @brief Method to test isActiveCallAvailable.
     */
    @Test
    public void test_isActiveCallAvailable() throws Exception {
        mSpyPresenter.isActiveCallAvailable();
    }

    /**
     * @brief Method to test setNoDataModalStatus.
     */
    @Test
    public void test_setNoDataModalStatus() throws Exception {
        mSpyPresenter.setNoDataModalStatus(true);
    }

    /**
     * @brief Method to test getNoDataModalStatus.
     */
    @Test
    public void test_getNoDataModalStatus() throws Exception {
        mSpyPresenter.getNoDataModalStatus();
    }

    /**
     * @brief Method to test setBlockExplicitPopupStatus.
     */
    @Test
    public void test_setBlockExplicitPopupStatus() throws Exception {
        mSpyPresenter.setBlockExplicitPopupStatus(true);
    }

    /**
     * @brief Method to test switchToSettingsFromPreset.
     */
    @Test
    public void test_switchToSettingsFromPreset() throws Exception {
        mSpyPresenter.switchToSettingsFromPreset(1,context);
        mSpyPresenter.switchToSettingsFromPreset(1,context,true);
    }

    /**
     * @brief Method to test updatePopup.
     */
    @Test
    public void test_updatePopup() throws Exception {
        mSpyPresenter.updatePopup(1,updateInfo);
    }

    /**
     * @brief Method to test removeInboxMessage.
     */
    @Test
    public void test_removeInboxMessage() throws Exception {
        mSpyPresenter.removeInboxMessage("guId");
    }

    /**
     * @brief Method to test setBlockExplicitModelCloseClickListener.
     */
    @Test
    public void test_setBlockExplicitModelCloseClickListener() throws Exception {
        mSpyPresenter.setBlockExplicitModelCloseClickListener(mBlockExplicitModelCloseClickListener);
    }

}