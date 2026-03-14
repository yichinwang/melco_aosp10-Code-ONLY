/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IVehicleInfoListenerMock.h"

#include "INotificationQueueReaderMock.h"
#include <ChangeNotificationProcessor.h>
#include <IChangeNotificatorMock.h>
#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;

class ChangeNotificationProcessorTest : public Test {
protected:
    void SetUp() override
    {
        mChangeNotificationProcessor.reset(new ChangeNotificationProcessor(mNotificationQueueMock));
    }

    common::ParamType paramType = common::ParamType::TYPE_RAW;
    common::CyclicNotification notification{"123", {1, 2, 3}, paramType};
    std::unique_ptr<IChangeNotificatorMock> mNotificatorMock =
        std::make_unique<IChangeNotificatorMock>();
    INotificationQueueReaderMock mNotificationQueueMock;
    std::unique_ptr<ChangeNotificationProcessor> mChangeNotificationProcessor;
};

TEST_F(ChangeNotificationProcessorTest, notifyListener)
{
    auto ptr = mNotificatorMock.get();
    mChangeNotificationProcessor->addNotificator(paramType, std::move(mNotificatorMock));
    ON_CALL(mNotificationQueueMock, waitNotEmpty()).WillByDefault(Return(true));
    ON_CALL(mNotificationQueueMock, readQueue()).WillByDefault(Return(notification));
    EXPECT_CALL(mNotificationQueueMock, readQueue()).Times(AtLeast(1));
    EXPECT_CALL(*ptr, notifyChange(notification.mName, notification.mData)).Times(AtLeast(1));
    std::thread t([&]() { mChangeNotificationProcessor->operator()(); });
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    mChangeNotificationProcessor->stop();
    t.join();
}

TEST_F(ChangeNotificationProcessorTest, notifyListenerFail)
{
    auto ptr = mNotificatorMock.get();
    ON_CALL(mNotificationQueueMock, waitNotEmpty()).WillByDefault(Return(true));
    ON_CALL(mNotificationQueueMock, readQueue()).WillByDefault(Return(notification));
    EXPECT_CALL(mNotificationQueueMock, readQueue()).Times(AtLeast(1));
    EXPECT_CALL(*ptr, notifyChange(notification.mName, notification.mData)).Times(0);
    std::thread t([&]() { mChangeNotificationProcessor->operator()(); });
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    mChangeNotificationProcessor->stop();
    t.join();
}

TEST_F(ChangeNotificationProcessorTest, must_add_listener_to_each_notificator)
{
    auto notificatorPtr = mNotificatorMock.get();
    mChangeNotificationProcessor->addNotificator(paramType, std::move(mNotificatorMock));
    EXPECT_CALL(*notificatorPtr, setListener(_)).Times(1);
    std::weak_ptr<IVehicleInfoListenerMock> vehicleInfoListenerMock{
        std::make_shared<IVehicleInfoListenerMock>()};
    mChangeNotificationProcessor->setListener(vehicleInfoListenerMock);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
