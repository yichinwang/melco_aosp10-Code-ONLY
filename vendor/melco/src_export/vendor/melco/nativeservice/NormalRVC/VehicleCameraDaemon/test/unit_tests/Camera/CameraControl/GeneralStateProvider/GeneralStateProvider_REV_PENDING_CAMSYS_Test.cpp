/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

class GeneralStateProvider_REV_PENDING_CAMSYS_Test : public CameraStateMachineTest {
protected:  // ::testing::Test
    void SetUp() override
    {
        CameraStateMachineTest::SetUp();

        ASSERT_TRUE(mReverseActor.enable());  // INITIAL +REVERSE -> REV_PENDING_CI_CAMSYS
        ASSERT_TRUE(mCamIgnActor.enable());  // REV_PENDING_CI_CAMSYS +CAM_IGN -> REV_PENDING_CAMSYS
    }
};

INSTANTIATE_TEST_CASE_P(CameraStateMachine,
                        GeneralStateProvider_REV_PENDING_CAMSYS_Test,
                        testing::Values(CamType::CT_ARVC, CamType::CT_DRVC));

/**
 * Enable actors tests
 */
TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_DIAG_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +DIAG ->
    EXPECT_FALSE(mDiagActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_ENG_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +ENG ->
    EXPECT_FALSE(mEngActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_REVERSE_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +REVERSE -> REV_PENDING_CAMSYS
    EXPECT_TRUE(mReverseActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_MANUAL_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +MANUAL ->
    EXPECT_FALSE(mManualActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_CHATTERING_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +CHATTERING ->
    EXPECT_FALSE(mChatteringActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_CAM_IGN_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +CAM_IGN ->
    EXPECT_TRUE(mCamIgnActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_CAM_SYS_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +CAM_SYS -> REVERSE
    EXPECT_CALL(*mMockCameraModeContext, onAutoModeActivated());
    EXPECT_CALL(*mMockCameraControl, activate());
    EXPECT_CALL(*mMockCameraControl, start());
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraUpdate));
    EXPECT_CALL(*mMockCameraControl, forceEvent(ECameraRequests::ECameraActivated));

    EXPECT_TRUE(mCamSysActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_BED_EXT_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +BED_EXT -> REV_BEDEXT_PENDING_CAMSYS
    EXPECT_TRUE(mBedExtActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_SUSPEND_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +SUSPEND ->
    EXPECT_FALSE(mSuspendActor.enable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, enable_SHIFT_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS +SHIFT ->
    EXPECT_FALSE(mShiftActor.enable());
}

/**
 * Disable actors tests
 */
TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_DIAG_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -DIAG ->
    EXPECT_FALSE(mDiagActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_ENG_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -ENG ->
    EXPECT_FALSE(mEngActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_REVERSE_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -REVERSE -> PENDING_CAMSYS
    EXPECT_TRUE(mReverseActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_MANUAL_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -MANUAL ->
    EXPECT_FALSE(mManualActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_CHATTERING_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -CHATTERING ->
    EXPECT_FALSE(mChatteringActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_CAM_IGN_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -CAM_IGN -> REV_PENDING_CI_CAMSYS
    EXPECT_TRUE(mCamIgnActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_CAM_SYS_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -CAM_SYS -> REV_PENDING_CAMSYS
    EXPECT_TRUE(mCamSysActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_BED_EXT_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -BED_EXT -> REV_PENDING_CAMSYS
    EXPECT_TRUE(mBedExtActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_SUSPEND_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -SUSPEND ->
    EXPECT_FALSE(mSuspendActor.disable());
}

TEST_P(GeneralStateProvider_REV_PENDING_CAMSYS_Test, disable_SHIFT_on_REV_PENDING_CAMSYS)
{
    // REV_PENDING_CAMSYS -SHIFT ->
    EXPECT_FALSE(mShiftActor.disable());
}
