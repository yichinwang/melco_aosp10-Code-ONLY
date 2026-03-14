/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType2Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType3Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType4to6Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType7Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType1;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType2;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType3;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType4to6;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType7;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest(JudgmentConfig.class)
public class JudgmentBuilderTest {
    @Mock private JudgmentConfig config;

    private JudgmentBuilder unitUnderTest;

    @Before
    public void initTests() {
        unitUnderTest = new JudgmentBuilder();
        JudgmentType2Config jT2C = new JudgmentType2Config(0, 0);
        when(config.getJudgmentType2Config()).thenReturn(jT2C);

        JudgmentType3Config jT3C = new JudgmentType3Config(0);
        when(config.getJudgmentType3Config()).thenReturn(jT3C);

        JudgmentType4to6Config jT4_6C = new JudgmentType4to6Config(0, 0);
        when(config.getJudgmentType4Config()).thenReturn(jT4_6C);
        when(config.getJudgmentType5Config()).thenReturn(jT4_6C);
        when(config.getJudgmentType6Config()).thenReturn(jT4_6C);

        JudgmentType7Config jT7C = new JudgmentType7Config(0, 0);
        when(config.getJudgmentType7Config()).thenReturn(jT7C);
    }

    @Test
    public void buildTest() {
        // JudgmentConfig config = mock(JudgmentConfig.class);
        // Type1 verification
        List<JudgmentProcessorInterface> retVal = unitUnderTest.build(config);
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type1).getClass(),
                JudgmentProcessorType1.class);
        // Type2 verification
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type2).getClass(),
                JudgmentProcessorType2.class);
        verify(config).getJudgmentType2Config();
        // Type3 verification
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type3).getClass(),
                JudgmentProcessorType3.class);
        verify(config).getJudgmentType3Config();
        // Type4 verification
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type4).getClass(),
                JudgmentProcessorType4to6.class);
        verify(config).getJudgmentType4Config();
        // Type5 verification
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type5).getClass(),
                JudgmentProcessorType4to6.class);
        verify(config).getJudgmentType5Config();
        // Type6 verification
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type6).getClass(),
                JudgmentProcessorType4to6.class);
        verify(config).getJudgmentType6Config();
        // Type7 verification
        assertEquals(
                findJudgmentProcessor(retVal, EJudgmentType.Type7).getClass(),
                JudgmentProcessorType7.class);
        verify(config).getJudgmentType7Config();
    }

    private JudgmentProcessorInterface findJudgmentProcessor(
            List<JudgmentProcessorInterface> list, EJudgmentType type) {
        for (JudgmentProcessorInterface judgmentProcessor : list) {
            if (judgmentProcessor.getJudgmentType() == type) return judgmentProcessor;
        }
        return null;
    }
}
