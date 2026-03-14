/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetd.h"
#include "mockextnetd.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

TEST(ExtNetD, dummyLifecycleTest)
{
    impl::MockExtNetD netd;
    netd.start();
    netd.stop();
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
