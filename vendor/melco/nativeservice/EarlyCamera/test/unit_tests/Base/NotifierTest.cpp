/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Notifier.h"
#include "MockStubListener.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class NotifierTest : public ::testing::Test {
protected:
    MockStubListener mListener;
    Notifier<void (MockStubListener::*)()> mNotifier;
};

TEST_F(NotifierTest, notifyListenerSuccess)
{
    EXPECT_CALL(mListener, onNotified()).Times(1);

    EXPECT_TRUE(mNotifier.addListener(mListener));
    mNotifier.notifyListeners<&MockStubListener::onNotified>();
    EXPECT_TRUE(mNotifier.removeListener(mListener));
}

TEST_F(NotifierTest, notifyListenerOnAddingSuccess)
{
    EXPECT_CALL(mListener, onNotified()).Times(1);

    EXPECT_TRUE(mNotifier.addListenerWithNotification<&MockStubListener::onNotified>(mListener));
}

TEST_F(NotifierTest, notifyNotAddedListenerFailed)
{
    EXPECT_CALL(mListener, onNotified()).Times(0);

    mNotifier.notifyListeners<&MockStubListener::onNotified>();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
