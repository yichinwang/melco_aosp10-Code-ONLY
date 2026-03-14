/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ListenersContainer.h"
#include "MockStubListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class ListenersContainerTest : public ::testing::Test {
protected:
    MockStubListener mListener;
    ListenersContainer<MockStubListener> mListenersContainer;
};

TEST_F(ListenersContainerTest, addListenerSuccess)
{
    EXPECT_TRUE(mListenersContainer.addListener(mListener));
}

TEST_F(ListenersContainerTest, removeListenerSuccess)
{
    EXPECT_TRUE(mListenersContainer.addListener(mListener));
    EXPECT_TRUE(mListenersContainer.removeListener(mListener));
}

TEST_F(ListenersContainerTest, addListenerTwiceFailed)
{
    EXPECT_TRUE(mListenersContainer.addListener(mListener));
    EXPECT_FALSE(mListenersContainer.addListener(mListener));
}

TEST_F(ListenersContainerTest, removeListenerTwiceFailed)
{
    EXPECT_TRUE(mListenersContainer.addListener(mListener));
    EXPECT_TRUE(mListenersContainer.removeListener(mListener));
    EXPECT_FALSE(mListenersContainer.removeListener(mListener));
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
