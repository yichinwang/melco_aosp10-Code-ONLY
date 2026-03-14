/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_REVERSE_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        ASSERT_TRUE(mReverseActor.enable());  // INITIAL +REVERSE -> REV_PENDING_CI_CAMSYS
        ASSERT_TRUE(mCamIgnActor.enable());  // REV_PENDING_CI_CAMSYS +CAM_IGN -> REV_PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
        EXPECT_CALL(*mMockCameraControl, activate());
        EXPECT_CALL(*mMockCameraControl, start());
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraUpdate));
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
        ASSERT_TRUE(mCamSysActor.enable());  // REV_PENDING_CAMSYS +CAM_SYS -> REVERSE
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_REVERSE_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_REVERSE_Test, enable_DIAG_on_REVERSE)
{
    // REVERSE +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_ENG_on_REVERSE)
{
    // REVERSE +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_REVERSE_on_REVERSE)
{
    // REVERSE +REVERSE -> REVERSE
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_MANUAL_on_REVERSE)
{
    // REVERSE +MANUAL -> REVERSE
    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_CHATTERING_on_REVERSE)
{
    // REVERSE +CHATTERING -> CHATTERING
    EXPECT_CALL(*mMockCameraModeContext, onChatteringActivated());

    EXPECT_TRUE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_CAM_IGN_on_REVERSE)
{
    // REVERSE +CAM_IGN -> REVERSE
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_CAM_SYS_on_REVERSE)
{
    // REVERSE +CAM_SYS -> REVERSE
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_BED_EXT_on_REVERSE)
{
    // REVERSE +BED_EXT -> REV_BEDEXT
    EXPECT_CALL(*mMockCameraControl, stop());
    EXPECT_CALL(*mMockEventQueuePusher, putEvent(ECameraEvent::ECameraBedExtenderAvailable));

    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, enable_SUSPEND_on_REVERSE)
{
    // REVERSE +SUSPEND -> SUSPEND_REVERSE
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

TEST_P(GeneralStateProvider_REVERSE_Test, enable_SHIFT_on_REVERSE)
{
    // REVERSE +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_REVERSE_Test, disable_DIAG_on_REVERSE)
{
    // REVERSE -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_ENG_on_REVERSE)
{
    // REVERSE -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_REVERSE_on_REVERSE)
{
    // REVERSE -REVERSE -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeCompleted());
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_MANUAL_on_REVERSE)
{
    // REVERSE -MANUAL ->
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_CHATTERING_on_REVERSE)
{
    // REVERSE -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_CAM_IGN_on_REVERSE)
{
    // REVERSE -CAM_IGN -> REV_PENDING_CI
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeCompleted());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraNoTarget));
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_CAM_SYS_on_REVERSE)
{
    // REVERSE -CAM_SYS -> REV_PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeCompleted());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraNoTarget));
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_BED_EXT_on_REVERSE)
{
    // REVERSE -BED_EXT -> REVERSE
    EXPECT_TRUE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_SUSPEND_on_REVERSE)
{
    // REVERSE -SUSPEND -> REVERSE
    EXPECT_TRUE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_REVERSE_Test, disable_SHIFT_on_REVERSE)
{
    // REVERSE -SHIFT ->
    EXPECT_FALSE(mShiftActor.disable());
}
