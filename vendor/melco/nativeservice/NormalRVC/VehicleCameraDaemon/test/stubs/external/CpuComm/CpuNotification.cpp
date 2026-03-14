#include "CpuNotification.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "mock_CpuCom.h"
#include "Settings/SettingsConstants.h"

#include <CpuComm/MockICpuCom.h>
#include <gmock/gmock.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::SaveArg;

CpuNotification::CpuNotification(const common::CpuCommand notification,
                                 const common::CpuCommand request)
    : mListener{nullptr}
    , mCpuCom{getMockICpuCom()}
    , mNotification{notification}
    , mRequest(request)
    , mNeverSubscribed{true}
    , mNeverSent{true}
{
    if (request != NA_REQUEST) {
        EXPECT_CALL(*mCpuCom, send(SETTINGS_REQUEST, _)).Times(testing::AnyNumber());
        EXPECT_CALL(*mCpuCom, send(request, _)).WillOnce(testing::InvokeWithoutArgs([this]() {
            mNeverSent = false;
        }));
    }
    else {
        mNeverSent = false;
    }

    EXPECT_CALL(*mCpuCom, subscribe(notification, _))
        .WillOnce(testing::DoAll(testing::InvokeWithoutArgs([this]() { mNeverSubscribed = false; }),
                                 SaveArg<1>(&mListener)));
}

CpuNotification::~CpuNotification()
{
    const int BUFLEN = 50;
    char buffer[BUFLEN + 1];
    if (mNeverSent) {
        snprintf(buffer, BUFLEN, "Error: no request {0x%02X, 0x%02X} happen", mRequest.first,
                 mRequest.second);
        ADD_FAILURE() << buffer;
    }
    if (mNeverSubscribed) {
        snprintf(buffer, BUFLEN, "Error: no subscription to {0x%02X, 0x%02X}", mNotification.first,
                 mNotification.second);
        ADD_FAILURE() << buffer;
    }
}

void CpuNotification::send(const std::vector<uint8_t> data)
{
    char buf[] = "{0x00, 0x00}";
    snprintf(buf, strlen(buf) + 1, "{0x%02X, 0x%02X}", mNotification.first, mNotification.second);
    ASSERT_NE(mListener, nullptr) << " No listener for " << buf;
    mListener->onReceiveCommand(mNotification, data);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
