/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ResourcePathProviderPNet.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

TEST(hmi_asset_provider, ResourcePathProviderPNetDestructor)
{
    ResourcePathProviderPNet* resourcePathProvider = new ResourcePathProviderPNet();
    ASSERT_TRUE(resourcePathProvider);
    delete resourcePathProvider;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com