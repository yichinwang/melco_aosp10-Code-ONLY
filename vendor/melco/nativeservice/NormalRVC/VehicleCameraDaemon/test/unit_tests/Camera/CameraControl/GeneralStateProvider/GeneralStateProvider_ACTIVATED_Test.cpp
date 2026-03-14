/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_ACTIVATED_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        EXPECT_CALL(*mMockCameraControl, activate());
        EXPECT_TRUE(mCamSysActor.enable());  // INITIAL +CAM_SYS -> PENDING_CI
        EXPECT_TRUE(mCamIgnActor.enable());  // PENDING_CI +CAM_IGN -> ACTIVATED
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_ACTIVATED_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_DIAG_on_ACTIVATED)
{
    // ACTIVATED +DIAG -> DIAG
    EXPECT_CALL(*mMockCameraControl, start());

    EXPECT_TRUE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_ENG_on_ACTIVATED)
{
    // ACTIVATED +ENG -> ENG
    EXPECT_CALL(*mMockCameraControl, start());

    EXPECT_TRUE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_REVERSE_on_ACTIVATED)
{
    // ACTIVATED +REVERSE -> REVERSE
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));
    EXPECT_CALL(*mMockCameraControl, start());
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());

    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_MANUAL_on_ACTIVATED)
{
    // ACTIVATED +MANUAL -> MANUAL
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivatedManually));
    EXPECT_CALL(*mMockCameraControl, start());

    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_CHATTERING_on_ACTIVATED)
{
    // ACTIVATED +CHATTERING ->
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_CAM_IGN_on_ACTIVATED)
{
    // ACTIVATED +CAM_IGN -> ACTIVATED
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_CAM_SYS_on_ACTIVATED)
{
    // ACTIVATED +CAM_SYS -> ACTIVATED
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_BED_EXT_on_ACTIVATED)
{
    // ACTIVATED +BED_EXT -> BEDEXT
    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_SUSPEND_on_ACTIVATED)
{
    // ACTIVATED +SUSPEND -> SUSPEND_PENDING_MODE
    if (GetParam() != CamType::CT_ARVC) {
        EXPECT_CALL(*mMockCameraControl, suspend());
        EXPECT_CALL(*mMockCameraControl, pauseFrame());
    }

    EXPECT_TRUE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, enable_SHIFT_on_ACTIVATED)
{
    // ACTIVATED +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_DIAG_on_ACTIVATED)
{
    // ACTIVATED -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_ENG_on_ACTIVATED)
{
    // ACTIVATED -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_REVERSE_on_ACTIVATED)
{
    // ACTIVATED -REVERSE -> ACTIVATED
    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_MANUAL_on_ACTIVATED)
{
    // ACTIVATED -MANUAL ->
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_CHATTERING_on_ACTIVATED)
{
    // ACTIVATED -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_CAM_IGN_on_ACTIVATED)
{
    // ACTIVATED -CAM_IGN -> PENDING_CI
    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_CAM_SYS_on_ACTIVATED)
{
    // ACTIVATED -CAM_IGN -> PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_BED_EXT_on_ACTIVATED)
{
    // ACTIVATED -BED_EXT -> ACTIVATED
    EXPECT_TRUE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_SUSPEND_on_ACTIVATED)
{
    // ACTIVATED -SUSPEND ->
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_ACTIVATED_Test, disable_SHIFT_on_ACTIVATED)
{
    // ACTIVATED -SHIFT ->
    EXPECT_FALSE(mShiftActor.disable());
}
