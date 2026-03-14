/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_PENDING_CI_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        EXPECT_CALL(*mMockCameraControl, activate());
        ASSERT_TRUE(mCamSysActor.enable());  // INITIAL -> PENDING_CI
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_PENDING_CI_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_DIAG_on_PENDING_CI)
{
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_ENG_on_PENDING_CI)
{
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_REVERSE_on_PENDING_CI)
{
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_MANUAL_on_PENDING_CI)
{
    EXPECT_FALSE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_CHATTERING_on_PENDING_CI)
{
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_CAM_IGN_on_PENDING_CI)
{
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_CAM_SYS_on_PENDING_CI)
{
    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_BED_EXT_on_PENDING_CI)
{
    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_SUSPEND_on_PENDING_CI)
{
    EXPECT_FALSE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, enable_SHIFT_on_PENDING_CI)
{
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_DIAG_on_PENDING_CI)
{
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_ENG_on_PENDING_CI)
{
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_REVERSE_on_PENDING_CI)
{
    EXPECT_FALSE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_MANUAL_on_PENDING_CI)
{
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_CHATTERING_on_PENDING_CI)
{
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_CAM_IGN_on_PENDING_CI)
{
    EXPECT_FALSE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_CAM_SYS_on_PENDING_CI)
{
    EXPECT_CALL(*mMockCameraControl, close());
    EXPECT_CALL(*mMockEventQueuePusher, putEvent(ECameraEvent::ECameraClosed));
    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_BED_EXT_on_PENDING_CI)
{
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_SUSPEND_on_PENDING_CI)
{
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_PENDING_CI_Test, disable_SHIFT_on_PENDING_CI)
{
    EXPECT_FALSE(mShiftActor.disable());
}
