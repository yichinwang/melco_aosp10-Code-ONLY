/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientCreator.h"
#include "NativeClientMock.h"
#include "vpd_receiver.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::NativeClientMock;

class VpdReceiverTest : public ::testing::Test {
public:
    VpdReceiverTest() {}

    ~VpdReceiverTest() {}

protected:
};

TEST_F(VpdReceiverTest, CtorTest)
{
    vehiclepwrmgr::lib::NativeClientMock mNativeClientMock;
    EXPECT_CALL(mNativeClientMock, subscribe(_));
    EXPECT_CALL(mNativeClientMock, stopProcessingComplete()).Times(1);
    VpdReceiver vpdReceiver{mNativeClientMock};
    vpdReceiver.onSystemStateChange(EVpdState::APP_STOP);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com