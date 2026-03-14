/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ChangeNotificatorInt.h>

#include <IVehicleInfoListenerMock.h>

#include "MockIDataPacker.h"
#include <DataPacker.h>
#include <SignalNameConverter.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;
using namespace common;

class ChangeNotificatorIntTest : public Test {
protected:
    void SetUp() override
    {
        mChangeNotificatorInt.reset(new ChangeNotificatorInt(mDataPacker));
        mListenerMock = new IVehicleInfoListenerMock();
        sharedPtr.reset(mListenerMock);
        listener = sharedPtr;
    }

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    std::unique_ptr<ChangeNotificatorInt> mChangeNotificatorInt;
    IVehicleInfoListenerMock* mListenerMock;

    const std::string mCanChannelName{"FB8"};
    const std::string mFrameName{"Frame_ABCD"};
    const std::string mSignalName{"param_name_A"};

    const std::string mUniqueSignalName{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mSignalName)};

    int32_t intValue = 123;
    std::vector<uint8_t> data = mDataPacker.pack(intValue);
    std::shared_ptr<IVehicleInfoListenerMock> sharedPtr;
    std::weak_ptr<IVehicleInfoListenerMock> listener;
};

TEST_F(ChangeNotificatorIntTest, notifyListener)
{
    mChangeNotificatorInt->setListener(listener);
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int32_t>(intValue)))
        .Times(AtLeast(1));
    mChangeNotificatorInt->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorIntTest, notifyListenerFail)
{
    mChangeNotificatorInt->setListener(listener);
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int32_t>(intValue)))
        .Times(0);
    sharedPtr.reset(new IVehicleInfoListenerMock);

    mChangeNotificatorInt->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorIntTest, listenerNotSet)
{
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int32_t>(intValue)))
        .Times(0);

    mChangeNotificatorInt->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorIntTest, must_output_log_message_if_unpacked_data_is_empty)
{
    mChangeNotificatorInt->setListener(listener);

    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int>(_)))
        .Times(0);

    std::vector<uint8_t> emptyData;
    mChangeNotificatorInt->notifyChange(mUniqueSignalName, emptyData);
}

TEST_F(ChangeNotificatorIntTest, must_output_log_message_if_signal_name_is_invalid)
{
    mChangeNotificatorInt->setListener(listener);

    EXPECT_CALL(*mListenerMock, notifyChange(_, _, _, Matcher<int>(_))).Times(0);

    const std::string invalidSignalName{""};
    mChangeNotificatorInt->notifyChange(invalidSignalName, data);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
