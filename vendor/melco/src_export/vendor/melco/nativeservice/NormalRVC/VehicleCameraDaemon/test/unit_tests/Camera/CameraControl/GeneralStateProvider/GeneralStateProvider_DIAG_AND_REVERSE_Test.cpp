/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_DIAG_AND_REVERSE_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        ASSERT_TRUE(mCamIgnActor.enable());  // INITIAL + CAM_IGN -> PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraControl, activate());
        ASSERT_TRUE(mCamSysActor.enable());  // PENDING_CAMSYS +CAM_SYS -> ACTIVATED

        EXPECT_CALL(*mMockCameraControl, start());
        ASSERT_TRUE(mDiagActor.enable());     // ACTIVATED +DIAG -> DIAG
        ASSERT_TRUE(mReverseActor.enable());  // DIAG +REVERSE -> DIAG_AND_REVERSE
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_DIAG_AND_REVERSE_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_DIAG_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +DIAG -> DIAG_AND_REVERSE
    EXPECT_TRUE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_ENG_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_REVERSE_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +REVERSE -> DIAG_AND_REVERSE
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_MANUAL_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +MANUAL ->
    EXPECT_FALSE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_CHATTERING_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +CHATTERING ->
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_CAM_IGN_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +CAM_IGN -> DIAG_AND_REVERSE
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_CAM_SYS_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +CAM_SYS -> DIAG_AND_REVERSE
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_BED_EXT_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +BED_EXT -> DIAG_AND_REVERSE_AND_BEDEXT
    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_SUSPEND_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +SUSPEND ->
    EXPECT_FALSE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, enable_SHIFT_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_DIAG_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -DIAG -> REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));

    EXPECT_TRUE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_ENG_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_REVERSE_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -REVERSE -> DIAG
    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_MANUAL_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -MANUAL ->
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_CHATTERING_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_CAM_IGN_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -CAM_IGN -> REV_PENDING_CI
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_CAM_SYS_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -CAM_SYS -> REV_PENDING_CAMSYS
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_BED_EXT_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -BED_EXT ->
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_SUSPEND_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -SUSPEND ->
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_DIAG_AND_REVERSE_Test, disable_SHIFT_on_DIAG_AND_REVERSE)
{
    // DIAG_AND_REVERSE -SHIFT ->
    EXPECT_FALSE(mShiftActor.disable());
}
