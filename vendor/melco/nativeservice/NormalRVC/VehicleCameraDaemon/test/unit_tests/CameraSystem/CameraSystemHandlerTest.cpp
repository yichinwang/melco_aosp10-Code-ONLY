/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSystem/CameraSystemHandler.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraControl.h"
#include "CpuComInteraction/MockICpuComClientControl.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::Return;

class CameraSystemHandlerTest : public ::testing::Test {
protected:
    MockICpuComClientControl mCpuComControl;
    std::shared_ptr<MockICameraActor> mSysActor{new MockICameraActor};
    std::shared_ptr<MockICameraControl> mCameraControl{std::make_shared<MockICameraControl>()};
    CameraSystemHandler mCameraSystemHandler{CamType::CT_DRVC, mCpuComControl, *mCameraControl,
                                             mSysActor};
};

TEST_F(CameraSystemHandlerTest, initial_switchRole_pwrOn_sysIgnOn_sysIgnOff_pwrOff)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(mCpuComControl, deactivate());
    }

    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, initial_pwrOn_switchRole_sysIgnOn_sysIgnOff_pwrOff)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(mCpuComControl, deactivate());
    }

    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, initial_switchRole_pwrOn_sysIgnOn_pwrOff_pwrON_sysIgnOff_pwrOff)
{
    {
        ::testing::InSequence s;
        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(mCpuComControl, deactivate());
        EXPECT_CALL(*mSysActor, disable());

        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(mCpuComControl, deactivate());
    }

    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.setPowerOn(false);
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, initial_switchRole_pwrOn_sysIgnOn_pwrOff_sysIgnOff_pwrOn)
{
    {
        ::testing::InSequence s;
        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(mCpuComControl, deactivate());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(mCpuComControl, activate());
    }

    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.setPowerOn(false);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(true);
}

TEST_F(CameraSystemHandlerTest, initial_pwrOn_switchRole_sysIgnOn_sysIgnOff_pwrOff_sysIgnOn_pwrON)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(mCpuComControl, deactivate());
        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mSysActor, enable());
    }

    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(false);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.setPowerOn(true);
}

TEST_F(CameraSystemHandlerTest, initial_pwrOn_sysIgnOn_sysIgnOff_pwrOff)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mCameraControl, open());
        EXPECT_CALL(*mCameraControl, close());
    }

    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, initial_pwrOn_sysIgnOn_switchRole_sysIgnOff_pwrOff)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(mCpuComControl, activate());
        EXPECT_CALL(*mCameraControl, open());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(mCpuComControl, deactivate());
    }

    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, actorsTest1)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(*mSysActor, enable());
    }
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.onIgnStatusChanged(true);
}

TEST_F(CameraSystemHandlerTest, actorsTest2)
{
    {
        ::testing::InSequence s;

        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
        EXPECT_CALL(*mSysActor, enable());
        EXPECT_CALL(*mSysActor, disable());
    }
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
}

TEST_F(CameraSystemHandlerTest, actorsTest3)
{
    EXPECT_CALL(*mSysActor, enable()).Times(0);
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.setPowerOn(false);
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.onIgnStatusChanged(true);
}

TEST_F(CameraSystemHandlerTest, vcpuTest1)
{
    EXPECT_CALL(mCpuComControl, activate());
    mCameraSystemHandler.setPowerOn(true);
    EXPECT_CALL(mCpuComControl, deactivate());
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, vcpuTest2)
{
    EXPECT_CALL(mCpuComControl, activate()).RetiresOnSaturation();
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    EXPECT_CALL(mCpuComControl, deactivate()).RetiresOnSaturation();
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.setPowerOn(false);
    mCameraSystemHandler.onIgnStatusChanged(false);
    EXPECT_CALL(mCpuComControl, activate()).RetiresOnSaturation();
    mCameraSystemHandler.setPowerOn(true);
    EXPECT_CALL(mCpuComControl, deactivate()).RetiresOnSaturation();
    mCameraSystemHandler.setPowerOn(false);
}

TEST_F(CameraSystemHandlerTest, mCameraControlTest1)
{
    EXPECT_CALL(*mCameraControl, open()).Times(0);
    mCameraSystemHandler.enableCameraRole();
    mCameraSystemHandler.setPowerOn(true);
    mCameraSystemHandler.onIgnStatusChanged(true);
    mCameraSystemHandler.onIgnStatusChanged(false);
    mCameraSystemHandler.onIgnStatusChanged(true);
}

TEST_F(CameraSystemHandlerTest, mCameraControlTest2)
{
    mCameraSystemHandler.setPowerOn(true);
    EXPECT_CALL(*mCameraControl, open());
    mCameraSystemHandler.onIgnStatusChanged(true);
}

TEST_F(CameraSystemHandlerTest, mCameraControlTest3)
{
    mCameraSystemHandler.setPowerOn(true);
    EXPECT_CALL(*mCameraControl, open()).RetiresOnSaturation();
    mCameraSystemHandler.onIgnStatusChanged(true);
    EXPECT_CALL(*mCameraControl, close()).RetiresOnSaturation();
    mCameraSystemHandler.onIgnStatusChanged(false);
    EXPECT_CALL(*mCameraControl, open()).RetiresOnSaturation();
    mCameraSystemHandler.onIgnStatusChanged(true);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
