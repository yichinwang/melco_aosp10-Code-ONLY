/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <memory>
#include <vector>

#include "EngineeringMode/EMConfiguration/EMDisplayConfigList.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::make_shared;
using std::shared_ptr;
using std::vector;

class EMDisplayConfigListTest : public ::testing::Test {
protected:
    shared_ptr<IDisplayControl> mDisplayControl = make_shared<MockIDisplayControl>();

    shared_ptr<IDisplayConfig> mDisplayConfig1 = make_shared<MockIDisplayConfig>();
    shared_ptr<IDisplayConfig> mDisplayConfig2 = make_shared<MockIDisplayConfig>();
    shared_ptr<IDisplayConfig> mDisplayConfig3 = make_shared<MockIDisplayConfig>();
};

TEST_F(EMDisplayConfigListTest, BehaviorWithEmptyDisplayConfigs)
{
    EMDisplayConfigList ddcList;

    EXPECT_EQ(0, ddcList.getSize());
    EXPECT_TRUE(ddcList.getItem(-900).expired());
    EXPECT_TRUE(ddcList.getItem(-1).expired());
    EXPECT_TRUE(ddcList.getItem(0).expired());
    EXPECT_TRUE(ddcList.getItem(1).expired());
    EXPECT_TRUE(ddcList.getItem(900).expired());
}

TEST_F(EMDisplayConfigListTest, BehaviorWithNonEmptyDisplayConfigs)
{
    EMDisplayConfigList ddcList;
    ddcList.addItem(mDisplayConfig1);
    ddcList.addItem(mDisplayConfig2);
    ddcList.addItem(mDisplayConfig3);

    EXPECT_EQ(3, ddcList.getSize());
    EXPECT_TRUE(ddcList.getItem(-900).expired());
    EXPECT_TRUE(ddcList.getItem(-1).expired());
    EXPECT_EQ(mDisplayConfig1, ddcList.getItem(0).lock());
    EXPECT_EQ(mDisplayConfig2, ddcList.getItem(1).lock());
    EXPECT_EQ(mDisplayConfig3, ddcList.getItem(2).lock());
    EXPECT_TRUE(ddcList.getItem(3).expired());
    EXPECT_TRUE(ddcList.getItem(900).expired());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
