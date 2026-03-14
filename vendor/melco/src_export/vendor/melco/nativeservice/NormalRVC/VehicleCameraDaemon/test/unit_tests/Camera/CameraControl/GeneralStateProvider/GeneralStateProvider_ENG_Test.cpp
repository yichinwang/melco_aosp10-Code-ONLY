/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_ENG_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        ASSERT_TRUE(mCamIgnActor.enable());  // INITIAL -> PENDING_CAMSYS

        EXPECT_CALL(*mMockCameraControl, activate());
        ASSERT_TRUE(mCamSysActor.enable());  // PENDING_CAMSYS -> ACTIVATED

        EXPECT_CALL(*mMockCameraControl, start());
        ASSERT_TRUE(mEngActor.enable());  // ACTIVATED -> ENG
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_ENG_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_ENG_Test, enable_DIAG_on_ENG) { EXPECT_FALSE(mDiagActor.enable()); }

TEST_P(GeneralStateProvider_ENG_Test, enable_ENG_on_ENG) { EXPECT_TRUE(mEngActor.enable()); }

TEST_P(GeneralStateProvider_ENG_Test, enable_REVERSE_on_ENG)
{
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_ENG_Test, enable_MANUAL_on_ENG) { EXPECT_FALSE(mManualActor.enable()); }

TEST_P(GeneralStateProvider_ENG_Test, enable_CHATTERING_on_ENG)
{
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_ENG_Test, enable_CAM_IGN_on_ENG) { EXPECT_TRUE(mCamIgnActor.enable()); }

TEST_P(GeneralStateProvider_ENG_Test, enable_CAM_SYS_on_ENG) { EXPECT_TRUE(mCamSysActor.enable()); }

TEST_P(GeneralStateProvider_ENG_Test, enable_BED_EXT_on_ENG) { EXPECT_TRUE(mBedExtActor.enable()); }

TEST_P(GeneralStateProvider_ENG_Test, enable_SUSPEND_on_ENG)
{
    EXPECT_FALSE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_ENG_Test, enable_SHIFT_on_ENG) { EXPECT_FALSE(mShiftActor.enable()); }

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_ENG_Test, disable_DIAG_on_ENG) { EXPECT_FALSE(mDiagActor.disable()); }

TEST_P(GeneralStateProvider_ENG_Test, disable_ENG_on_ENG)
{
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_REVERSE_on_ENG)
{
    EXPECT_FALSE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_MANUAL_on_ENG)
{
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_CHATTERING_on_ENG)
{
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_CAM_IGN_on_ENG)
{
    EXPECT_CALL(*mMockCameraControl, stop());

    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_CAM_SYS_on_ENG)
{
    EXPECT_CALL(*mMockCameraControl, close());

    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_BED_EXT_on_ENG)
{
    EXPECT_FALSE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_SUSPEND_on_ENG)
{
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_ENG_Test, disable_SHIFT_on_ENG) { EXPECT_FALSE(mShiftActor.disable()); }
