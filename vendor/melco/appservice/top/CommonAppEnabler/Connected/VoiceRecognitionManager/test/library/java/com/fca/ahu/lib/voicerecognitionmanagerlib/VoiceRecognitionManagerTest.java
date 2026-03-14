/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.voicerecognitionmanagerlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.app.Service;
import android.os.Binder;

import com.fca.ahu.lib.voicerecognitionmanagerlib.VoiceRecognitionManager;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IVoiceRecognitionManager;
import com.fca.uconnect.managers.IVoiceRecognitionManager.Category;
import com.fca.uconnect.managers.IVoiceRecognitionManager.FCAIVoiceRecognitionCallback;
import com.fca.uconnect.managers.IVoiceRecognitionManager.VRSessionStatus;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IFCAIVoiceRecognitionCallback;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IVoiceRecognitionService;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class})
public class VoiceRecognitionManagerTest {

    private final String CONVERT_MAP_TO_ENUM_METHOD_NAME = "convertOrdinalMapToEnum";
    private final String CALLBACK_FIELD_NAME = "mFcaVoiceRecognitionCallback_aidl";
    private final String SET_CALLBACKS_FIELD_NAME = "mFcaVoiceRecognitionCallbacks";

    private final String CMD = "cmd";
    private final String TTS = "TTS";
    private final String DEVICE_ID = "id";

    private final int CATEGORY_ORDINAL = 0; // COMMAND_GENERIC ordinal
    private final int OUT_OF_BOUND_ORDINAL = 10;
    private final long TS_REQUEST = 0;
    private final long TS_COMPLETION = 0;
    private final int STATUS_ORDINAL = 0; // STARTED ordinal

    private final boolean SUCCESSFUL = true;
    private final boolean PASSENGER_REQUEST = true;
    private final boolean IS_DIALOG = true;

    @Mock private IVoiceRecognitionService mIVoiceRecognitionServiceMock;
    @Mock private FCAIVoiceRecognitionCallback mFCAIVoiceRecognitionCallbackMock;

    private VoiceRecognitionManager mVoiceRecognitionManager;

    private enum OtherEnum {VAL1, VAL2}

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mVoiceRecognitionManager = new VoiceRecognitionManager(mIVoiceRecognitionServiceMock);
    }

    private void addCallbackToTheSet() {
        Set<FCAIVoiceRecognitionCallback> mFcaVoiceRecognitionCallbacks =
                Whitebox.getInternalState(mVoiceRecognitionManager, SET_CALLBACKS_FIELD_NAME);
        mFcaVoiceRecognitionCallbacks.clear();
        mFcaVoiceRecognitionCallbacks.add(mFCAIVoiceRecognitionCallbackMock);
    }

    @Test
    public void REF_19471_UT_001_constructorTest() {
        assertNotNull(new VoiceRecognitionManager(mIVoiceRecognitionServiceMock));
    }

    @Test
    public void REF_19471_UT_002_getManagerVersion() {
        assertEquals(mVoiceRecognitionManager.getManagerVersion(),
                IVoiceRecognitionManager.version);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_19471_UT_003_getNumTTSMessageReceived() throws Exception {
        mVoiceRecognitionManager.getNumTTSMessageReceived();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_19471_UT_004_getTTSMessageInitiated() throws Exception {
        mVoiceRecognitionManager.getTTSMessageInitiated();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_19471_UT_005_getVRStatus() throws Exception {
        mVoiceRecognitionManager.getVRStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_19471_UT_006_getExtDeviceVRStatus() throws Exception {
        mVoiceRecognitionManager.getExtDeviceVRStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_19471_UT_007_getOnBoardVRStatus() throws Exception {
        mVoiceRecognitionManager.getOnBoardVRStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_19471_UT_008_registerVoiceRecognitionCallback() throws Exception {
        mVoiceRecognitionManager.registerVoiceRecognitionCallback(null);
    }

    @Test
    public void REF_19471_UT_009_unregisterVoiceRecognitionCallback() throws Exception {
        assertFalse(mVoiceRecognitionManager.unregisterVoiceRecognitionCallback(null));
    }

    @Test
    public void REF_19471_UT_010_convertOrdinalMapToEnum() throws Exception {
        Method method = Whitebox.getMethod(VoiceRecognitionManager.class,
                CONVERT_MAP_TO_ENUM_METHOD_NAME, HashMap.class, Class.class, HashMap.class);

        Map<String, Integer> ordinalMap = new HashMap<>();
        ordinalMap.put("key1", 0);
        ordinalMap.put("key2", 1);

        Map<String, IVoiceRecognitionManager.VRSessionStatus> expectedRes = new HashMap<>();
        expectedRes.put("key1", IVoiceRecognitionManager.VRSessionStatus.STARTED);
        expectedRes.put("key2", IVoiceRecognitionManager.VRSessionStatus.ENDED);

        assertEquals(method.invoke(mVoiceRecognitionManager, ordinalMap,
                IVoiceRecognitionManager.VRSessionStatus.class, null), expectedRes);
    }

    @Test
    public void REF_19471_UT_011_convertOrdinalMapToEnum_indexOutOfBoundsException()
            throws Exception {
        Method method = Whitebox.getMethod(VoiceRecognitionManager.class,
                CONVERT_MAP_TO_ENUM_METHOD_NAME, HashMap.class, Class.class, HashMap.class);

        Map<String, Integer> ordinalMap = new HashMap<>();
        ordinalMap.put("key1", 10);

        assertNull(method.invoke(mVoiceRecognitionManager, ordinalMap,
                IVoiceRecognitionManager.VRSessionStatus.class, null));
    }

    @Test
    public void REF_19471_UT_012_convertOrdinalMapToEnum_otherEnumType() throws Exception {
        Method method = Whitebox.getMethod(VoiceRecognitionManager.class,
                CONVERT_MAP_TO_ENUM_METHOD_NAME, HashMap.class, Class.class, HashMap.class);

        Map<String, Integer> ordinalMap = new HashMap<>();
        ordinalMap.put("key1", 10);

        assertNull(method.invoke(mVoiceRecognitionManager, ordinalMap, OtherEnum.class, null));
    }

    @Test
    public void REF_19471_UT_013_onTTSMessageReceived() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onTTSMessageReceived();

        verify(mFCAIVoiceRecognitionCallbackMock).onTTSMessageReceived();
    }

    @Test
    public void REF_19471_UT_014_onTTSMessageInitiated() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onTTSMessageInitiated();

        verify(mFCAIVoiceRecognitionCallbackMock).onTTSMessageInitiated();
    }

    @Test
    public void REF_19471_UT_015_onVRCommandUsage() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onVRCommandUsage(CATEGORY_ORDINAL, CMD, TS_REQUEST, SUCCESSFUL,
                TS_COMPLETION, PASSENGER_REQUEST, IS_DIALOG);

        verify(mFCAIVoiceRecognitionCallbackMock).onVRCommandUsage(Category.COMMAND_GENERIC, CMD,
                TS_REQUEST, SUCCESSFUL, TS_COMPLETION, PASSENGER_REQUEST, IS_DIALOG);
    }

    @Test
    public void REF_19471_UT_016_onVRCommandUsage_ArrayIndexOutOfBoundsException()
            throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onVRCommandUsage(OUT_OF_BOUND_ORDINAL, CMD, TS_REQUEST, SUCCESSFUL,
                TS_COMPLETION, PASSENGER_REQUEST, IS_DIALOG);

        verify(mFCAIVoiceRecognitionCallbackMock, never()).onVRCommandUsage(any(), eq(CMD),
                eq(TS_REQUEST), eq(SUCCESSFUL), eq(TS_COMPLETION),
                eq(PASSENGER_REQUEST), eq(IS_DIALOG));
    }

    @Test
    public void REF_19471_UT_017_onTTSPlaybackUnrecognized() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        byte[] providedByteAudio = {0x00, 0x01, 0x00};
        Byte[] expectedByteAudio = {new Byte(providedByteAudio[0]),
                new Byte(providedByteAudio[1]), new Byte(providedByteAudio[2])};

        addCallbackToTheSet();

        callback.onTTSPlaybackUnrecognized(providedByteAudio, TS_REQUEST, TTS);

        verify(mFCAIVoiceRecognitionCallbackMock).
                onTTSPlaybackUnrecognized(expectedByteAudio, TS_REQUEST, TTS);
    }

    @Test
    public void REF_19471_UT_018_onCancelCommand() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onCancelCommand(CATEGORY_ORDINAL, CMD, TS_REQUEST);

        verify(mFCAIVoiceRecognitionCallbackMock).
                onCancelCommand(Category.COMMAND_GENERIC, CMD, TS_REQUEST);
    }

    @Test
    public void REF_19471_UT_019_onCancelCommand_ArrayIndexOutOfBoundsException() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onCancelCommand(OUT_OF_BOUND_ORDINAL, CMD, TS_REQUEST);

        verify(mFCAIVoiceRecognitionCallbackMock, never()).
                onCancelCommand(any(), eq(CMD), eq(TS_REQUEST));
    }

    @Test
    public void REF_19471_UT_020_onVRStatusChange() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onVRStatusChange(true);

        verify(mFCAIVoiceRecognitionCallbackMock).onVRStatusChange(true);
    }

    @Test
    public void REF_19471_UT_021_onExtDeviceVRStatusChange() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onExtDeviceVRStatusChange(DEVICE_ID, STATUS_ORDINAL);

        verify(mFCAIVoiceRecognitionCallbackMock).
                onExtDeviceVRStatusChange(DEVICE_ID, VRSessionStatus.STARTED);
    }

    @Test
    public void REF_19471_UT_022_onExtDeviceVRStatusChange_arrayIndexOutOfBoundsException()
            throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onExtDeviceVRStatusChange(DEVICE_ID, OUT_OF_BOUND_ORDINAL);

        verify(mFCAIVoiceRecognitionCallbackMock, never()).
                onExtDeviceVRStatusChange(eq(DEVICE_ID), any());
    }

    @Test
    public void REF_19471_UT_023_onOnBoardVRStatusChange() throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onOnBoardVRStatusChange(STATUS_ORDINAL);

        verify(mFCAIVoiceRecognitionCallbackMock).onOnBoardVRStatusChange(VRSessionStatus.STARTED);
    }

    @Test
    public void REF_19471_UT_024_onOnBoardVRStatusChange_arrayIndexOutOfBoundsException()
            throws Exception {
        IFCAIVoiceRecognitionCallback callback =
                Whitebox.getInternalState(mVoiceRecognitionManager, CALLBACK_FIELD_NAME);

        addCallbackToTheSet();

        callback.onOnBoardVRStatusChange(OUT_OF_BOUND_ORDINAL);

        verify(mFCAIVoiceRecognitionCallbackMock, never()).onOnBoardVRStatusChange(any());
    }
}
