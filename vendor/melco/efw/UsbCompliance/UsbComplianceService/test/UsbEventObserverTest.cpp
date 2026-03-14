/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "jni/UsbEventObserver.h"
#include "jni/IEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace usbcomplianceservice {

using ::testing::AtLeast;
using ::testing::Return;
using ::testing::_;
using ::testing::SetArgPointee;
using ::testing::DoAll;

class mock_Event : public IEvent
{
public:
    MOCK_METHOD0(init, int());
    MOCK_METHOD2(waitEvent, int(char* buf, int bufSize));
};


class UsbEventObserverTest: public ::testing::Test
{
public:
    UsbEventObserverTest()
    {
    }

    ~UsbEventObserverTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }

    bool mCallbackFlag;
};

ACTION_P(StrCpyToArg0, str) { strcpy(arg0, str); }

TEST_F(UsbEventObserverTest, onEvent_init)
{
    mock_Event* pMockEvent = new mock_Event();
    std::unique_ptr<IEvent> upMockEvent(pMockEvent);

    EXPECT_CALL(*pMockEvent, init())
            .Times(2)
            .WillOnce(Return(0))
            .WillOnce(Return(1));

    EXPECT_CALL(*pMockEvent, waitEvent(_, _))
            .Times(1)
            .WillOnce(Return(0));

    UsbEventObserver<SameThreadPolicy> obs(std::move(upMockEvent));

    obs.startEventWait();
    obs.startEventWait();
}

TEST_F(UsbEventObserverTest, onEvent_BadMessage)
{
    mock_Event* pMockEvent = new mock_Event();
    std::unique_ptr<IEvent> upMockEvent(pMockEvent);
    char buf[] = "Bad Message Event";

    EXPECT_CALL(*pMockEvent, init())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(1));

    EXPECT_CALL(*pMockEvent, waitEvent(_, _))
            .Times(AtLeast(1))
            .WillOnce(DoAll(StrCpyToArg0(buf), Return(sizeof(buf))))
            .WillRepeatedly(DoAll(StrCpyToArg0(buf), Return(0)));

    UsbEventObserver<SameThreadPolicy> obs(std::move(upMockEvent));

    mCallbackFlag = false;
    obs.setUsbErrorCallback([this](std::string)
    {
        mCallbackFlag = true;
    });

    obs.startEventWait();

    EXPECT_EQ(mCallbackFlag, false);
}

TEST_F(UsbEventObserverTest, onEvent_GoodMessage)
{
    mock_Event* pMockEvent = new mock_Event();
    std::unique_ptr<IEvent> upMockEvent(pMockEvent);
    char buf[] = "offline@/devices/soc/7600000.hsusb/7600000.dwc3/xhci-hcd.0.auto/usb1 ACTION=offline DEVPATH=/devices/soc/7600000.hsusb/7600000.dwc3/xhci-hcd.0.auto/usb1 SUBSYSTEM=usb USB_DEVICE_ERROR=Device_Class_Not_Supported MAJOR=189 MINOR=0 DEVNAME=bus/usb/001/001 DEVTYPE=usb_device DRIVER=usb PRODUCT=1d6b/2/404 TYPE=9/0/1 BUSNUM=001 DEVNUM=001 SEQNUM=5101";

    EXPECT_CALL(*pMockEvent, init())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(1));

    EXPECT_CALL(*pMockEvent, waitEvent(_, _))
            .Times(AtLeast(1))
            .WillOnce(DoAll(StrCpyToArg0(buf), Return(sizeof(buf))))
            .WillRepeatedly(DoAll(StrCpyToArg0(buf), Return(0)));

    UsbEventObserver<SameThreadPolicy> obs(std::move(upMockEvent));

    mCallbackFlag = false;
    obs.setUsbErrorCallback([this](std::string)
    {
        mCallbackFlag = true;
    });

    obs.startEventWait();

    EXPECT_EQ(mCallbackFlag, true);
}

} // usbcomplianceservice
} // ahu
} // mitsubishielectric
} // com
