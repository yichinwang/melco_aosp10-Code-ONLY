/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_CAN_ARCH;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE2_MAX_SPEED_THRESHOLD;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE2_MIN_TIME_THRESHOLD;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE4_RESTRICTION_CANCELLATION_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE4_RESTRICTION_MAX_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE5_RESTRICTION_CANCELLATION_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE5_RESTRICTION_MAX_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE6_RESTRICTION_CANCELLATION_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE6_RESTRICTION_MAX_SPEED;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest(VehicleConfigManagerAdapter.class)
public class JudgmentConfigTest {
    private JudgmentConfig mUutJudgmentConfig;
    private JudgmentConfig mUutJudgmentConfigException;

    private final int VALUE_X = 100;
    private final int VALUE_Y = 111;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        setUUTJudgmentConfig();
        setUUTJudgmentConfigWithException();
    }

    private void setUUTJudgmentConfig() {
        IJudgmentConfigProvider judgmentConfigProviderMock = mock(IJudgmentConfigProvider.class);

        when(judgmentConfigProviderMock.getCanArchitecture()).thenReturn(ECanArchitecture.COMMON);
        when(judgmentConfigProviderMock.getGearBoxType()).thenReturn(Const.DEFAULT_GEARBOX);
        when(judgmentConfigProviderMock.getType2MaxSpeed()).thenReturn(VALUE_X);
        when(judgmentConfigProviderMock.getType2MinTimeThreshold()).thenReturn(VALUE_Y);
        when(judgmentConfigProviderMock.getType3MinTimeThreshold()).thenReturn(VALUE_X);
        when(judgmentConfigProviderMock.getType4MaxSpeed()).thenReturn(VALUE_X);
        when(judgmentConfigProviderMock.getType4CancelSpeed()).thenReturn(VALUE_Y);
        when(judgmentConfigProviderMock.getType5MaxSpeed()).thenReturn(VALUE_X);
        when(judgmentConfigProviderMock.getType5CancelSpeed()).thenReturn(VALUE_Y);
        when(judgmentConfigProviderMock.getType6MaxSpeed()).thenReturn(VALUE_X);
        when(judgmentConfigProviderMock.getType6CancelSpeed()).thenReturn(VALUE_Y);
        when(judgmentConfigProviderMock.getType7CancelSpeed()).thenReturn(VALUE_X);
        when(judgmentConfigProviderMock.getType7MaxSpeed()).thenReturn(VALUE_Y);

        mUutJudgmentConfig = JudgmentConfig.constructJudgmentConfig(judgmentConfigProviderMock);
    }

    private void setUUTJudgmentConfigWithException() {
        final IJudgmentConfigProvider judgmentConfigProviderExceptionMock =
                mock(
                        IJudgmentConfigProvider.class,
                        invocation -> {
                            if (!invocation.getMethod().getName().equals("getCanArchitecture")) {
                                throw new VehicleConfigManagerException("TEST");
                            }
                            return null;
                        });

        mUutJudgmentConfigException =
                JudgmentConfig.constructJudgmentConfig(judgmentConfigProviderExceptionMock);
    }

    @Test
    public void expectation_same_CAN_arch_as_in_provider() {
        assertEquals(DEFAULT_CAN_ARCH, mUutJudgmentConfig.getCanArchitecture());
    }

    @Test
    public void expectation_for_gearbox_by_default_on_vehicle_configuration_reading_exception() {
        boolean actualGearbox = mUutJudgmentConfigException.isGearboxAutomatic();

        assertEquals(Const.DEFAULT_GEARBOX, actualGearbox);
    }

    @Test
    public void expectation_same_parameters_as_input_values_in_the_configuration_Type2() {
        int actualX = mUutJudgmentConfig.getJudgmentType2Config().getMaximumSpeedThreshold();
        int actualY = mUutJudgmentConfig.getJudgmentType2Config().getMinTimeThreshold();

        assertEquals(VALUE_X, actualX);
        assertEquals(VALUE_Y, actualY);
    }

    @Test
    public void expectation_of_default_parameters_on_exception_of_reading_the_parameters_Type2() {
        int actualX =
                mUutJudgmentConfigException.getJudgmentType2Config().getMaximumSpeedThreshold();
        int actualY = mUutJudgmentConfigException.getJudgmentType2Config().getMinTimeThreshold();

        assertEquals(DEFAULT_TYPE2_MAX_SPEED_THRESHOLD, actualX);
        assertEquals(DEFAULT_TYPE2_MIN_TIME_THRESHOLD, actualY);
    }

    @Test
    public void expectation_same_parameters_as_input_values_in_the_configuration_Type4() {
        int actualX = mUutJudgmentConfig.getJudgmentType4Config().getRestrictionMaxSpeed();
        int actualY = mUutJudgmentConfig.getJudgmentType4Config().getRestrictionCancellationSpeed();

        assertEquals(VALUE_X, actualX);
        assertEquals(VALUE_Y, actualY);
    }

    @Test
    public void expectation_of_default_parameters_on_exception_of_reading_the_parameters_Type4() {
        int actualX = mUutJudgmentConfigException.getJudgmentType4Config().getRestrictionMaxSpeed();
        int actualY =
                mUutJudgmentConfigException
                        .getJudgmentType4Config()
                        .getRestrictionCancellationSpeed();

        assertEquals(DEFAULT_TYPE4_RESTRICTION_MAX_SPEED, actualX);
        assertEquals(DEFAULT_TYPE4_RESTRICTION_CANCELLATION_SPEED, actualY);
    }

    @Test
    public void expectation_same_parameters_as_input_values_in_the_configuration_Type5() {
        int actualX = mUutJudgmentConfig.getJudgmentType5Config().getRestrictionMaxSpeed();
        int actualY = mUutJudgmentConfig.getJudgmentType5Config().getRestrictionCancellationSpeed();

        assertEquals(VALUE_X, actualX);
        assertEquals(VALUE_Y, actualY);
    }

    @Test
    public void expectation_of_default_parameters_on_exception_of_reading_the_parameters_Type5() {
        int actualX = mUutJudgmentConfigException.getJudgmentType5Config().getRestrictionMaxSpeed();
        int actualY =
                mUutJudgmentConfigException
                        .getJudgmentType5Config()
                        .getRestrictionCancellationSpeed();

        assertEquals(DEFAULT_TYPE5_RESTRICTION_MAX_SPEED, actualX);
        assertEquals(DEFAULT_TYPE5_RESTRICTION_CANCELLATION_SPEED, actualY);
    }

    @Test
    public void expectation_same_parameters_as_input_values_in_the_configuration_Type6() {
        int actualX = mUutJudgmentConfig.getJudgmentType6Config().getRestrictionMaxSpeed();
        int actualY = mUutJudgmentConfig.getJudgmentType6Config().getRestrictionCancellationSpeed();

        assertEquals(VALUE_X, actualX);
        assertEquals(VALUE_Y, actualY);
    }

    @Test
    public void expectation_of_default_parameters_on_exception_of_reading_the_parameters_Type6() {
        int actualX = mUutJudgmentConfigException.getJudgmentType6Config().getRestrictionMaxSpeed();
        int actualY =
                mUutJudgmentConfigException
                        .getJudgmentType6Config()
                        .getRestrictionCancellationSpeed();

        assertEquals(DEFAULT_TYPE6_RESTRICTION_MAX_SPEED, actualX);
        assertEquals(DEFAULT_TYPE6_RESTRICTION_CANCELLATION_SPEED, actualY);
    }

    @Test
    public void expectation_same_parameters_as_input_values_in_the_configuration_Type3() {
        final int minTimeThreshold =
                mUutJudgmentConfig.getJudgmentType3Config().getMinTimeThreshold();
        assertEquals(VALUE_X, minTimeThreshold);
    }

    @Test
    public void expectation_same_parameters_as_input_values_in_the_configuration_Type7() {
        final int restrictionCancellationSpeed =
                mUutJudgmentConfig.getJudgmentType7Config().getRestrictionCancellationSpeed();
        final int restrictionMaxSpeed =
                mUutJudgmentConfig.getJudgmentType7Config().getRestrictionMaxSpeed();

        assertEquals(VALUE_X, restrictionCancellationSpeed);
        assertEquals(VALUE_Y, restrictionMaxSpeed);
    }
}
