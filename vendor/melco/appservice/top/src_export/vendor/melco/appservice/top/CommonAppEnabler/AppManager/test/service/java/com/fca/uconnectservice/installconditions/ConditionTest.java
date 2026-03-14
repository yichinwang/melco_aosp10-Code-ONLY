/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

import com.fca.uconnectservice.installconditions.Condition;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashSet;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
    "com.fca.uconnectservice.installconditions.Condition",
    "com.fca.uconnectservice.installconditions.Condition$Builder"})
public class ConditionTest {

    private Condition.Builder mConditionBuilder = null;
    private Condition mCondition;

    private static final String NAME = "name";

    Set<Number> mAcceptableValues = new HashSet<>();

    @Before
    public void setup() throws Exception {
        initEnvCheck();
    }

    private void initEnvCheck() {
        mConditionBuilder = Condition.newBuilder();
        mConditionBuilder.addAcceptableValue(1);
        mAcceptableValues.add(1);
        mConditionBuilder.setInverted(false);
        mConditionBuilder.setType(Condition.EType.LONG);
        mCondition = mConditionBuilder.setName(NAME).build();
    }

    @Test
    public void REF_27108_UT_001_set_condition() throws Exception {
        initEnvCheck();
    }

    @Test
    public void REF_27108_UT_002_get_condition() throws Exception {
        assertEquals(mCondition.getName(), NAME);
        assertEquals(mCondition.getType(), Condition.EType.LONG);
        assertEquals(mCondition.getAcceptableValues(), mAcceptableValues);
        assertEquals(mCondition.isInverted(), false);
        assertEquals(mCondition.hashCode(), NAME.hashCode());
    }

    @Test
    public void REF_27108_UT_003_equals() {
        assertEquals(mCondition.equals(mCondition), true);
    }

    @Test
    public void REF_27108_UT_004_not_equals() {
        assertEquals(mCondition.equals(new String()), false);
    }

    @Test
    public void REF_27108_UT_005_not_equals_other_null() {
        assertEquals(mCondition.equals(null), false);
    }

    @Test
    public void REF_27108_UT_006_equals_other_condition() {
        Condition someCondition = mConditionBuilder.setName("other name").build();
        assertEquals(mCondition.equals(someCondition), false);
    }

    @Test
    public void REF_27108_UT_007_hash_code() {
        assertEquals(mCondition.hashCode(), NAME.hashCode());
    }
}
