/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_MANUAL_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        mCamIgnActor.enable();  // INITIAL +CAM_IGN -> PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraControl, activate());
        mCamSysActor.enable();  // PENDING_CAMSYS +CAM_SYS -> ACTIVATED

        EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivatedManually));
        EXPECT_CALL(*mMockCameraControl, start());
        mManualActor.enable();  // ACTIVATED +MANUAL -> MANUAL
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_MANUAL_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_MANUAL_Test, enable_DIAG_on_MANUAL)
{
    // MANUAL +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_ENG_on_MANUAL)
{
    // MANUAL +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_REVERSE_on_MANUAL)
{
    // MANUAL +REVERSE -> REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_MANUAL_on_MANUAL)
{
    // MANUAL +MANUAL -> MANUAL
    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_CHATTERING_on_MANUAL)
{
    // MANUAL +CHATTERING ->
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_CAM_IGN_on_MANUAL)
{
    // MANUAL +CAM_IGN -> MANUAL
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_CAM_SYS_on_MANUAL)
{
    // MANUAL +CAM_SYS -> MANUAL
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_BED_EXT_on_MANUAL)
{
    // MANUAL +BED_EXT -> BEDEXT
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, enable_SUSPEND_on_MANUAL)
{
    // MANUAL +SUSPEND -> SUSPEND_MANUAL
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

TEST_P(GeneralStateProvider_MANUAL_Test, enable_SHIFT_on_MANUAL)
{
    // MANUAL +SHIFT -> SUSPEND_MANUAL
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_MANUAL_Test, disable_DIAG_on_MANUAL)
{
    // MANUAL -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_ENG_on_MANUAL)
{
    // MANUAL -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_REVERSE_on_MANUAL)
{
    // MANUAL -REVERSE ->
    EXPECT_FALSE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_MANUAL_on_MANUAL)
{
    // MANUAL -MANUAL -> ACTIVATED
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_CHATTERING_on_MANUAL)
{
    // MANUAL -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_CAM_IGN_on_MANUAL)
{
    // MANUAL -CAM_IGN -> PENDING_CI
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_CAM_SYS_on_MANUAL)
{
    // MANUAL -CAM_IGN -> PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_BED_EXT_on_MANUAL)
{
    // MANUAL -BED_EXT -> MANUAL
    EXPECT_TRUE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_SUSPEND_on_MANUAL)
{
    // MANUAL -SUSPEND -> MANUAL
    EXPECT_TRUE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_MANUAL_Test, disable_SHIFT_on_MANUAL)
{
    // MANUAL -SHIFT -> ACTIVATED
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mShiftActor.disable());
}
