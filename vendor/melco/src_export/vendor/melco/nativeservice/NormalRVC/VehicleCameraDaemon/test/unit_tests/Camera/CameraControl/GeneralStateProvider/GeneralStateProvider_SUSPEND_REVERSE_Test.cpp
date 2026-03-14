/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_SUSPEND_REVERSE_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        ASSERT_TRUE(mCamIgnActor.enable());  // INITIAL +CAM_IGN -> PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraControl, activate());
        ASSERT_TRUE(mCamSysActor.enable());  // PENDING_CAMSYS +CAM_SYS -> ACTIVATED

        EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
        EXPECT_CALL(*mMockCameraControl, start());
        ASSERT_TRUE(mReverseActor.enable());  // ACTIVATED +REVERSE -> REVERSE

        if (GetParam() == CamType::CT_ARVC) {
            EXPECT_CALL(*mMockCameraControl, stop());
        }
        else {
            EXPECT_CALL(*mMockCameraControl, pauseFrame());
            EXPECT_CALL(*mMockCameraControl,
                        forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
        }
        ASSERT_TRUE(mSuspendActor.enable());  // REVERSE +SUSPEND -> SUSPEND_REVERSE
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_SUSPEND_REVERSE_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_DIAG_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_ENG_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_REVERSE_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +REVERSE -> SUSPEND_REVERSE
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_MANUAL_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +MANUAL -> SUSPEND_REVERSE
    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_CHATTERING_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +CHATTERING -> CHATTERING_AND_OPTIONAL
    EXPECT_CALL(*mMockCameraModeContext, onChatteringActivated());

    EXPECT_TRUE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_CAM_IGN_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +CAM_IGN -> SUSPEND_REVERSE
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_CAM_SYS_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +CAM_SYS -> SUSPEND_REVERSE
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_BED_EXT_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +BED_EXT ->
    EXPECT_FALSE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_SUSPEND_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +SUSPEND -> SUSPEND_REVERSE
    EXPECT_TRUE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, enable_SHIFT_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_DIAG_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_ENG_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_REVERSE_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -REVERSE -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }
    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_MANUAL_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -MANUAL ->
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_CHATTERING_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_CAM_IGN_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -CAM_IGN -> REV_PENDING_CI
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }
    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_CAM_SYS_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -CAM_SYS -> REV_PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeCompleted());
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_BED_EXT_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -BED_EXT ->
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_SUSPEND_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -SUSPEND -> REVERSE
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl, start());
    }
    else {
        EXPECT_CALL(*mMockCameraControl, resumeFrame());
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraForceStartedEvent));
    }

    EXPECT_TRUE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_REVERSE_Test, disable_SHIFT_on_SUSPEND_REVERSE)
{
    // SUSPEND_REVERSE -SHIFT ->
    EXPECT_FALSE(mShiftActor.disable());
}
