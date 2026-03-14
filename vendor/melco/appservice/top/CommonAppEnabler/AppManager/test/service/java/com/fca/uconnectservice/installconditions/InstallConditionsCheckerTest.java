/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashSet;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
    "com.fca.uconnectservice.installconditions.InstallConditionsChecker",
    "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager",
    "com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager",
    "com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue",
    "com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue$Type",
    "com.fca.uconnectservice.installconditions.Condition*",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@SuppressStaticInitializationFor({
    "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class InstallConditionsCheckerTest {

    private Set<Number> mAcceptableValues = new HashSet<>();

    private VarianInfoManager mVarianInfoManagerMock = null;
    private FcaCarServiceManager mFcaCarServiceManagerMock = null;
    private LidValue mLidValueMock = null;

    private static final String TBM_PRESENT = "TBM_PRESENT";
    private static final String TBM_NOT_PRESENT = "TBM_NOT_PRESENT";

    private static final float FLOAT_VALUE = 3.33F;
    private static final float FLOAT_VALUE_HIGH_FRACTION = 3.77F;
    private static final float FLOAT_VALUE_NO_FRACTION = 3.00F;
    private static final int LONG_VALUE_1 = 1;
    private static final int LONG_VALUE_2 = 2;
    private static final int LONG_VALUE_3 = 3;

    @Before
    public void setup() throws Exception {
        mVarianInfoManagerMock = mock(VarianInfoManager.class);
        mFcaCarServiceManagerMock = mock(FcaCarServiceManager.class);
        mLidValueMock = mock(LidValue.class);

        mockStatic(VarianInfoManager.class);
        mockStatic(MLog.class);

        when(VarianInfoManager.getInstance()).thenReturn(mVarianInfoManagerMock);
        whenNew(FcaCarServiceManager.class).withNoArguments().thenReturn(mFcaCarServiceManagerMock);
    }

    private Set<Condition> buildConditionsSet(String name, Condition.EType type, boolean isInverted,
            Set<Number> acceptableValue) {
        return new HashSet<Condition>() {{
            add(buildCondition(name, type, isInverted, acceptableValue));
        }};
    }

    private Condition buildCondition(String name, Condition.EType type, boolean isInverted,
            Set<Number> acceptableValue) {
        Condition conditionMock = mock(Condition.class);

        when(conditionMock.getName()).thenReturn(name);
        when(conditionMock.getType()).thenReturn(type);
        when(conditionMock.isInverted()).thenReturn(isInverted);
        when(conditionMock.getAcceptableValues()).thenReturn(acceptableValue);

        return conditionMock;
    }

    private void initEnvCheck(LidValue.Type lidValueType, Number lidValue,
            LidValue getLidReturn) throws Exception {
        when(mFcaCarServiceManagerMock.getLid(anyString())).thenReturn(getLidReturn);
        when(mLidValueMock.getType()).thenReturn(lidValueType);
        when(mLidValueMock.getValue()).thenReturn(lidValue);
    }

    private void verifyCheck(Set<Condition> conditions, boolean checkReturn,
            boolean isTbmRequiredReturn, int numInvokeGetLid, int numInvokeGetTBMPresent,
            int numIvokeGetValue) throws Exception {
        assertEquals(InstallConditionsChecker.check(conditions), checkReturn);
        assertEquals(InstallConditionsChecker.isTbmRequiredForProcessedConditions(),
                isTbmRequiredReturn);
        verify(mFcaCarServiceManagerMock, times(numInvokeGetLid)).getLid(anyString());
        verify(mVarianInfoManagerMock, times(numInvokeGetTBMPresent)).getTBMPresent();
        verify(mLidValueMock, times(numIvokeGetValue)).getValue();
        mAcceptableValues.clear();
    }

    @Test
    public void REF_27108_UT_001_check_tbm_present() throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_1));

        when(mVarianInfoManagerMock.getTBMPresent()).thenReturn(LONG_VALUE_1);

        verifyCheck(buildConditionsSet(TBM_PRESENT, Condition.EType.LONG, false, mAcceptableValues),
                true, true, 0, 1, 0);
    }

    @Test
    public void REF_27108_UT_002_check_tbm_present_bad_condition() throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_2));

        when(mVarianInfoManagerMock.getTBMPresent()).thenReturn(LONG_VALUE_3);

        verifyCheck(buildConditionsSet(TBM_PRESENT, Condition.EType.LONG, false, mAcceptableValues),
                false, false, 0, 1, 0);
    }

    @Test
    public void REF_27108_UT_003_check_tbm_not_present_int_inverted() throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_1));
        mAcceptableValues.add(new Integer(LONG_VALUE_3));

        initEnvCheck(LidValue.Type.VAL_INT, LONG_VALUE_2, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, true,
                mAcceptableValues), true, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_004_check_tbm_not_present_not_iverted_long() throws Exception {
        mAcceptableValues.add(new Long(LONG_VALUE_3));

        initEnvCheck(LidValue.Type.VAL_LONG, LONG_VALUE_3, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), true, false, 1, 0, 1);
    }

    @Test
    public void REF_27108_UT_005_check_tbm_not_present_not_iverted_float() throws Exception {
        mAcceptableValues.add(FLOAT_VALUE);
        initEnvCheck(LidValue.Type.VAL_FLOAT, FLOAT_VALUE, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.FLOAT, false,
                mAcceptableValues), true, false, 1, 0, 1);
    }

    @Test
    public void REF_27108_UT_006_check_tbm_not_present_not_iverted_float_lid_int_data_type()
            throws Exception {
        mAcceptableValues.add(FLOAT_VALUE);
        mAcceptableValues.add(FLOAT_VALUE_NO_FRACTION);
        mAcceptableValues.add(FLOAT_VALUE_HIGH_FRACTION);

        initEnvCheck(LidValue.Type.VAL_INT, LONG_VALUE_3, mLidValueMock);

        // check that first Acceptable Value is accepted
        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.FLOAT, false,
                mAcceptableValues), true, false, 1, 0, 1);
    }

    @Test
    public void REF_27108_UT_007_check_tbm_not_present_not_iverted_float_nf_lid_int_data_type()
            throws Exception {
        mAcceptableValues.add(FLOAT_VALUE_NO_FRACTION);

        initEnvCheck(LidValue.Type.VAL_INT, LONG_VALUE_3, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.FLOAT, false,
                mAcceptableValues), true, false, 1, 0, 1);
    }

    @Test
    public void REF_27108_UT_008_check_tbm_not_present_not_iverted_float_hf_lid_int_data_type()
            throws Exception {
        mAcceptableValues.add(FLOAT_VALUE_HIGH_FRACTION);

        initEnvCheck(LidValue.Type.VAL_INT, LONG_VALUE_3, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.FLOAT, false,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_009_check_tbm_not_present_not_iverted_float_lid_float_nf_data_type()
            throws Exception {
        mAcceptableValues.add(FLOAT_VALUE);

        initEnvCheck(LidValue.Type.VAL_FLOAT, FLOAT_VALUE_NO_FRACTION, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.FLOAT, false,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_010_check_tbm_not_present_not_iverted_float_lid_float_hf_data_type()
            throws Exception {
        mAcceptableValues.add(FLOAT_VALUE);

        initEnvCheck(LidValue.Type.VAL_FLOAT, FLOAT_VALUE_HIGH_FRACTION, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.FLOAT, false,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_011_check_tbm_not_present_not_iverted_int_lid_float_data_type()
            throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_3));

        initEnvCheck(LidValue.Type.VAL_FLOAT, FLOAT_VALUE, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_012_check_tbm_not_present_not_iverted_int_lid_float_nf_data_type()
            throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_3));

        initEnvCheck(LidValue.Type.VAL_FLOAT, FLOAT_VALUE_NO_FRACTION, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), true, false, 1, 0, 1);
    }

    @Test
    public void REF_27108_UT_013_check_tbm_not_present_not_iverted_int_lid_float_hf_data_type()
            throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_3));

        initEnvCheck(LidValue.Type.VAL_FLOAT, FLOAT_VALUE_HIGH_FRACTION, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_014_check_tbm_not_present_not_iverted_long_bad_current_data_type()
            throws Exception {
        mAcceptableValues.add(new Long(LONG_VALUE_3));
        initEnvCheck(LidValue.Type.VAL_FLOAT, LONG_VALUE_3, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), true, false, 1, 0, 1);
    }

    @Test
    public void REF_27108_UT_015_check_tbm_not_present_long_inverted_lid_condtion_false()
            throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_3));
        initEnvCheck(LidValue.Type.VAL_INT, LONG_VALUE_3, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, true,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_016_check_tbm_not_present_long_not_inverted_lid_condtion_false()
            throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_3));
        initEnvCheck(LidValue.Type.VAL_INT, LONG_VALUE_1, mLidValueMock);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), false, false, 1, 0, 2);
    }

    @Test
    public void REF_27108_UT_017_check_tbm_not_present_lid_value_null() throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_2));
        initEnvCheck(LidValue.Type.VAL_LONG, LONG_VALUE_2, null);

        verifyCheck(buildConditionsSet(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                mAcceptableValues), false, false, 1, 0, 0);
    }

    @Test
    public void REF_27108_UT_018_first_call_is_tbm_required_for_processed_conditions()
            throws Exception {
        Whitebox.setInternalState(InstallConditionsChecker.class, "mIsTbmRequired",
                new ThreadLocal<>());
        assertEquals(InstallConditionsChecker.isTbmRequiredForProcessedConditions(), false);
    }

    @Test
    public void REF_27108_UT_019_check_not_single_set() throws Exception {
        mAcceptableValues.add(new Integer(LONG_VALUE_1));
        Set<Condition> conditions =
                buildConditionsSet(TBM_PRESENT, Condition.EType.LONG, false, mAcceptableValues);
        when(mVarianInfoManagerMock.getTBMPresent()).thenReturn(LONG_VALUE_1);

        conditions.add(buildCondition(TBM_NOT_PRESENT, Condition.EType.LONG, false,
                new HashSet<Number>(){{ add(LONG_VALUE_1); }}));

        initEnvCheck(LidValue.Type.VAL_LONG, LONG_VALUE_1, mLidValueMock);

        verifyCheck(conditions, true, true, 1, 1, 1);
    }

    @Test
    public void REF_27108_UT_020_create_object() throws Exception {
        // for coverage line - class InstallConditionsChecker
        assertNotNull(new InstallConditionsChecker());
    }

}
