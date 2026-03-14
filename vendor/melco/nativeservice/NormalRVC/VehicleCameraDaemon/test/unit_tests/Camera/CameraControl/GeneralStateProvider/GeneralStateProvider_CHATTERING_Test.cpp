/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_CHATTERING_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        EXPECT_TRUE(mReverseActor.enable());  // INITIAL +REVERSE -> REV_PENDING_CI_CAMSYS
        EXPECT_TRUE(mCamIgnActor.enable());  // REV_PENDING_CI_CAMSYS +CAM_IGN -> REV_PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
        EXPECT_CALL(*mMockCameraControl, activate());
        EXPECT_CALL(*mMockCameraControl, start());
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraUpdate));
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
        EXPECT_TRUE(mCamSysActor.enable());  // REV_PENDING_CAMSYS +CAM_SYS -> REVERSE

        EXPECT_CALL(*mMockCameraModeContext, onChatteringActivated());
        EXPECT_TRUE(mChatteringActor.enable());  // REVERSE +CHATTERING -> CHATTERING
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_CHATTERING_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_CHATTERING_Test, enable_DIAG_on_CHATTERING)
{
    // CHATTERING +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_ENG_on_CHATTERING)
{
    // CHATTERING +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_REVERSE_on_CHATTERING)
{
    // CHATTERING +REVERSE -> REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onChatteringRejected());
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));

    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_MANUAL_on_CHATTERING)
{
    // CHATTERING +MANUAL -> CHATTERING
    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_CHATTERING_on_CHATTERING)
{
    // CHATTERING +CHATTERING -> CHATTERING
    EXPECT_TRUE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_CAM_IGN_on_CHATTERING)
{
    // CHATTERING +CAM_IGN -> CHATTERING
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_CAM_SYS_on_CHATTERING)
{
    // CHATTERING +CAM_SYS -> CHATTERING
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_BED_EXT_on_CHATTERING)
{
    // CHATTERING +BED_EXT -> BEDEXT
    EXPECT_CALL(*mMockCameraControl, stop());
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_SUSPEND_on_CHATTERING)
{
    // CHATTERING +SUSPEND -> CHATTERING_AND_OPTIONAL
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl, stop());
    }
    else {
        EXPECT_CALL(*mMockCameraControl, pauseFrame());
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }

    EXPECT_TRUE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, enable_SHIFT_on_CHATTERING)
{
    // CHATTERING +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_CHATTERING_Test, disable_DIAG_on_CHATTERING)
{
    // CHATTERING -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_ENG_on_CHATTERING)
{
    // CHATTERING -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_REVERSE_on_CHATTERING)
{
    // CHATTERING -REVERSE -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_MANUAL_on_CHATTERING)
{
    // CHATTERING -MANUAL -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_CHATTERING_on_CHATTERING)
{
    // CHATTERING -CHATTERING -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_CAM_IGN_on_CHATTERING)
{
    // CHATTERING -CAM_IGN -> PENDING_CI
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_CAM_SYS_on_CHATTERING)
{
    // CHATTERING -CAM_SYS -> PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_BED_EXT_on_CHATTERING)
{
    // CHATTERING -BED_EXT ->
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_SUSPEND_on_CHATTERING)
{
    // CHATTERING -SUSPEND ->
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_Test, disable_SHIFT_on_CHATTERING)
{
    // CHATTERING -SHIFT -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mShiftActor.disable());
}
