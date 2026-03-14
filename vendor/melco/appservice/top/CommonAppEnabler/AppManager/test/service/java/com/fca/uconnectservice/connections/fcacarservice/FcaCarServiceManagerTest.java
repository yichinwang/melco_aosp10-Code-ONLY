/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.fcacarservice;

import static com.fca.uconnectservice.testutil.MockLidBuilder.mockLidError;
import static com.fca.uconnectservice.testutil.MockLidBuilder.mockLidFloat;
import static com.fca.uconnectservice.testutil.MockLidBuilder.mockLidInt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.saver.ConfigurationSaver;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.CanConfig;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@PrepareForTest({
        AppManagerService.class,
        FirstBootSaver.class,
        ILidDataProvider.class,
        LidValue.class,
        MLog.class,
        Context.class,
        FcaCarServiceManager.class,
        ConfigurationSaver.class,
        CanConfig.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class FcaCarServiceManagerTest {

    private static final float FLOAT_VAL = 0.333F;

    private static final String LID_NAME = "lidName";

    private static final String[] ARRAY_WITH_LID_NAME = new String[]{LID_NAME};

    private static final List<String> LIST_WITH_LID_NAME =
            Arrays.asList(ARRAY_WITH_LID_NAME);

    private static final int INT_VAL = 333;

    private FcaCarServiceManager mCanManager;

    @Mock private ILidDataProvider mCanServiceMock;

    @Mock private ConfigurationSaver mConfigSaverMock;

    @Mock private Context mCtxMock;

    @Mock private FirstBootSaver mFirstBootSaverMock;

    @Mock private CanConfig mCanConfigMock;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);

        when(AppManagerService.getContext()).thenReturn(mCtxMock);
        whenNew(FirstBootSaver.class).withArguments(mCtxMock).thenReturn(mFirstBootSaverMock);
        whenNew(ConfigurationSaver.class).withArguments(mCtxMock).thenReturn(mConfigSaverMock);

        mCanManager = new FcaCarServiceManager();
        mCanManager.setFcaCarService(mCanServiceMock);
    }

    @Test
    public void REF_30790_UT_001_setFcaCarService_null() {
        mCanManager.setFcaCarService(null);

        assertFalse(mCanManager.isConnected());
    }

    @Test
    public void REF_30790_UT_002_setFcaCarService_not_null() {
        mCanManager.setFcaCarService(mCanServiceMock);

        assertTrue(mCanManager.isConnected());
    }

    @Test
    public void REF_30790_UT_003_getLid_not_connected() {
        mCanManager.setFcaCarService(null);

        assertNull(mCanManager.getLid(LID_NAME));
    }

    @Test
    public void REF_30790_UT_004_getLid_remoteException() throws RemoteException {
        when(mCanServiceMock.getLidValue(LID_NAME)).thenThrow(RemoteException.class);

        assertNull(mCanManager.getLid(LID_NAME));
    }

    @Test
    public void REF_30790_UT_007_getLid_error_lid() throws RemoteException {
        LidValue lidMock = mockLidError(LID_NAME);
        when(mCanServiceMock.getLidValue(LID_NAME)).thenReturn(lidMock);

        assertNull(mCanManager.getLid(LID_NAME));
    }

    @Test
    public void REF_30790_UT_008_getLid() throws RemoteException {
        LidValue lidMock = mockLidInt(LID_NAME, INT_VAL);
        when(mCanServiceMock.getLidValue(LID_NAME)).thenReturn(lidMock);
        doAnswer(inv -> {
            assertEquals(lidMock, LidValue[].class.cast(inv.getArgument(0))[0]);
            return (Void.class.cast(null));
        }).when(mConfigSaverMock).saveLidValues(anyList());

        assertEquals(lidMock, mCanManager.getLid(LID_NAME));
    }

    @Test
    public void REF_30790_UT_009_getLidAsList_not_connected() {
        mCanManager.setFcaCarService(null);

        assertTrue(mCanManager.getLidAsList(ARRAY_WITH_LID_NAME).isEmpty());
    }

    @Test
    public void REF_30790_UT_010_getLidAsList_remoteException() throws RemoteException {
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME)).thenThrow(RemoteException.class);

        assertTrue(mCanManager.getLidAsList(ARRAY_WITH_LID_NAME).isEmpty());
    }

    @Test
    public void REF_30790_UT_011_getLidAsList_all_lids_have_error() throws RemoteException {
        ArrayList<LidValue> response = new ArrayList<LidValue>() {{
            add(mockLidError(LID_NAME));
            add(mockLidError(LID_NAME));
            add(mockLidError(LID_NAME));
            add(mockLidError(LID_NAME));
        }};
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME)).thenReturn(response);

        assertTrue(mCanManager.getLidAsList(ARRAY_WITH_LID_NAME).isEmpty());
    }

    @Test
    public void REF_30790_UT_012_getLidAsList_error_lids_mixed_with_ok_ones() throws RemoteException {
        ArrayList<LidValue> twoOkTwoError = new ArrayList<LidValue>() {{
            add(mockLidInt(LID_NAME, INT_VAL));
            add(mockLidError(LID_NAME));
            add(mockLidFloat(LID_NAME, FLOAT_VAL));
            add(mockLidError(LID_NAME));
        }};
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME)).thenReturn(twoOkTwoError);

        assertTrue(mCanManager.getLidAsList(ARRAY_WITH_LID_NAME).isEmpty());
    }

    @Test
    public void REF_30790_UT_013_getLidAsList_no_lids_obtained() throws RemoteException {
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME)).thenReturn(new ArrayList<>());

        assertTrue(mCanManager.getLidAsList(ARRAY_WITH_LID_NAME).isEmpty());
    }

    @Test
    public void REF_30790_UT_014_getLidAsList() throws RemoteException {
        LidValue expected = mockLidInt(LID_NAME, INT_VAL);
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME))
                .thenReturn(new ArrayList<LidValue>() {{ add(expected); }});

        List<LidValue> actual = mCanManager.getLidAsList(ARRAY_WITH_LID_NAME);

        assertEquals(1, actual.size());
        assertEquals(expected.getName(), actual.get(0).getName());
        assertEquals(expected.getValue().intValue(), actual.get(0).getValue().intValue());
    }

    @Test
    public void REF_30790_UT_015_saveLid_listOverload_not_first_boot() throws RemoteException {
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(false);
        LidValue lidMock = mockLidInt(LID_NAME, INT_VAL);
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME))
                .thenReturn(new ArrayList<LidValue>() {{ add(lidMock); }});

        mCanManager.getLidAsList(ARRAY_WITH_LID_NAME);

        verify(mConfigSaverMock, never()).saveLidValues(anyList());
    }

    @Test
    public void REF_30790_UT_016_saveLid_listOverload_first_boot() throws RemoteException {
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(true);
        LidValue lidMock = mockLidInt(LID_NAME, INT_VAL);
        when(mCanServiceMock.getLidValueList(LIST_WITH_LID_NAME))
                .thenReturn(new ArrayList<LidValue>() {{ add(lidMock); }});

        mCanManager.getLidAsList(ARRAY_WITH_LID_NAME);

        verify(mConfigSaverMock).saveLidValues(anyList());
    }

    @Test
    public void REF_30790_UT_017_getCanArchi_success() throws RemoteException {
        ECanArchi expectedValue = ECanArchi.PNET;
        when(mCanServiceMock.getCanConfig()).thenReturn(mCanConfigMock);
        when(mCanConfigMock.getCanArchiValue()).thenReturn(expectedValue);

        assertEquals(mCanManager.getCanArchi(), expectedValue);
    }

    @Test
    public void REF_30790_UT_018_getCanArchi_Null() throws RemoteException {
        when(mCanServiceMock.getCanConfig()).thenReturn(mCanConfigMock);
        when(mCanConfigMock.getCanArchiValue()).thenReturn(null);

        assertNull(mCanManager.getCanArchi());
    }

    @Test
    public void REF_30790_UT_019_getCanArchi_notConnected() throws RemoteException {
        mCanManager.setFcaCarService(null);

        assertNull(mCanManager.getCanArchi());
    }

    @Test
    public void REF_30790_UT_020_getCanArchi_throwRemoteException() throws RemoteException {
        when(mCanServiceMock.getCanConfig()).thenThrow(RemoteException.class);

        assertNull(mCanManager.getCanArchi());
    }
}
