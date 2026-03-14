/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/ListenersStack.h"
#include "Base/MockICmdStorage.h"
#include "Base/Notifications/Notifier.h"

using ::testing::_;
using ::testing::ByRef;
using ::testing::Eq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class InterfaceMock {
public:
    MOCK_METHOD0(action, void());
};

class ListenersStackTest : public ::testing::Test {
protected:
    Notifier<void (InterfaceMock::*)()> mNotifier;
    MockICmdStorage<uint32_t, uint32_t> mockICmdStorage;
};

TEST_F(ListenersStackTest, listeners_are_added_and_removed)
{
    InterfaceMock interface1{};
    InterfaceMock interface2{};

    EXPECT_CALL(interface1, action());
    EXPECT_CALL(interface2, action());

    {
        ListenersStack listenersStack;
        listenersStack.push([&] { mNotifier.addListener(interface1); },
                            [&] { mNotifier.removeListener(interface1); });

        listenersStack.push([&] { mNotifier.addListener(interface2); },
                            [&] { mNotifier.removeListener(interface2); });

        mNotifier.notifyListeners<&InterfaceMock::action>();
    }

    EXPECT_CALL(interface1, action()).Times(0);
    EXPECT_CALL(interface2, action()).Times(0);

    mNotifier.notifyListeners<&InterfaceMock::action>();
}

TEST_F(ListenersStackTest, register_listeners_test)
{
    ::testing::InSequence sequence;
    std::vector<uint32_t> vec = {1, 2, 3};
    std::list<std::reference_wrapper<uint32_t>> listeners{vec[0], vec[1], vec[2]};
    ListenersStack mListenersStack;

    EXPECT_CALL(mockICmdStorage, addListeners(listeners)).Times(1);
    EXPECT_CALL(mockICmdStorage, removeListeners(listeners)).Times(1);

    mListenersStack.registerVCpuListeners(mockICmdStorage, std::move(listeners));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
