/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <memory>

#include "EngineeringMode/EMConfiguration/EMCameraConfigList.h"
#include "EngineeringMode/EMConfiguration/MockICameraConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::make_shared;
using std::shared_ptr;

class EMCameraConfigListTest : public ::testing::Test {
protected:
    shared_ptr<ICameraConfig> mCameraConfig1 = make_shared<MockICameraConfig>();
    shared_ptr<ICameraConfig> mCameraConfig2 = make_shared<MockICameraConfig>();
    shared_ptr<ICameraConfig> mCameraConfig3 = make_shared<MockICameraConfig>();
};

TEST_F(EMCameraConfigListTest, BehaviorWithEmptyCameraConfigs)
{
    EMCameraConfigList dccList;

    EXPECT_EQ(0, dccList.getSize());
    EXPECT_TRUE(dccList.getItem(-900).expired());
    EXPECT_TRUE(dccList.getItem(-1).expired());
    EXPECT_TRUE(dccList.getItem(0).expired());
    EXPECT_TRUE(dccList.getItem(1).expired());
    EXPECT_TRUE(dccList.getItem(900).expired());
}

TEST_F(EMCameraConfigListTest, BehaviorWithFillCameraConfigs)
{
    EMCameraConfigList dccList;
    dccList.addItem(mCameraConfig1);
    dccList.addItem(mCameraConfig2);
    dccList.addItem(mCameraConfig3);

    EXPECT_EQ(3, dccList.getSize());
    EXPECT_TRUE(dccList.getItem(-900).expired());
    EXPECT_TRUE(dccList.getItem(-1).expired());
    EXPECT_EQ(mCameraConfig1, dccList.getItem(0).lock());
    EXPECT_EQ(mCameraConfig2, dccList.getItem(1).lock());
    EXPECT_EQ(mCameraConfig3, dccList.getItem(2).lock());
    EXPECT_TRUE(dccList.getItem(3).expired());
    EXPECT_TRUE(dccList.getItem(900).expired());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
