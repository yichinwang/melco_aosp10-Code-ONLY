/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "vcpu_informer.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

class TouchesWatchDogTest : public ::testing::Test {
public:
    TouchesWatchDogTest() {}

    ~TouchesWatchDogTest() {}
};

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com