/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.genresolver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver.IGenSwitchCallback;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicReference;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, DynamicGenResolver.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class DynamicGenResolverTest {

    private static final EGeneration DEF_GEN = EGeneration.GEN4;

    @Mock private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;
    @Mock private IGenSwitchCallback mIGenSwitchCallbackMock;
    @Mock private CompletableResponse<ECanArchi> mCompletableResponseECanArchiMock;
    @Mock private CompletableResponse<EVehicleLine> mCompletableResponseEVehicleLineMock;

    @Captor ArgumentCaptor<String> mLogCaptor;

    private CompletableResponse.IPostponedResult<EVehicleLine> mVehicleLinePostponedCb;
    private CompletableResponse.IPostponedResult<ECanArchi> mCanArchiPostponedCb;

    private void setupCanArch(ECanArchi canArch) {
        when(mCompletableResponseECanArchiMock.getNow()).thenReturn(canArch);
    }

    private void setupVehLine(EVehicleLine vehLine) {
        when(mCompletableResponseEVehicleLineMock.getNow()).thenReturn(vehLine);
    }

    private void setupPostponedCanArch(ECanArchi canArch) {
        setupCanArch(null);
        doAnswer(invocation -> {
            mCanArchiPostponedCb = invocation.getArgument(0);
            setupCanArch(canArch);
            mCanArchiPostponedCb.receive(canArch);
            return null;
        }).when(mCompletableResponseECanArchiMock).getPostponed(any());
    }

    private void setupPostponedVehLine(EVehicleLine vehLine) {
        setupVehLine(null);
        doAnswer(invocation -> {
            mVehicleLinePostponedCb = invocation.getArgument(0);
            setupVehLine(vehLine);
            mVehicleLinePostponedCb.receive(vehLine);
            return null;
        }).when(mCompletableResponseEVehicleLineMock).getPostponed(any());
    }

    private void setupNotificationCanArch(ECanArchi canArch) {
        setupCanArch(canArch);
        mCanArchiPostponedCb.receive(canArch);
    }

    private void setupNotificationVehLine(EVehicleLine vehLine) {
        setupVehLine(vehLine);
        mVehicleLinePostponedCb.receive(vehLine);
    }

    private void verifyRequestPostponedCanArch(int times) {
        verify(mCompletableResponseECanArchiMock, times(times)).getPostponed(any());
    }

    private void verifyRequestPostponedVehLine(int times) {
        verify(mCompletableResponseEVehicleLineMock, times(times)).getPostponed(any());
    }

    private void verifyCachedGenNotNull(DynamicGenResolver obj) {
        AtomicReference<EGeneration> actual = Whitebox.getInternalState(obj, "mGen");
        assertNotNull(actual.get());
    }

    private void verifyCachedGen(DynamicGenResolver obj, EGeneration expected) {
        AtomicReference<EGeneration> actual = Whitebox.getInternalState(obj, "mGen");
        assertEquals(expected, actual.get());
    }

    private void verifyOnGenSwitch(EGeneration expected, int times) {
        verifyStatic(MLog.class, atLeast(times));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_DYNAMIC_GEN_SWITCHING_NOTIFICATION));
        verify(mIGenSwitchCallbackMock, times(times))
                .onGenSwitch(expected == null ? any() : expected);
    }

    private void verifyLogGenResolverSettings(ECanArchi canArch, EVehicleLine vehLine,
            EGeneration gen) {

        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_DYNAMIC_GEN_RESOLVER_SETTINGS),
                mLogCaptor.capture());

        String log = mLogCaptor.getValue();
        assertTrue(log.contains(canArch.name()));
        assertTrue(log.contains(vehLine.name()));
        assertTrue(log.contains(String.valueOf(gen)));
    }

    private void verifyLogGenResolverResult(EGeneration gen) {
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_DYNAMIC_GEN_RESOLVER_RESULT),
                eq(String.valueOf(gen)));
    }

    private void verifyLogProxiKeysInvalid() {
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_DYNAMIC_GEN_PROXI_KEYS_INVALID));
    }

    private void verifyLogGenIsAlreadyKnown() {
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_DYNAMIC_GEN_IS_ALREADY_KNOWN));
    }

    @Before
    public void before() throws Exception {
        MockitoAnnotations.openMocks(this);

        mockStatic(MLog.class);

        when(mVehicleConfigManagerAdapterMock.getCanArchi())
                .thenReturn(mCompletableResponseECanArchiMock);
        when(mVehicleConfigManagerAdapterMock.getVehicleLine())
                .thenReturn(mCompletableResponseEVehicleLineMock);
    }

    @Test
    public void REF_28978_UT_001_constructor() throws Exception {
        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        assertNotNull(genResolver);
    }

    @Test
    public void REF_28978_UT_002_initialize_canArchNull_vehLineNull() throws Exception {
        setupCanArch(null);
        setupVehLine(null);

        new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyRequestPostponedCanArch(1);
        verifyRequestPostponedVehLine(1);
    }

    @Test
    public void REF_28978_UT_003_initialize_canArchNull_vehLineNotNull() throws Exception {
        setupCanArch(null);
        setupVehLine(EVehicleLine.DT25);

        new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyRequestPostponedCanArch(1);
        verifyRequestPostponedVehLine(0);
    }

    @Test
    public void REF_28978_UT_004_initialize_canArchNotNull_vehLineNull() throws Exception {
        setupCanArch(ECanArchi.ATL_H);
        setupVehLine(null);

        new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyRequestPostponedCanArch(0);
        verifyRequestPostponedVehLine(1);
    }

    @Test
    public void REF_28978_UT_005_initialize_canArchNotNull_vehLineNotNull() throws Exception {
        setupCanArch(ECanArchi.ATL_H);
        setupVehLine(EVehicleLine.DT25);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyRequestPostponedCanArch(0);
        verifyRequestPostponedVehLine(0);
        verifyCachedGenNotNull(genResolver);
    }

    @Test
    public void REF_28978_UT_006_resolveGeneration_GEN5() throws Exception {
        ECanArchi providedCanArch = ECanArchi.ATL_H;
        EVehicleLine providedVehLine = EVehicleLine.DT25;
        EGeneration expectedGen = EGeneration.GEN5;

        setupCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyCachedGen(genResolver, expectedGen);
        verifyLogGenResolverSettings(providedCanArch, providedVehLine, expectedGen);
    }

    @Test
    public void REF_28978_UT_007_resolveGeneration_GEN4() throws Exception {
        ECanArchi providedCanArch = ECanArchi.PNET2;
        EVehicleLine providedVehLine = EVehicleLine.DT23;
        EGeneration expectedGen = EGeneration.GEN4;

        setupCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyCachedGen(genResolver, expectedGen);
        verifyLogGenResolverSettings(providedCanArch, providedVehLine, expectedGen);
    }

    @Test
    public void REF_28978_UT_008_resolveGeneration_GEN4_ATLH() throws Exception {
        ECanArchi providedCanArch = ECanArchi.ATL_H;
        EVehicleLine providedVehLine = EVehicleLine.DT23;
        EGeneration expectedGen = EGeneration.GEN4;

        setupCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        verifyCachedGen(genResolver, expectedGen);
        verifyLogGenResolverSettings(providedCanArch, providedVehLine, expectedGen);
    }

    @Test
    public void REF_28978_UT_009_getGeneration_GEN5() throws Exception {
        ECanArchi providedCanArch = ECanArchi.ATL_H;
        EVehicleLine providedVehLine = EVehicleLine.DT25;
        EGeneration expectedGen = EGeneration.GEN5;

        setupCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyLogGenResolverResult(expectedGen);
    }

    @Test
    public void REF_28978_UT_010_getGeneration_GEN4() throws Exception {
        ECanArchi providedCanArch = ECanArchi.PNET2;
        EVehicleLine providedVehLine = EVehicleLine.DT23;
        EGeneration expectedGen = EGeneration.GEN4;

        setupCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyLogGenResolverResult(expectedGen);
    }

    @Test
    public void REF_28978_UT_011_getGeneration_cacheNull() throws Exception {
        ECanArchi providedCanArch = null;
        EVehicleLine providedVehLine = null;
        EGeneration expectedGen = DEF_GEN;

        setupCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyLogGenResolverResult(expectedGen);
    }

    @Test
    public void REF_28978_UT_012_processProxiKeys_canArchNull() throws Exception {
        ECanArchi providedCanArch = null;
        EVehicleLine providedVehLine = EVehicleLine.DT25;
        EGeneration expectedGen = DEF_GEN;

        setupPostponedCanArch(providedCanArch);
        setupVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyCachedGen(genResolver, null);
        verifyLogProxiKeysInvalid();
        verifyOnGenSwitch(null, 0);
    }

    @Test
    public void REF_28978_UT_013_processProxiKeys_vehLineNull() throws Exception {
        ECanArchi providedCanArch = ECanArchi.ATL_H;
        EVehicleLine providedVehLine = null;
        EGeneration expectedGen = DEF_GEN;

        setupCanArch(providedCanArch);
        setupPostponedVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyCachedGen(genResolver, null);
        verifyLogProxiKeysInvalid();
        verifyOnGenSwitch(null, 0);
    }

    @Test
    public void REF_28978_UT_014_processProxiKeys_nullToGen4() throws Exception {
        ECanArchi providedCanArch = ECanArchi.PNET2;
        EVehicleLine providedVehLine = EVehicleLine.DT23;
        EGeneration expectedGen = EGeneration.GEN4;

        setupPostponedCanArch(providedCanArch);
        setupPostponedVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyCachedGen(genResolver, expectedGen);
        // should be invoked once when only can archi or veh line is received
        verifyLogProxiKeysInvalid();
        verifyLogGenIsAlreadyKnown();
        verifyOnGenSwitch(null, 0);
    }

    @Test
    public void REF_28978_UT_015_processProxiKeys_nullToGen5() throws Exception {
        ECanArchi providedCanArch = ECanArchi.ATL_H;
        EVehicleLine providedVehLine = EVehicleLine.DT25;
        EGeneration expectedGen = EGeneration.GEN5;

        setupPostponedCanArch(providedCanArch);
        setupPostponedVehLine(providedVehLine);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(expectedGen, actualGen);
        verifyCachedGen(genResolver, expectedGen);
        // should be invoked once when only can archi or veh line is received
        verifyLogProxiKeysInvalid();
        verifyOnGenSwitch(EGeneration.GEN5, 1);
    }

    @Test
    public void REF_28978_UT_016_processProxiKeys_Gen4ToGen5() throws Exception {
        setupPostponedCanArch(ECanArchi.PNET2);
        setupPostponedVehLine(EVehicleLine.DT23);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(EGeneration.GEN4, actualGen);
        verifyCachedGen(genResolver, EGeneration.GEN4);

        setupNotificationCanArch(ECanArchi.ATL_H);
        setupNotificationVehLine(EVehicleLine.DT25);

        actualGen = genResolver.getGeneration();

        assertEquals(EGeneration.GEN5, actualGen);
        verifyCachedGen(genResolver, EGeneration.GEN5);
        verifyOnGenSwitch(EGeneration.GEN5, 1);
    }

    @Test
    public void REF_28978_UT_017_processProxiKeys_Gen5ToGen4() throws Exception {
        setupPostponedCanArch(ECanArchi.ATL_H);
        setupPostponedVehLine(EVehicleLine.DT25);

        DynamicGenResolver genResolver =
                new DynamicGenResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);
        EGeneration actualGen = genResolver.getGeneration();

        assertEquals(EGeneration.GEN5, actualGen);
        verifyCachedGen(genResolver, EGeneration.GEN5);

        setupNotificationCanArch(ECanArchi.PNET2);
        setupNotificationVehLine(EVehicleLine.DT23);

        actualGen = genResolver.getGeneration();

        assertEquals(EGeneration.GEN4, actualGen);
        verifyCachedGen(genResolver, EGeneration.GEN4);
        verifyOnGenSwitch(EGeneration.GEN4, 1);
    }
}
