/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType1;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType2;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType3;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType4to6;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType7;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import java.util.ArrayList;
import java.util.List;

public class JudgmentBuilder {
    public List<JudgmentProcessorInterface> build(JudgmentConfig config) {
        List<JudgmentProcessorInterface> result = new ArrayList<>();
        // Type 1 -> no config. performs judgment depending on Parking state
        result.add(new JudgmentProcessorType1());
        // Type 2 -> based on Parking state and speed lower than configured for configured amount of
        // time
        result.add(new JudgmentProcessorType2(config.getJudgmentType2Config()));
        // Type 3 -> Restrict when speed > 0, cancel restriction when speed = 0 for time from
        // VehicleConfig
        result.add(new JudgmentProcessorType3(config.getJudgmentType3Config()));
        // Type 4 -> Speed Hysteresis: restrict when above X, cancel restriction when below Y
        result.add(
                new JudgmentProcessorType4to6(
                        EJudgmentType.Type4, config.getJudgmentType4Config()));
        // Type 5 -> Speed Hysteresis: restrict when above X, cancel restriction when below Y
        result.add(
                new JudgmentProcessorType4to6(
                        EJudgmentType.Type5, config.getJudgmentType5Config()));
        // Type 6 -> Speed Hysteresis: restrict when above X, cancel restriction when below Y
        result.add(
                new JudgmentProcessorType4to6(
                        EJudgmentType.Type6, config.getJudgmentType6Config()));
        // Type 7 -> Speed Hysteresis: restrict when above X, cancel restriction when below Y,
        // but always cancel restriction on parking state
        result.add(new JudgmentProcessorType7(config.getJudgmentType7Config()));
        return result;
    }
}
