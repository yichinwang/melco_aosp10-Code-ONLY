package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DECIMAL_ORDER_OF_MATH_MAGNITUDE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.KILOMETERS_IN_MILE;
import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class JudgmentConfigAbstractProviderTest {
    @Mock private VehicleConfigManagerInterface mVehicleConfigManagerMock;

    private JudgmentConfigAbstractProvider mUutJudgmentConfigAbstractProvider;

    private final byte GIVEN_VALUE = 55;
    private final int GIVEN_VALUE_CONVERTED;

    public JudgmentConfigAbstractProviderTest() {
        GIVEN_VALUE_CONVERTED = convertMphToKphMultipliedByTen(GIVEN_VALUE);
    }

    private int convertMphToKphMultipliedByTen(byte speedInMphBytes) {
        int speedInMph = (int) speedInMphBytes & 0xFF;
        double acc = (double) speedInMph * KILOMETERS_IN_MILE;
        return (int) Math.round(acc * DECIMAL_ORDER_OF_MATH_MAGNITUDE);
    }

    @Before
    public void setUp() {
        mUutJudgmentConfigAbstractProvider =
                new JudgmentConfigAbstractProvider(mVehicleConfigManagerMock) {
                    @Override
                    public ECanArchitecture getCanArchitecture() {
                        return null;
                    }

                    @Override
                    public boolean getGearBoxType() throws VehicleConfigManagerException {
                        return false;
                    }
                };
    }

    @Test
    public void getType2MaxSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("TYPE2_MAX_SPEED_THRESHOLD"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType2MaxSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType2MinTimeThreshold_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("TYPE2_MIN_TIME_THRESHOLD")).thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType2MinTimeThreshold();

        assertEquals((int) GIVEN_VALUE, actual);
    }

    @Test
    public void getType3MinTimeThreshold_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE3_THRESHOLD_C"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType3MinTimeThreshold();

        assertEquals((int) GIVEN_VALUE, actual);
    }

    @Test
    public void getType4MaxSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE4_THRESHOLD_X"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType4MaxSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType4CancelSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE4_THRESHOLD_Y"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType4CancelSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType5MaxSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE5_THRESHOLD_X"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType5MaxSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType5CancelSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE5_THRESHOLD_Y"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType5CancelSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType6MaxSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE6_THRESHOLD_X"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType6MaxSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType6CancelSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE6_THRESHOLD_Y"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType6CancelSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType7MaxSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE7_THRESHOLD_F"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType7MaxSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }

    @Test
    public void getType7CancelSpeed_verification_of_return_value() {
        when(mVehicleConfigManagerMock.getByte("DDCONTROL_TYPE7_THRESHOLD_G"))
                .thenReturn(GIVEN_VALUE);

        int actual = mUutJudgmentConfigAbstractProvider.getType7CancelSpeed();

        assertEquals(GIVEN_VALUE_CONVERTED, actual);
    }
}
