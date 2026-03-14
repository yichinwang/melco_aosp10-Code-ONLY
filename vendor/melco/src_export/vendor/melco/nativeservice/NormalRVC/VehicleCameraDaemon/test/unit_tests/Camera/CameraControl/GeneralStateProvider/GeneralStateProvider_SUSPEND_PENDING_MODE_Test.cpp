/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_SUSPEND_PENDING_MODE_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        EXPECT_CALL(*mMockCameraControl, activate());
        ASSERT_TRUE(mCamSysActor.enable());  // INITIAL -> PENDING_CI
        ASSERT_TRUE(mCamIgnActor.enable());  // PENDING_CI -> ACTIVATED

        if (GetParam() != CamType::CT_ARVC) {
            EXPECT_CALL(*mMockCameraControl, suspend());
            EXPECT_CALL(*mMockCameraControl, pauseFrame());
        }
        ASSERT_TRUE(mSuspendActor.enable());  // ACTIVATED -> SUSPEND_PENDING_MODE
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_SUSPEND_PENDING_MODE_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_DIAG_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_ENG_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_REVERSE_on_SUSPEND_PENDING_MODE)
{
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_MANUAL_on_SUSPEND_PENDING_MODE)
{
    EXPECT_TRUE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_CHATTERING_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_CAM_IGN_on_SUSPEND_PENDING_MODE)
{
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_CAM_SYS_on_SUSPEND_PENDING_MODE)
{
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_BED_EXT_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_SUSPEND_on_SUSPEND_PENDING_MODE)
{
    EXPECT_TRUE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, enable_SHIFT_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_DIAG_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_ENG_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_REVERSE_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_MANUAL_on_SUSPEND_PENDING_MODE)
{
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_CHATTERING_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_CAM_IGN_on_SUSPEND_PENDING_MODE)
{
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_CAM_SYS_on_SUSPEND_PENDING_MODE)
{
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_BED_EXT_on_SUSPEND_PENDING_MODE)
{
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_SUSPEND_on_SUSPEND_PENDING_MODE)
{
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_SUSPEND_PENDING_MODE_Test, disable_SHIFT_on_SUSPEND_PENDING_MODE)
{
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mShiftActor.disable());
}
