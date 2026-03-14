/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.HMI_COMMON_RESOURCES_PACKAGE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.STRING_TYPE_IDENTIFIER;

import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.appservice.tbm.R;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EECallButtonVariant;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PopupDataBuilderTest {

    private static final int NO_TIMEOUT = 0;
    private static final int FEATURE_NOT_AVAILABLE_EMEA_TIMEOUT = 5;
    private static final int LEGISLATIVE_CALL_START_TIMEOUT = 10;

    @Mock
    private Context mContext;

    @Mock
    private Resources mResources;

    private PopupDataBuilder mPopupDataBuilder;
    private final SequenceNumberGenerator mSequenceNumberGenerator =
            new SequenceNumberGenerator(0);

    @Before
    public void setUp() {
        Mockito.when(mContext.getPackageName()).thenReturn("tbmservice");
        Mockito.when(mContext.getResources()).thenReturn(mResources);
        Mockito.when(mResources.getInteger(Mockito.anyInt())).thenReturn(0);
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_7,
                EECallButtonVariant.SOS, EMarketArea.UNKNOWN);
    }

    @Test
    public void testGetSystemFailPopupData() {
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_8_4,
                EECallButtonVariant.SOS, EMarketArea.UNKNOWN);
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.SYSTEM_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertTrue(popupData.getBacklightOn());
        Assert.assertTrue(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());

        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_10_1_PORTRAIT,
                EECallButtonVariant.SOS, EMarketArea.UNKNOWN);
        popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.SYSTEM_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
        Assert.assertTrue(popupData.getBacklightOn());
        Assert.assertTrue(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
    }

    @Test
    public void testGetSosFailPopupData() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.SOS_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
        Assert.assertTrue(popupData.getBacklightOn());
        Assert.assertTrue(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
    }

    @Test
    public void testGetWifiFailPopupData() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.WIFI_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
    }

    @Test
    public void testGetGpsFailPopupData() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.GPS_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetBubFailPopupData() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());

        popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetTbmErrorPopupInvalidPopupId() {
        Assert.assertNull(mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.SOS_CALL_IN_PROGRESS, mSequenceNumberGenerator.getNextValue()));
    }

    @Test
    public void testSosCallInProgressPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_IN_PROGRESS);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_in_progress_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testSosCallInProgressNationalPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_IN_PROGRESS_NATIONAL);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_in_progress_national_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testSosCallRetryingPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_RETRYING);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_retrying_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testSosCallEndedPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_ENDED);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_ended_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testSosCallErrorPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_ERROR);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_error_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testSosCallFailedPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_FAILED);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_failed_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testSosCallNotAvailablePopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.SOS_CALL_FEATURE_NOT_AVAILABLE);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.sos_call_unavailable_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testAssistCallInProgressPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.ASSIST_CALL_IN_PROGRESS);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.assist_call_in_progress_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testAssistCallRetryingPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.ASSIST_CALL_RETRYING);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.assist_call_retrying_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testAssistCallEndedPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.ASSIST_CALL_ENDED);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.assist_call_ended_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testAssistCallFailedPopupData() {
        PopupData popupData = mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.ASSIST_CALL_FAILED);
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(R.layout.assist_call_failed_popup, popupData.getLayoutId());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetCallStatePopupInvalidPopupId() {
        Assert.assertNull(mPopupDataBuilder.getCallStatePopupData(
                InternalPopupNames.WIFI_FAIL_STS_POPUP));
    }

    @Test
    public void testGetCallStatePopupForDifferentScreenTypes() {
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_8_4,
                EECallButtonVariant.SOS, EMarketArea.UNKNOWN);
        PopupData popupData = mPopupDataBuilder
                .getCallStatePopupData(InternalPopupNames.SOS_CALL_IN_PROGRESS);
        Assert.assertEquals(R.layout.sos_call_in_progress_popup, popupData.getLayoutId());

        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_10_25,
                EECallButtonVariant.SOS, EMarketArea.UNKNOWN);
        popupData = mPopupDataBuilder
                .getCallStatePopupData(InternalPopupNames.ASSIST_CALL_IN_PROGRESS);
        Assert.assertEquals(R.layout.assist_call_in_progress_popup, popupData.getLayoutId());
    }

    @Test
    public void testGetFullScreenPopupWrongPopup() {
        Assert.assertNull(mPopupDataBuilder.getFullScreenPopup(
                InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP,
                mSequenceNumberGenerator.getNextValue()));
    }

    @Test
    public void testGetFullScreenPopupSosFail() {
        PopupData popupData = mPopupDataBuilder.getFullScreenPopup(
                InternalPopupNames.SOS_FAIL_STS_POPUP,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.user_off_popup_full_screen, popupData.getLayoutId());
        Assert.assertTrue(popupData.getBacklightOn());
        Assert.assertTrue(popupData.getBacklightOff());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetFullScreenPopupSystemFail() {
        PopupData popupData = mPopupDataBuilder.getFullScreenPopup(
                InternalPopupNames.SYSTEM_FAIL_STS_POPUP,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.user_off_popup_full_screen, popupData.getLayoutId());
        Assert.assertTrue(popupData.getBacklightOn());
        Assert.assertTrue(popupData.getBacklightOff());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetCallStatePopupECallButtonVariantHelp() {
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_10_25,
                EECallButtonVariant.HELP, EMarketArea.UNKNOWN);
        PopupData popupData = mPopupDataBuilder
                .getCallStatePopupData(InternalPopupNames.SOS_CALL_IN_PROGRESS);
        Assert.assertEquals(R.layout.sos_call_in_progress_popup, popupData.getLayoutId());
        popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
        popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.SOS_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
        popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.SYSTEM_FAIL_STS_POPUP, mSequenceNumberGenerator.getNextValue());
        Assert.assertEquals(R.layout.one_button_popup_with_three_message_tbm,
                popupData.getLayoutId());
    }

    @Test
    public void testGetFeatureNotAvailableAssistCallPopup() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.FEATURE_NOT_AVAILABLE_ASSIST_CALL,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.one_button_popup_centered_two_message,
                popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(9, popupData.getExtPopupReqInfo().getShowPriority());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetFeatureNotAvailableAssistCallEmeaPopup() {
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_7,
                EECallButtonVariant.SOS, EMarketArea.EMEA);
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.FEATURE_NOT_AVAILABLE_ASSIST_CALL,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.one_button_popup_centered_two_message,
                popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(9, popupData.getExtPopupReqInfo().getShowPriority());
        Assert.assertEquals(FEATURE_NOT_AVAILABLE_EMEA_TIMEOUT,
                popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetFeatureNotAvailableECallPopup() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.FEATURE_NOT_AVAILABLE_EMERGENCY_CALL,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.one_button_popup_centered_two_message,
                popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetFeatureNotAvailableECallEmeaPopup() {
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_7,
                EECallButtonVariant.SOS, EMarketArea.EMEA);
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.FEATURE_NOT_AVAILABLE_EMERGENCY_CALL,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.one_button_popup_centered_two_message,
                popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(FEATURE_NOT_AVAILABLE_EMEA_TIMEOUT,
                popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetFeatureNotAvailableECallPopupHelpButtonPortraitDisplay() {
        int resourceId = 42;
        String resourceValue = "Test";
        Mockito.when(mResources.getIdentifier(Mockito.anyString(),
                Mockito.eq(STRING_TYPE_IDENTIFIER), Mockito.eq(HMI_COMMON_RESOURCES_PACKAGE)))
                .thenReturn(resourceId);
        Mockito.when(mContext.getString(resourceId)).thenReturn(resourceValue);
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_10_1_PORTRAIT,
                EECallButtonVariant.HELP, EMarketArea.UNKNOWN);
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.FEATURE_NOT_AVAILABLE_EMERGENCY_CALL,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.one_button_popup_centered_two_message,
                popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(NO_TIMEOUT, popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetLegislativeECallPopup() {
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.fragment_popup_call_active, popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(LEGISLATIVE_CALL_START_TIMEOUT,
                popupData.getExtPopupReqInfo().getDisplayTime());
    }

    @Test
    public void testGetLegislativeECallPopupHelpButtonPortraitDisplay() {
        int resourceId = 42;
        String resourceValue = "Test";
        Mockito.when(mResources.getIdentifier(Mockito.anyString(),
                Mockito.eq(STRING_TYPE_IDENTIFIER), Mockito.eq(HMI_COMMON_RESOURCES_PACKAGE)))
                .thenReturn(resourceId);
        Mockito.when(mContext.getString(resourceId)).thenReturn(resourceValue);
        mPopupDataBuilder = new PopupDataBuilder(mContext, EDisplayType.DISPLAY_10_1_PORTRAIT,
                EECallButtonVariant.HELP, EMarketArea.UNKNOWN);
        PopupData popupData = mPopupDataBuilder.getTbmErrorPopupData(
                InternalPopupNames.ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START,
                mSequenceNumberGenerator.getNextValue());
        Assert.assertNotNull(popupData);
        Assert.assertEquals(R.layout.fragment_popup_call_active, popupData.getLayoutId());
        Assert.assertFalse(popupData.getBacklightOn());
        Assert.assertFalse(popupData.getBacklightOff());
        Assert.assertEquals(LEGISLATIVE_CALL_START_TIMEOUT,
                popupData.getExtPopupReqInfo().getDisplayTime());
    }
}
