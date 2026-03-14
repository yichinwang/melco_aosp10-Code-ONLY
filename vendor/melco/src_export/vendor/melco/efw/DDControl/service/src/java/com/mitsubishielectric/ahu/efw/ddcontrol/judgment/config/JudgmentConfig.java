/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.GEAR_BOX_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_TYPE_2_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_TYPE_3_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_TYPE_4_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_TYPE_5_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_TYPE_6_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_TYPE_7_CONFIG_READ_FAILED;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * JudgmentConfig.
 *
 * <p>Java class which provides access to judgment configuration data through
 * VehicleConfigManagerAdapter
 *
 * @author Oleksii Pavlov
 */
public final class JudgmentConfig {
    private final ECanArchitecture mCanArchitecture;
    private final IJudgmentConfigProvider mJudgmentConfigProvider;
    private boolean mIsGearboxAutomatic;
    private int mType2MaxSpeedThreshold;
    private int mType2MinTimeThreshold;
    private int mType3MinTimeThreshold;
    private int mType4RestrictionCancellationSpeed;
    private int mType4RestrictionMaxSpeed;
    private int mType5RestrictionCancellationSpeed;
    private int mType5RestrictionMaxSpeed;
    private int mType6RestrictionCancellationSpeed;
    private int mType6RestrictionMaxSpeed;
    private int mType7RestrictionCancellationSpeed;
    private int mType7RestrictionMaxSpeed;

    public ECanArchitecture getCanArchitecture() {
        return mCanArchitecture;
    }

    public boolean isGearboxAutomatic() {
        return mIsGearboxAutomatic;
    }

    public JudgmentType2Config getJudgmentType2Config() {
        return new JudgmentType2Config(mType2MaxSpeedThreshold, mType2MinTimeThreshold);
    }

    public JudgmentType3Config getJudgmentType3Config() {
        return new JudgmentType3Config(mType3MinTimeThreshold);
    }

    public JudgmentType4to6Config getJudgmentType4Config() {
        return new JudgmentType4to6Config(
                mType4RestrictionCancellationSpeed, mType4RestrictionMaxSpeed);
    }

    public JudgmentType4to6Config getJudgmentType5Config() {
        return new JudgmentType4to6Config(
                mType5RestrictionCancellationSpeed, mType5RestrictionMaxSpeed);
    }

    public JudgmentType4to6Config getJudgmentType6Config() {
        return new JudgmentType4to6Config(
                mType6RestrictionCancellationSpeed, mType6RestrictionMaxSpeed);
    }

    public JudgmentType7Config getJudgmentType7Config() {
        return new JudgmentType7Config(
                mType7RestrictionCancellationSpeed, mType7RestrictionMaxSpeed);
    }

    private JudgmentConfig(IJudgmentConfigProvider judgmentConfigProvider) {
        mJudgmentConfigProvider =
                Objects.requireNonNull(
                        judgmentConfigProvider,
                        "DDC. JudgmentConfig(): IJudgmentConfigProvider is NULL.");

        mCanArchitecture = judgmentConfigProvider.getCanArchitecture();

        setGearboxClass();
        setType2Data();
        setType3Data();
        setType4Data();
        setType5Data();
        setType6Data();
        setType7Data();
    }

    public static JudgmentConfig constructJudgmentConfig(
            IJudgmentConfigProvider judgmentConfigProvider) {
        return new JudgmentConfig(judgmentConfigProvider);
    }

    private void setGearboxClass() {
        try {
            mIsGearboxAutomatic = mJudgmentConfigProvider.getGearBoxType();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, GEAR_BOX_CONFIG_READ_FAILED, e.toString());
            mIsGearboxAutomatic = Const.DEFAULT_GEARBOX;
        }
    }

    private void setType2Data() {
        try {
            mType2MaxSpeedThreshold = mJudgmentConfigProvider.getType2MaxSpeed();
            mType2MinTimeThreshold = mJudgmentConfigProvider.getType2MinTimeThreshold();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, JUDGMENT_TYPE_2_CONFIG_READ_FAILED, e.toString());
            mType2MaxSpeedThreshold = Const.DEFAULT_TYPE2_MAX_SPEED_THRESHOLD;
            mType2MinTimeThreshold = Const.DEFAULT_TYPE2_MIN_TIME_THRESHOLD;
        }
    }

    private void setType3Data() {
        try {
            mType3MinTimeThreshold = mJudgmentConfigProvider.getType3MinTimeThreshold();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, JUDGMENT_TYPE_3_CONFIG_READ_FAILED, e.toString());
            mType2MinTimeThreshold = Const.DEFAULT_TYPE3_MIN_TIME_THRESHOLD;
        }
    }

    private void setType4Data() {
        try {
            mType4RestrictionCancellationSpeed = mJudgmentConfigProvider.getType4CancelSpeed();
            mType4RestrictionMaxSpeed = mJudgmentConfigProvider.getType4MaxSpeed();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, JUDGMENT_TYPE_4_CONFIG_READ_FAILED, e.toString());
            mType4RestrictionCancellationSpeed = Const.DEFAULT_TYPE4_RESTRICTION_CANCELLATION_SPEED;
            mType4RestrictionMaxSpeed = Const.DEFAULT_TYPE4_RESTRICTION_MAX_SPEED;
        }
    }

    private void setType5Data() {
        try {
            mType5RestrictionCancellationSpeed = mJudgmentConfigProvider.getType5CancelSpeed();
            mType5RestrictionMaxSpeed = mJudgmentConfigProvider.getType5MaxSpeed();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, JUDGMENT_TYPE_5_CONFIG_READ_FAILED, e.toString());
            mType5RestrictionCancellationSpeed = Const.DEFAULT_TYPE5_RESTRICTION_CANCELLATION_SPEED;
            mType5RestrictionMaxSpeed = Const.DEFAULT_TYPE5_RESTRICTION_MAX_SPEED;
        }
    }

    private void setType6Data() {
        try {
            mType6RestrictionCancellationSpeed = mJudgmentConfigProvider.getType6CancelSpeed();
            mType6RestrictionMaxSpeed = mJudgmentConfigProvider.getType6MaxSpeed();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, JUDGMENT_TYPE_6_CONFIG_READ_FAILED, e.toString());
            mType6RestrictionCancellationSpeed = Const.DEFAULT_TYPE6_RESTRICTION_CANCELLATION_SPEED;
            mType6RestrictionMaxSpeed = Const.DEFAULT_TYPE6_RESTRICTION_MAX_SPEED;
        }
    }

    private void setType7Data() {
        try {
            mType7RestrictionCancellationSpeed = mJudgmentConfigProvider.getType7CancelSpeed();
            mType7RestrictionMaxSpeed = mJudgmentConfigProvider.getType7MaxSpeed();
        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, JUDGMENT_TYPE_7_CONFIG_READ_FAILED, e.toString());
            mType7RestrictionCancellationSpeed = Const.DEFAULT_TYPE7_RESTRICTION_CANCELLATION_SPEED;
            mType7RestrictionMaxSpeed = Const.DEFAULT_TYPE7_RESTRICTION_MAX_SPEED;
        }
    }
}
