/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static com.fca.uconnectservice.AppManagerConstants.CAN_ARCHI;
import static com.fca.uconnectservice.AppManagerConstants.TBM_PRESENT;
import static com.fca.uconnectservice.connections.AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;
import static com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue.Type.VAL_FLOAT;
import static com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue.Type.VAL_INT;
import static com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue.Type.VAL_LONG;
import static com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue.Type.VAL_UNDEFINED;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.ATL_M;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.PNET2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

@PrepareForTest({
        CompletableResponse.class,
        ConfigurationSaver.class,
        Context.class,
        FcaCarServiceManager.class,
        LidValue.class,
        MLog.class,
        SharedPreferences.class,
        SharedPreferences.Editor.class,
        VarianInfoManager.class,
        VehicleConfigManagerAdapter.class})
@SuppressStaticInitializationFor({
        "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class ConfigurationSaverTest {

    private static final String CONFIGURATION_FILE = "CONFIGURATION";

    private static final String INT_KEY_NAME = "INT_KEY_NAME";

    private static final int INT_KEY_VALUE = 42;

    private static final int OTHER_INT_KEY_VALUE = 24;

    private static final String LONG_KEY_NAME = "LONG_KEY_NAME";

    private static final long LONG_KEY_VALUE = 42;

    private static final long OTHER_LONG_KEY_VALUE = 24;

    private static final String FLOAT_KEY_NAME = "FLOAT_KEY_NAME";

    private static final float FLOAT_KEY_VALUE = 42.0F;

    private static final float OTHER_FLOAT_KEY_VALUE = 24.0F;

    private static final String UNDEFINED_KEY_NAME = "UNDEFINED_KEY_NAME";

    private SharedPreferences mPrefsMock;

    private Editor mEditorMock;

    private Context mContextMock;

    private VarianInfoManager mViManagerMock;

    private VehicleConfigManagerAdapter mVcmAdapterMock;

    private CompletableResponse<ECanArchi> mCompletableArchiMock;

    private FcaCarServiceManager mCarServiceManagerMock;

    private LidValue mIntLidValueMock;

    private LidValue mIntLidOtherValueMock;

    private LidValue mLongLidValueMock;

    private LidValue mLongLidOtherValueMock;

    private LidValue mFloatLidValueMock;

    private LidValue mFloatLidOtherValueMock;

    private LidValue mUndefLidValueMock;

    private ConfigurationSaver mSaver;

    @Before
    @SuppressWarnings("unchecked")
    public void setup() throws Exception {
        mockStatic(VarianInfoManager.class);
        mockStatic(VehicleConfigManagerAdapter.class);
        mockStatic(MLog.class);

        mContextMock = mock(Context.class);
        mPrefsMock = mock(SharedPreferences.class);
        mEditorMock = mock(SharedPreferences.Editor.class);
        mViManagerMock = mock(VarianInfoManager.class);
        mVcmAdapterMock = mock(VehicleConfigManagerAdapter.class);
        mCompletableArchiMock = mock(CompletableResponse.class);
        mCarServiceManagerMock = mock(FcaCarServiceManager.class);

        mIntLidValueMock = mockLid(INT_KEY_NAME, VAL_INT, INT_KEY_VALUE);
        mIntLidOtherValueMock = mockLid(INT_KEY_NAME, VAL_INT, OTHER_INT_KEY_VALUE);

        mLongLidValueMock = mockLid(LONG_KEY_NAME, VAL_LONG, LONG_KEY_VALUE);
        mLongLidOtherValueMock = mockLid(LONG_KEY_NAME, VAL_LONG, OTHER_LONG_KEY_VALUE);

        mFloatLidValueMock = mockLid(FLOAT_KEY_NAME, VAL_FLOAT, FLOAT_KEY_VALUE);
        mFloatLidOtherValueMock = mockLid(FLOAT_KEY_NAME, VAL_FLOAT, OTHER_FLOAT_KEY_VALUE);

        mUndefLidValueMock = mockLid(UNDEFINED_KEY_NAME, VAL_UNDEFINED, null);

        when(mContextMock.getSharedPreferences(CONFIGURATION_FILE, Context.MODE_PRIVATE))
                .thenReturn(mPrefsMock);
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(VarianInfoManager.getInstance()).thenReturn(mViManagerMock);
        when(VehicleConfigManagerAdapter.getInstance()).thenReturn(mVcmAdapterMock);
        when(mVcmAdapterMock.getCanArchi()).thenReturn(mCompletableArchiMock);
        whenNew(FcaCarServiceManager.class).withNoArguments().thenReturn(mCarServiceManagerMock);

        mSaver = new ConfigurationSaver(mContextMock);
    }

    @Test
    public void REF_28927_UT_001_saveLidValues_nulled_arg() {
        mSaver.saveLidValues(null);

        PowerMockito.verifyNoMoreInteractions(mEditorMock);
    }

    @Test
    public void REF_28927_UT_002_saveLidValues_empty_arg() {
        mSaver.saveLidValues(new ArrayList<>());

        verifyNoEdit();
        verifyApply();
    }

    @Test
    public void REF_28927_UT_003_saveLidValues() {
        ArrayList<LidValue> lids = new ArrayList<>();
        lids.add(mIntLidValueMock);
        lids.add(mLongLidValueMock);
        lids.add(mFloatLidValueMock);

        mSaver.saveLidValues(lids);

        verifyEdit(INT_KEY_NAME, INT_KEY_VALUE);
        verifyEdit(LONG_KEY_NAME, LONG_KEY_VALUE);
        verifyEdit(FLOAT_KEY_NAME, FLOAT_KEY_VALUE);
        verifyApply();
    }

    @Test
    public void REF_28927_UT_004_saveLidValues_undefined_lid_type() {
        mSaver.saveLidValues(new ArrayList<LidValue>() {{ add(mUndefLidValueMock); }});

        verifyNoEditForKey(UNDEFINED_KEY_NAME);
        verifyApply();
    }

    @Test
    public void REF_28927_UT_005_getAllCachedLidNames_only_tbm() {
        setupAllKeysMap(TBM_PRESENT);

        assertEquals(0, mSaver.getAllCachedLidNames().length);
    }

    @Test
    public void REF_28927_UT_006_getAllCachedLidNames_only_canArchi() {
        setupAllKeysMap(CAN_ARCHI);

        assertEquals(0, mSaver.getAllCachedLidNames().length);
    }

    @Test
    public void REF_28927_UT_007_getAllCachedLidNames_only_tbm_and_canArchi() {
        setupAllKeysMap(TBM_PRESENT, CAN_ARCHI);

        assertEquals(0, mSaver.getAllCachedLidNames().length);
    }

    @Test
    public void REF_28927_UT_008_getAllCachedLidNames_not_tbm_and_not_canArchi() {
        String[] cachedKeys = {"NOT_A_TBM_PROXI_KEY", "NOT_A_CAN_ARCHI_PROXI_KEY"};
        setupAllKeysMap(cachedKeys);

        assertEquals(cachedKeys.length, mSaver.getAllCachedLidNames().length);
    }

    @Test
    public void REF_28927_UT_009_getAllCachedLidNames_nothing() {
        setupAllKeysMap(new String[] {});

        assertEquals(0, mSaver.getAllCachedLidNames().length);
    }

    @Test
    public void REF_28927_UT_010_detectConfigurationUpdate_first_boot() {
        setupNotCachedTbm();
        setupActualTbm(INT_KEY_VALUE);
        setupNotCachedCanArchi();
        setupActualCanArchi(PNET2);
        setupNotCachedLids();
        setupActualLids(mFloatLidValueMock);

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyEdit(TBM_PRESENT, INT_KEY_VALUE);
        verifyEdit(CAN_ARCHI, PNET2.ordinal());
        verifyNoEditForKey(mFloatLidValueMock.getName());
    }

    @Test
    public void REF_28927_UT_011_detectConfigurationUpdate_tbm_changed() {
        setupChangedTbm();
        setupUnchangedCanArchi();
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyChangedTbm();
        verifyUnchangedCanArchi();
        verifyUnchangedLids();
    }

    @Test
    public void REF_28927_UT_012_detectConfigurationUpdate_canArchi_changed() {
        setupUnchangedTbm();
        setupChangedCanArchi();
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyUnchangedTbm();
        verifyChangedCanArchi();
        verifyUnchangedLids();
    }

    @Test
    public void REF_28927_UT_013_detectConfigurationUpdate_lids_changed() {
        setupUnchangedTbm();
        setupUnchangedCanArchi();
        setupChangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyUnchangedTbm();
        verifyUnchangedCanArchi();
        verifyChangedLids();
    }

    @Test
    public void REF_28927_UT_014_detectConfigurationUpdate_tbm_canArchi_changed() {
        setupChangedTbm();
        setupChangedCanArchi();
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyChangedTbm();
        verifyChangedCanArchi();
        verifyUnchangedLids();
    }

    @Test
    public void REF_28927_UT_015_detectConfigurationUpdate_tbm_lids_changed() {
        setupChangedTbm();
        setupUnchangedCanArchi();
        setupChangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyChangedTbm();
        verifyUnchangedCanArchi();
        verifyChangedLids();
    }

    @Test
    public void REF_28927_UT_016_detectConfigurationUpdate_canArchi_lids_changed() {
        setupUnchangedTbm();
        setupChangedCanArchi();
        setupChangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyUnchangedTbm();
        verifyChangedCanArchi();
        verifyChangedLids();
    }

    @Test
    public void REF_28927_UT_017_detectConfigurationUpdate_nothing_changed() {
        setupUnchangedTbm();
        setupUnchangedCanArchi();
        setupUnchangedLids();

        assertFalse(mSaver.detectConfigurationUpdate());

        verifyNoEdit();
    }

    @Test
    public void REF_28927_UT_018_detectConfigurationUpdate_tbm_not_chached() {
        setupNotCachedTbm();
        setupActualTbm(INT_KEY_VALUE);
        setupUnchangedCanArchi();
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyEdit(TBM_PRESENT, INT_KEY_VALUE);
        verifyUnchangedCanArchi();
        verifyUnchangedLids();
    }

    @Test
    public void REF_28927_UT_019_detectConfigurationUpdate_canArchi_not_chached() {
        setupUnchangedTbm();
        setupNotCachedCanArchi();
        setupActualCanArchi(PNET2);
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyUnchangedTbm();
        verifyEdit(CAN_ARCHI, PNET2.ordinal());
        verifyUnchangedLids();
    }

    @Test
    public void REF_28927_UT_020_detectConfigurationUpdate_lids_not_chached() {
        setupUnchangedTbm();
        setupUnchangedCanArchi();
        setupNotCachedLids();
        setupActualLids(mFloatLidValueMock);

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyUnchangedTbm();
        verifyUnchangedCanArchi();
        verifyNoEditForKey(mFloatLidValueMock.getName());
    }

    @Test
    public void REF_28927_UT_021_detectConfigurationUpdate_tbm_canArchi_not_chached() {
        setupNotCachedTbm();
        setupActualTbm(INT_KEY_VALUE);
        setupNotCachedCanArchi();
        setupActualCanArchi(PNET2);
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyEdit(TBM_PRESENT, INT_KEY_VALUE);
        verifyEdit(CAN_ARCHI, PNET2.ordinal());
        verifyUnchangedLids();
    }

    @Test
    public void REF_28927_UT_022_detectConfigurationUpdate_canArchi_lids_not_chached() {
        setupUnchangedTbm();
        setupNotCachedCanArchi();
        setupActualCanArchi(PNET2);
        setupNotCachedLids();
        setupActualLids(mFloatLidValueMock);

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyUnchangedTbm();
        verifyEdit(CAN_ARCHI, PNET2.ordinal());
        verifyNoEditForKey(mFloatLidValueMock.getName());
    }

    @Test
    public void REF_28927_UT_023_detectConfigurationUpdate_tbm_lids_not_chached() {
        setupNotCachedTbm();
        setupActualTbm(INT_KEY_VALUE);
        setupUnchangedCanArchi();
        setupNotCachedLids();
        setupActualLids(mFloatLidValueMock);

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyEdit(TBM_PRESENT, INT_KEY_VALUE);
        verifyUnchangedCanArchi();
        verifyNoEditForKey(mFloatLidValueMock.getName());
    }

    @Test
    public void REF_28927_UT_024_detectConfigurationUpdate_no_lids_from_car_service() {
        setupUnchangedTbm();
        setupUnchangedCanArchi();
        setupCachedLids(mLongLidValueMock);
        setupActualLids(new LidValue[] {});

        assertTrue(mSaver.detectConfigurationUpdate());
    }

    @Test
    public void REF_28927_UT_025_detectConfigurationUpdate_unsupported_type_of_actual_lid() {
        setupUnchangedTbm();
        setupUnchangedCanArchi();
        setupCachedLids(mockLid(UNDEFINED_KEY_NAME, VAL_INT, INT_KEY_VALUE));
        setupActualLids(mockLid(UNDEFINED_KEY_NAME, VAL_UNDEFINED, null));

        assertFalse(mSaver.detectConfigurationUpdate());
    }

    @Test
    public void REF_28927_UT_026_detectConfigurationUpdate_nulled_actual_canArchi() {
        setupUnchangedTbm();
        setupCachedCanArchi(PNET2);
        setupActualCanArchi(null);
        setupUnchangedLids();

        assertTrue(mSaver.detectConfigurationUpdate());

        verifyNoEditForKey(CAN_ARCHI);
    }

    @Test
    public void REF_28927_UT_027_clearData() {
        ConfigurationSaver spy = spy(new ConfigurationSaver(mContextMock));

        spy.clearData();

        verify(spy).clear();
        verify(spy).apply();
    }

    private LidValue mockLid(String name, LidValue.Type type, Number value) {
        LidValue lidMock = mock(LidValue.class);

        when(lidMock.getName()).thenReturn(name);
        when(lidMock.getType()).thenReturn(type);
        when(lidMock.getValue()).thenReturn(value);

        return lidMock;
    }

    private void verifyEdit(String keyName, int keyValue) {
        Mockito.verify(mEditorMock).putInt(keyName, keyValue);
    }

    private void verifyEdit(String keyName, long keyValue) {
        Mockito.verify(mEditorMock).putLong(keyName, keyValue);
    }

    private void verifyEdit(String keyName, float keyValue) {
        Mockito.verify(mEditorMock).putFloat(keyName, keyValue);
    }

    private void verifyApply() {
        Mockito.verify(mEditorMock).apply();
    }

    private void verifyNoEdit() {
        Mockito.verify(mEditorMock, never()).putInt(anyString(), anyInt());
        Mockito.verify(mEditorMock, never()).putLong(anyString(), anyLong());
        Mockito.verify(mEditorMock, never()).putFloat(anyString(), anyFloat());
        Mockito.verify(mEditorMock, never()).putBoolean(anyString(), anyBoolean());
        Mockito.verify(mEditorMock, never()).putString(anyString(), anyString());
    }

    private void verifyNoEditForKey(String keyName) {
        Mockito.verify(mEditorMock, never()).putInt(eq(keyName), anyInt());
        Mockito.verify(mEditorMock, never()).putLong(eq(keyName), anyLong());
        Mockito.verify(mEditorMock, never()).putFloat(eq(keyName), anyFloat());
        Mockito.verify(mEditorMock, never()).putBoolean(eq(keyName), anyBoolean());
        Mockito.verify(mEditorMock, never()).putString(eq(keyName), anyString());
    }

    private void setupAllKeysMap(String... keys) {
        when(mPrefsMock.getAll()).then(inv -> {
            return new HashMap<String, Object>() {{
                for (String key : keys) {
                    put(key, new Object());
                }
            }};
        });

    }

    private void setupActualTbm(int tbm) {
        when(mViManagerMock.getTBMPresent()).thenReturn(tbm);
    }

    private void setupCachedTbm(int tbm) {
        when(mPrefsMock.getInt(TBM_PRESENT, PROPERTY_NOT_SUPPORTED_VALUE)).thenReturn(tbm);
    }

    private void setupNotCachedTbm() {
        when(mPrefsMock.getInt(TBM_PRESENT, PROPERTY_NOT_SUPPORTED_VALUE))
                .thenReturn(PROPERTY_NOT_SUPPORTED_VALUE);
    }

    private void setupUnchangedTbm() {
        setupCachedTbm(INT_KEY_VALUE);
        setupActualTbm(INT_KEY_VALUE);
    }

    /** Designed for use in conjunction with {@link #setupUnchangedTbm()}. */
    private void verifyUnchangedTbm() {
        verifyNoEditForKey(TBM_PRESENT);
    }

    private void setupChangedTbm() {
        setupCachedTbm(INT_KEY_VALUE);
        setupActualTbm(OTHER_INT_KEY_VALUE);
    }

    /** Designed for use in conjunction with {@link #setupChangedTbm()}. */
    private void verifyChangedTbm() {
        verifyEdit(TBM_PRESENT, OTHER_INT_KEY_VALUE);
    }

    private void setupActualCanArchi(ECanArchi canArchi) {
        when(mCompletableArchiMock.getNow()).thenReturn(canArchi);
    }

    private void setupCachedCanArchi(ECanArchi canArchi) {
        when(mPrefsMock.getInt(CAN_ARCHI, PROPERTY_NOT_SUPPORTED_VALUE))
                .thenReturn(canArchi.ordinal());
    }

    private void setupUnchangedCanArchi() {
        setupActualCanArchi(PNET2);
        setupCachedCanArchi(PNET2);
    }

    /** Designed for use in conjunction with {@link #setupUnchangedCanArchi()}. */
    private void verifyUnchangedCanArchi() {
        verifyNoEditForKey(CAN_ARCHI);
    }

    private void setupChangedCanArchi() {
        setupCachedCanArchi(PNET2);
        setupActualCanArchi(ATL_M);
    }

    /** Designed for use in conjunction with {@link #setupChangedCanArchi()}. */
    private void verifyChangedCanArchi() {
        verifyEdit(CAN_ARCHI, ATL_M.ordinal());
    }

    private void setupNotCachedCanArchi() {
        when(mPrefsMock.getInt(CAN_ARCHI, PROPERTY_NOT_SUPPORTED_VALUE))
                .thenReturn(PROPERTY_NOT_SUPPORTED_VALUE);
    }

    private void setupActualLids(LidValue... lids) {
        when(mCarServiceManagerMock.getLidAsList(any(String[].class)))
                .thenReturn(Arrays.asList(lids));
    }

    private void setupCachedLids(LidValue... lids) {
        setupAllKeysMap(namesFromLids(lids));
        for (LidValue lid : lids) {
            Number value = lid.getValue();
            String name = lid.getName();
            switch (lid.getType()) {
                case VAL_FLOAT:
                    when(mPrefsMock.getFloat(name, Float.NaN))
                            .thenReturn(value.floatValue());
                    break;
                case VAL_INT:
                    when(mPrefsMock.getInt(name, PROPERTY_NOT_SUPPORTED_VALUE))
                            .thenReturn(value.intValue());
                    break;
                case VAL_LONG:
                    when(mPrefsMock.getLong(name, PROPERTY_NOT_SUPPORTED_VALUE))
                            .thenReturn(value.longValue());
                    break;
                case VAL_UNDEFINED:
                default:
                    throw new RuntimeException(
                            "setupCachedLids(): wrong LidValue: "
                            + lid.getName()
                            + "#"
                            + lid.getType());
            }
        }
    }

    private void setupNotCachedLids() {
        setupAllKeysMap(new String[] {});
    }

    private void setupUnchangedLids() {
        LidValue[] lids = {mIntLidValueMock, mLongLidValueMock, mFloatLidValueMock};
        setupActualLids(lids);
        setupCachedLids(lids);
    }

    /** Designed for use in conjunction with {@link #setupUnchangedLids()}. */
    public void verifyUnchangedLids() {
        verifyNoEditForKey(mIntLidValueMock.getName());
        verifyNoEditForKey(mLongLidValueMock.getName());
        verifyNoEditForKey(mFloatLidValueMock.getName());
    }

    private void setupChangedLids() {
        setupCachedLids(mIntLidValueMock, mLongLidValueMock, mFloatLidValueMock);
        setupActualLids(mIntLidOtherValueMock, mLongLidOtherValueMock, mFloatLidOtherValueMock);
    }

    /** Designed for use in conjunction with {@link #setupChangedLids()}. */
    public void verifyChangedLids() {
        verifyEdit(mIntLidOtherValueMock.getName(), mIntLidOtherValueMock.getValue().intValue());
        verifyEdit(mLongLidOtherValueMock.getName(), mLongLidOtherValueMock.getValue().longValue());
        verifyEdit(mFloatLidOtherValueMock.getName(),
                mFloatLidOtherValueMock.getValue().floatValue());
    }

    private String[] namesFromLids(LidValue... lids) {
        String[] names = new String[lids.length];
        for (int i = 0; i < lids.length; ++i) {
            names[i] = lids[i].getName();
        }
        return names;
    }

}
