/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_SUSPEND_MANUAL_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        EXPECT_CALL(*mMockCameraControl, activate());
        ASSERT_TRUE(mCamSysActor.enable());  // INITIAL +CAM_SYS -> PENDING_CI
        ASSERT_TRUE(mCamIgnActor.enable());  // PENDING_CI +CAM_IGN -> ACTIVATED

        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivatedManually));
        EXPECT_CALL(*mMockCameraControl, start());
        ASSERT_TRUE(mManualActor.enable());  // ACTIVATED +MANUAL -> MANUAL

        if (GetParam() == CamType::CT_ARVC) {
            EXPECT_CALL(*mMockCameraControl, stop());
        }
        else {
            EXPECT_CALL(*mMockCameraControl, pauseFrame());
            EXPECT_CALL(*mMockCameraControl,
                        forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
        }
        ASSERT_TRUE(mSuspendActor.enable());  // MANUAL +SUSPEND -> SUSPEND_MANUAL
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_SUSPEND_MANUAL_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_DIAG_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_ENG_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_REVERSE_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +REVERSE -> SUSPEND_REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_MANUAL_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +MANUAL -> SUSPEND_MANUAL
    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_CHATTERING_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +CHATTERING ->
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_CAM_IGN_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +CAM_IGN -> SUSPEND_MANUAL
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_CAM_SYS_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +CAM_SYS -> SUSPEND_MANUAL
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_BED_EXT_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +BED_EXT ->
    EXPECT_FALSE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_SUSPEND_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +SUSPEND -> SUSPEND_MANUAL
    EXPECT_TRUE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, enable_SHIFT_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL +SHIFT -> SUSPEND_MANUAL
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_DIAG_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_ENG_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_REVERSE_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -REVERSE ->
    EXPECT_FALSE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_MANUAL_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -MANUAL -> ACTIVATED
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }
    EXPECT_TRUE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_CHATTERING_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_CAM_IGN_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -CAM_IGN -> PENDING_CI
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_CAM_SYS_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -CAM_SYS -> PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraControl, close());
    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_BED_EXT_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -BED_EXT ->
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_SUSPEND_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -SUSPEND -> MANUAL
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivatedManually));
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl, start());
    }
    else {
        EXPECT_CALL(*mMockCameraControl, resumeFrame());
        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraForceStartedEvent));
    }

    EXPECT_TRUE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_MANUAL_Test, disable_SHIFT_on_SUSPEND_MANUAL)
{
    // SUSPEND_MANUAL -SHIFT -> ACTIVATED
    if (GetParam() == CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl,
                    forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents));
    }
    else {
        EXPECT_CALL(*mMockCameraControl, stop());
    }
    EXPECT_TRUE(mShiftActor.disable());
}
