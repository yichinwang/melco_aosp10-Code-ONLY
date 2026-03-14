/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.CommonJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.PNetJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    CommonJudgmentConfigProvider.class,
    PNetJudgmentConfigProvider.class,
})
public class JudgmentConfigProviderFactoryTest {
    @Mock private VehicleConfigManagerInterface mVehicleConfigManagerMock;

    private final CommonJudgmentConfigProvider mCommonConfigProviderMock =
            mock(CommonJudgmentConfigProvider.class);
    private final PNetJudgmentConfigProvider mPNetConfigProviderMock =
            mock(PNetJudgmentConfigProvider.class);

    private final List<IJudgmentConfigProvider> mJudgmentConfigProviderList =
            Arrays.asList(mCommonConfigProviderMock, mPNetConfigProviderMock);

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        when(mCommonConfigProviderMock.getCanArchitecture()).thenReturn(ECanArchitecture.COMMON);
        when(mPNetConfigProviderMock.getCanArchitecture()).thenReturn(ECanArchitecture.P_NET);
    }

    private IJudgmentConfigProviderFactory getFactoryWithGivenCANArch(
            byte vehicleConfCanArchValue) {
        VehicleConfigManagerInterface vehicleConfigMock = mock(VehicleConfigManagerInterface.class);
        when(vehicleConfigMock.getByte("CAN_ARCHI")).thenReturn(vehicleConfCanArchValue);

        return new JudgmentConfigProviderFactory(vehicleConfigMock, mJudgmentConfigProviderList);
    }

    private IJudgmentConfigProviderFactory getFactoryWithException() {
        VehicleConfigManagerInterface vehicleConfigMock = mock(VehicleConfigManagerInterface.class);
        when(vehicleConfigMock.getByte(anyString()))
                .thenThrow(new VehicleConfigManagerException("TEST"));
        return new JudgmentConfigProviderFactory(vehicleConfigMock, mJudgmentConfigProviderList);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_should_throw_exception_in_case_if_list_contains_null() {
        List<IJudgmentConfigProvider> judgmentConfigProviderList = new ArrayList<>();
        judgmentConfigProviderList.add(null);

        new JudgmentConfigProviderFactory(mVehicleConfigManagerMock, judgmentConfigProviderList);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_should_throw_exception_in_case_if_list_are_empty() {
        new JudgmentConfigProviderFactory(mVehicleConfigManagerMock, new ArrayList<>());
    }

    @Test
    public void should_create_default_object_in_case_of_VehicleConfig_exception() {
        IJudgmentConfigProviderFactory uutFactoryVCProvider = getFactoryWithException();

        IJudgmentConfigProvider actualVCKey = uutFactoryVCProvider.createJudgmentConfigProvider();

        assertTrue(actualVCKey instanceof CommonJudgmentConfigProvider);
    }

    @Test
    public void should_create_JudgmentConfigProvider_for_CAN_arch_Common() {
        IJudgmentConfigProviderFactory uutFactoryVCProvider =
                getFactoryWithGivenCANArch(Byte.MAX_VALUE);

        IJudgmentConfigProvider actual = uutFactoryVCProvider.createJudgmentConfigProvider();

        assertTrue(actual instanceof CommonJudgmentConfigProvider);
    }

    @Test
    public void should_create_JudgmentConfigProvider_for_CAN_arch_PNet() {
        IJudgmentConfigProviderFactory uutFactoryVCProvider =
                getFactoryWithGivenCANArch(Const.CAN_P_NET);

        IJudgmentConfigProvider actual = uutFactoryVCProvider.createJudgmentConfigProvider();

        assertTrue(actual instanceof PNetJudgmentConfigProvider);
    }
}
