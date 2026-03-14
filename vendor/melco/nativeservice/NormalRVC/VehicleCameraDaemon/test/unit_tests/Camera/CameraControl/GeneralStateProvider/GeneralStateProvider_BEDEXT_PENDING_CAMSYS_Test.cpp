/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        mCamIgnActor.enable();  // INITIAL -> PENDING_CAMSYS
        mBedExtActor.enable();  // PENDING_CAMSYS -> BEDEXT_PENDING_CAMSYS
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_DIAG_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_ENG_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_REVERSE_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_MANUAL_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_CHATTERING_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_CAM_IGN_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_CAM_SYS_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_CALL(*mMockCameraControl, activate());

    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_BED_EXT_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_SUSPEND_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, enable_SHIFT_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_DIAG_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_ENG_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_REVERSE_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_MANUAL_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_CHATTERING_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_CAM_IGN_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_CAM_SYS_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_BED_EXT_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_TRUE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_SUSPEND_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_BEDEXT_PENDING_CAMSYS_Test, disable_SHIFT_on_BEDEXT_PENDING_CAMSYS)
{
    EXPECT_FALSE(mShiftActor.disable());
}
