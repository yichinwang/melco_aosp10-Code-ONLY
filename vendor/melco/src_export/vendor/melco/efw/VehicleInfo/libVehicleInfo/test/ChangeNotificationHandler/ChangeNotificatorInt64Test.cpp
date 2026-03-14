/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ChangeNotificatorInt64.h>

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

class ChangeNotificatorInt64Test : public Test {
protected:
    void SetUp() override
    {
        mChangeNotificatorInt64.reset(new ChangeNotificatorInt64(mDataPacker));
        mListenerMock = new IVehicleInfoListenerMock();
        sharedPtr.reset(mListenerMock);
        listener = sharedPtr;
    }

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    std::unique_ptr<ChangeNotificatorInt64> mChangeNotificatorInt64;
    IVehicleInfoListenerMock* mListenerMock;

    const std::string mCanChannelName{"FB8"};
    const std::string mFrameName{"Frame_ABCD"};
    const std::string mSignalName{"param_name_A"};

    const std::string mUniqueSignalName{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mSignalName)};

    int64_t intValue = 123;
    std::vector<uint8_t> data = mDataPacker.pack(intValue);
    std::shared_ptr<IVehicleInfoListenerMock> sharedPtr;
    std::weak_ptr<IVehicleInfoListenerMock> listener;
};

TEST_F(ChangeNotificatorInt64Test, notifyListener)
{
    mChangeNotificatorInt64->setListener(listener);
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int64_t>(intValue)))
        .Times(AtLeast(1));
    mChangeNotificatorInt64->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorInt64Test, notifyListenerFail)
{
    mChangeNotificatorInt64->setListener(listener);
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int64_t>(intValue)))
        .Times(0);
    sharedPtr.reset(new IVehicleInfoListenerMock);

    mChangeNotificatorInt64->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorInt64Test, listenerNotSet)
{
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int64_t>(intValue)))
        .Times(0);

    mChangeNotificatorInt64->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorInt64Test, must_output_log_message_if_unpacked_data_is_empty)
{
    mChangeNotificatorInt64->setListener(listener);

    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<int64_t>(_)))
        .Times(0);

    std::vector<uint8_t> emptyData;
    mChangeNotificatorInt64->notifyChange(mUniqueSignalName, emptyData);
}

TEST_F(ChangeNotificatorInt64Test, must_output_log_message_if_signal_name_is_invalid)
{
    mChangeNotificatorInt64->setListener(listener);

    EXPECT_CALL(*mListenerMock, notifyChange(_, _, _, Matcher<int64_t>(_))).Times(0);

    const std::string invalidSignalName{""};
    mChangeNotificatorInt64->notifyChange(invalidSignalName, data);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
