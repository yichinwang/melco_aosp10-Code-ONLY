/*
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <pthread.h>
#include <chrono>
#include <thread>
#include <unistd.h>
#include <hidl/HidlSupport.h>
#include "logger.h"
#include <cutils/properties.h>
#include "bluetooth_address.h"
#include <utils/Log.h>
#include <signal.h>
#include "state_info.h"
#include "lpm_state.h"
#ifdef LOG_TAG
#undef LOG_TAG
#endif
#define LOG_TAG "vendor.qti.bluetooth@1.0-lpm_state"

namespace {

using android::hardware::bluetooth::V1_0::implementation::LpmState;

std::mutex init_mutex_;

}

namespace android {
namespace hardware {
namespace bluetooth {
namespace V1_0 {
namespace implementation {

using ::android::hardware::hidl_vec;

PowerManager*     LpmState::power_manager_  = NULL;
HciUartTransport* LpmState::uart_transport_ = NULL;
int               LpmState::fd_transport_   = -1;

void LpmState::Init(HciUartTransport* transport, PowerManager* power_manager)
{
  ALOGD("%s", __func__);
  std::unique_lock<std::mutex> guard(init_mutex_);

  power_manager_  = power_manager;
  uart_transport_ = transport;
  fd_transport_   = transport->GetCtrlFd();
}

LpmState::LpmState()
{
  //nothing to do.
}

void LpmState::CleanUp()
{
  // lock is required incase of multiple binder threads
  std::unique_lock<std::mutex> guard(init_mutex_);
  ALOGD("%s", __func__);

  power_manager_  = NULL;
  uart_transport_ = NULL;
  fd_transport_   = -1;
}

bool LpmState::IsBleOffloadEnabled()
{
  int ret = 0;
  char value[PROPERTY_VALUE_MAX] = { '\0' };

  ret = property_get(BLUETOOTH_BLE_OFFLOAD_PROPERTY, value, "false");

  if (ret >= 0 && !strcmp(value, "true")) {
    return true;
  }
  return false;
}

bool LpmState::IsSleep()
{
  return (GetLpmState() == HOST_SLEEP);
}

LpmStateType LpmState::GetLpmState()
{
  int ret = 0;
  char value[PROPERTY_VALUE_MAX] = { '\0' };

  LpmStateType state = HOST_INIT;

  ret = property_get(BLUETOOTH_LPM_STATE_PROPERTY, value, NULL);

  if (ret <= 0) {
    ALOGD("BLUETOOTH_LPM_STATE_PROPERTY not set, so using default value.");
    state = HOST_INIT;
  } else {
    ALOGD("BLUETOOTH_LPM_STATE_PROPERTY is %s", value);
    if (!strncasecmp(value, "sleep", sizeof("sleep"))) {
      state = HOST_SLEEP;
    } else if (!strncasecmp(value, "wakeup", sizeof("wakeup"))) {
      state = HOST_WAKEUP;
    } else {
      ALOGD("BLUETOOTH_LPM_STATE_PROPERTY not set, so default value.");
      state = HOST_INIT;
    }
  }
  return state;
}

int LpmState::SendLpmStateVsCmd(int state)
{
  ALOGD("%s: state is %d", __func__, state);

  int size, err = -1;
  unsigned char cmd[] = {0x01, 0x38, 0xFC, 0x02, 0x03, 0x01};

  if (!IsBleOffloadEnabled() || !IsSleep()) {
    ALOGW("%s: Ble offload disabled or system not sleep", __func__);
    return err;
  }

  size = HCI_CMD_IND + HCI_COMMAND_HDR_SIZE + HOST_STATE_CMD_LEN;

  /* 0: wake cmd; 1: sleep cmd */
  if (state == HOST_WAKEUP) cmd[5] = 0x00;

  err = uart_transport_->UartWrite(cmd, size);

  if (err != size) {
    ALOGE("%s: Send failed with err value: %d", __func__, err);
    err = -1;
    power_manager_->SetPower(false);
  }

  return err;
}

int LpmState::ReadNewHciEventWithTimer(unsigned char* buf, int size)
{
  int retval;
  unsigned char protocol_byte = 0;
  unsigned char hdr[BT_EVT_HDR_SIZE] = {0};
  unsigned char packet_len;
  unsigned short tot_len;
  fd_set set;
  struct timeval timeout;

  ALOGD("%s:", __func__);

  if (size < 0) {
    ALOGE("%s: Invalid size: %d\n", __func__, size);
    return -1;
  }

  FD_ZERO(&set);
  FD_SET(fd_transport_, &set);

  /* timer value */
  timeout.tv_sec = 1;  /* in second */
  timeout.tv_usec = 0; /* in usecond */

  do {
    retval = select(fd_transport_ + 1, &set, NULL, NULL, &timeout);
    if(retval <= 0) {
      ALOGE("%s timer is expired(1)", __func__);
      return -1;
    }

    if (FD_ISSET(fd_transport_, &set))
      retval = uart_transport_->Read(&protocol_byte, 1);
    if (retval < 0) {
      ALOGE("%s: read error", __func__);
      return -1;
    }

    if (protocol_byte == LOG_BT_EVT_PACKET_TYPE) {
      ALOGD("%s: protocol_byte is %d", __func__, protocol_byte);
      break;
    } else {
      ALOGW("%s: Got an invalid proto byte: %x", __func__, protocol_byte);
    }
  } while (1);

  retval = select(fd_transport_ + 1, &set, NULL, NULL, &timeout);
  if(retval <= 0) {
    ALOGE("%s timer is expired(2)", __func__);
    return -1;
  }

  if (FD_ISSET(fd_transport_, &set))
    retval = uart_transport_->Read(hdr, BT_EVT_HDR_SIZE);
  if (retval < 0) {
    ALOGE("%s:error in reading hdr: %d", __func__, retval);
    return -1;
  }
  ALOGV("read scucesssssfully HDR");
  packet_len = hdr[BT_EVT_HDR_LEN_OFFSET];
  ALOGV("packet_len: %d\n", packet_len);

  buf[0] = protocol_byte;
  memcpy(buf + 1, hdr, BT_EVT_HDR_SIZE);

  retval = select(fd_transport_ + 1, &set, NULL, NULL, &timeout);
  if(retval <= 0) {
    ALOGE("%s timer is expired(3)",__FUNCTION__);
    return -1;
  }

  if (FD_ISSET(fd_transport_, &set))
    retval = uart_transport_->Read(buf + BT_EVT_HDR_SIZE + 1, packet_len);
  if (retval < 0) {
    ALOGE("%s:error in reading buf: %d", __func__, retval);
    retval = -1;
    return retval;
  }
  tot_len = packet_len + BT_EVT_HDR_SIZE + 1;
  ALOGV("read scucesssssfully payload: tot_len: %d", tot_len);
  return tot_len;
}

} // namespace implementation
} // namespace V1_0
} // namespace bluetooth
} // namespace hardware
} // namespace android
