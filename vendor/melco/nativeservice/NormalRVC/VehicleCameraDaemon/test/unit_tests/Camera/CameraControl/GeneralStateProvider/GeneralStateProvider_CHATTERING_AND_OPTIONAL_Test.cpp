/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        ASSERT_TRUE(mReverseActor.enable());  // INITIAL +REVERSE -> REV_PENDING_CI_CAMSYS
        ASSERT_TRUE(mCamIgnActor.enable());  // REV_PENDING_CI_CAMSYS +CAM_IGN -> REV_PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
        EXPECT_CALL(*mMockCameraControl, activate());
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraUpdate));
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
        EXPECT_CALL(*mMockCameraControl, start());
        ASSERT_TRUE(mCamSysActor.enable());  // REV_PENDING_CAMSYS +CAM_SYS -> REVERSE

        EXPECT_CALL(*mMockCameraModeContext, onChatteringActivated());
        ASSERT_TRUE(mChatteringActor.enable());  // REVERSE +CHATTERING -> CHATTERING

        if (GetParam() == CamType::CT_ARVC) {
            EXPECT_CALL(*mMockCameraControl, stop());
        }
        else {
            EXPECT_CALL(*mMockCameraControl, pauseFrame());
            EXPECT_CALL(*mMockCameraControl,
                        forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
        }
        ASSERT_TRUE(mSuspendActor.enable());  // CHATTERING +SUSPEND -> CHATTERING_AND_OPTIONAL
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_DIAG_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_ENG_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_REVERSE_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +REVERSE -> SUSPEND_REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onChatteringRejected());
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_MANUAL_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +MANUAL ->
    EXPECT_FALSE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       enable_CHATTERING_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +CHATTERING -> CHATTERING_AND_OPTIONAL
    EXPECT_TRUE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_CAM_IGN_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +CAM_IGN -> CHATTERING_AND_OPTIONAL
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_CAM_SYS_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +CAM_SYS -> CHATTERING_AND_OPTIONAL
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_BED_EXT_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +BED_EXT ->
    EXPECT_FALSE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_SUSPEND_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +SUSPEND ->
    EXPECT_FALSE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, enable_SHIFT_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, disable_DIAG_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, disable_ENG_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       disable_REVERSE_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -REVERSE -> SUSPEND_REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }

    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, disable_MANUAL_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -MANUAL -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }

    EXPECT_TRUE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       disable_CHATTERING_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -MANUAL -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }

    EXPECT_TRUE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       disable_CAM_IGN_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -CAM_IGN -> PENDING_CI
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }
    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       disable_CAM_SYS_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -CAM_IGN -> PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       disable_BED_EXT_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -BED_EXT ->
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test,
       disable_SUSPEND_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -SUSPEND -> CHATTERING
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

TEST_P(GeneralStateProvider_CHATTERING_AND_OPTIONAL_Test, disable_SHIFT_on_CHATTERING_AND_OPTIONAL)
{
    // CHATTERING_AND_OPTIONAL -SHIFT -> ACTIVATED
    EXPECT_CALL(*mMockCameraModeContext, onChatteringCompleted());
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }

    EXPECT_TRUE(mShiftActor.disable());
}
