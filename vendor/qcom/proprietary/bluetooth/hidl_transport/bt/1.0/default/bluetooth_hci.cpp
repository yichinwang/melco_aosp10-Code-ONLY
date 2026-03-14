/*
 * Copyright (c) 2017 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 *
 * Not a Contribution.
 * Apache license notifications and license are retained
 * for attribution purposes only.
 */
//
// Copyright 2016 The Android Open Source Project
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
// http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
//

#include <utils/Log.h>
#include <dlfcn.h>
#include <android-base/logging.h>
#include "bluetooth_hci.h"
#include "bluetooth_hci_api.h"
#include "bluetooth_address.h"

#ifdef LOG_TAG
#undef LOG_TAG
#endif
#define LOG_TAG "vendor.qti.bluetooth@1.0-bluetooth_hci"

namespace android {
namespace hardware {
namespace bluetooth {
namespace V1_0 {
namespace implementation {

#ifdef ENABLE_QCSR_BT
static const hidl_interface_t* bluecore_hci_iface = nullptr;

static int load_bluecore_hidl_impl(const hidl_interface_t** interface) {
  const char* sym = BLUECORE_HIDL_INTERFACE_STRING;
  hidl_interface_t* itf = nullptr;

  void* handle = dlopen(BLUECORE_HIDL_IMPL_LIB_NAME, RTLD_NOW);
  if (!handle) {
    const char* err_str = dlerror();
    ALOGE("failed to load Bluecore HIDL implementation library, error= %s",
               (err_str ? err_str : "error unknown"));
    goto error;
  }

  // Get the address of the hidl_interface_t.
  itf = (hidl_interface_t*)dlsym(handle, sym);
  if (!itf) {
    ALOGE(": failed to load symbol from Bluecore HIDL implementation library %s", sym);
    goto error;
  }

  // Success.
  ALOGI("loaded Bluecore HIDL interface handle");
  *interface = itf;
  return 0;

error:
  *interface = NULL;
  if (handle) dlclose(handle);

  return -EINVAL;
}
#endif

BluetoothHci::BluetoothHci()
  : deathRecipient(new BluetoothDeathRecipient(this))
{
#ifdef ENABLE_QCSR_BT
  if (bluecore_hci_iface == nullptr) {
    load_bluecore_hidl_impl((hidl_interface_t const**)&bluecore_hci_iface);
  }
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->newInstance();
#endif
}

BluetoothHci::~BluetoothHci()
{
#ifdef ENABLE_QCSR_BT
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->deleteInstance();
  bluecore_hci_iface = nullptr;
#endif
}

Return<void> BluetoothHci::initialize(
  const ::android::sp<IBluetoothHciCallbacks>& cb)
{
#ifdef ENABLE_QCSR_BT
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->initialize(cb);
  if (cb != nullptr)
    cb->linkToDeath(deathRecipient, 0);
#else
  ALOGW("BluetoothHci::initialize()");
  ::android::sp<IBluetoothHciCallbacks> event_cb_tmp;
  event_cb_tmp = cb;
  bool rc = DataHandler::Init( TYPE_BT,
    [this, event_cb_tmp](bool status) {
      if (event_cb_ != event_cb_tmp && event_cb_tmp != nullptr) {
        /* If ANT/FM already enabled BT SoC, we will
         * reach this point, so set the callback correctly to send
         * callback to relevant client for sending proper status
         */
        ALOGI("%s: Set callback correctly to the relevant client for sending "
                "proper status as ANT/FM has already enabled SoC", __func__);
        event_cb_ = event_cb_tmp;
        event_cb_tmp->linkToDeath(deathRecipient, 0);
      }
      if (event_cb_ != nullptr) {
        auto hidl_client_status = event_cb_->initializationComplete(
          status ? Status::SUCCESS : Status::INITIALIZATION_ERROR);
        if(!hidl_client_status.isOk()) {
          ALOGE("Client dead, callback initializationComplete failed");
        }
      }
    },
    [this](HciPacketType type, const hidl_vec<uint8_t> *packet) {
      DataHandler *data_handler = DataHandler::Get();
      if (event_cb_ == nullptr) {
        ALOGE("BluetoothHci: event_cb_ is null");
        if (data_handler)
          data_handler->SetClientStatus(false, TYPE_BT);
        return;
      }
      /* Skip calling client callback when client is dead */
      if(data_handler && (data_handler->GetClientStatus(TYPE_BT) == false)) {
        ALOGV("%s: Skip calling client callback when client is dead", __func__);
        return;
      }
      Logger::Get()->UpdateRxTimeStamp();
      switch (type) {
        case HCI_PACKET_TYPE_EVENT:
        {
#ifdef DUMP_RINGBUF_LOG
          Logger::Get()->UpdateRxEventTag(RX_PRE_STACK_EVT_CALL_BACK);
#endif
          auto hidl_client_status = event_cb_->hciEventReceived(*packet);
          if(!hidl_client_status.isOk()) {
            ALOGE("Client dead, callback hciEventReceived failed");
            if (data_handler)
              data_handler->SetClientStatus(false, TYPE_BT);
          }
#ifdef DUMP_RINGBUF_LOG
          Logger::Get()->UpdateRxEventTag(RX_POST_STACK_EVT_CALL_BACK);
#endif
        }
        break;
        case HCI_PACKET_TYPE_ACL_DATA:
        {
#ifdef DUMP_RINGBUF_LOG
          Logger::Get()->UpdateRxEventTag(RX_PRE_STACK_ACL_CALL_BACK);
#endif
          auto hidl_client_status = event_cb_->aclDataReceived(*packet);
          if(!hidl_client_status.isOk()) {
            ALOGE("Client dead, callback aclDataReceived failed");
            if (data_handler)
              data_handler->SetClientStatus(false, TYPE_BT);
          }
#ifdef DUMP_RINGBUF_LOG
          Logger::Get()->UpdateRxEventTag(RX_POST_STACK_ACL_CALL_BACK);
#endif
        }
        break;
        default:
          ALOGE("%s Unexpected event type %d", __func__, type);
          break;
      }
    });
  if (!rc && (cb != nullptr)) {
    auto hidl_client_status = cb->initializationComplete(Status::INITIALIZATION_ERROR);
    if(!hidl_client_status.isOk()) {
      ALOGE("Client dead, callback initializationComplete failed");
    }
    ALOGE("BluetoothHci: error INITIALIZATION_ERROR");
  } else if (rc && event_cb_ != cb && (cb != nullptr)) {
     /* BT client is valid, set callback pointer now. Status of
      * enablement would be broadcasted via the callback.
      */
     ALOGI("%s: Setting callback pointer as BT client is valid", __func__);
     event_cb_ = cb;
     cb->linkToDeath(deathRecipient, 0);
  }
#endif
  return Void();
}

Return<void> BluetoothHci::close()
{
#ifdef ENABLE_QCSR_BT
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->close();
#else
  ALOGW("BluetoothHci::close()");
  if (event_cb_ != nullptr) event_cb_->unlinkToDeath(deathRecipient);
  DataHandler::CleanUp(TYPE_BT);
  ALOGW("BluetoothHci::close, finish cleanup");
#endif
  return Void();
}

Return<void> BluetoothHci::sendHciCommand(const hidl_vec<uint8_t>& command)
{
#ifdef ENABLE_QCSR_BT
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->sendHciCommand(command);
#else
  sendDataToController(HCI_PACKET_TYPE_COMMAND, command);
#endif
  return Void();
}

Return<void> BluetoothHci::sendAclData(const hidl_vec<uint8_t>& data)
{
#ifdef ENABLE_QCSR_BT
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->sendAclData(data);
#else
  sendDataToController(HCI_PACKET_TYPE_ACL_DATA, data);
#endif
  return Void();
}

Return<void> BluetoothHci::sendScoData(const hidl_vec<uint8_t>& data)
{
#ifdef ENABLE_QCSR_BT
  CHECK(bluecore_hci_iface);
  bluecore_hci_iface->sendScoData(data);
#else
  sendDataToController(HCI_PACKET_TYPE_SCO_DATA, data);
#endif
return Void();
}

void BluetoothHci::sendDataToController(HciPacketType type,
                                        const hidl_vec<uint8_t>& data)
{
  DataHandler *data_handler = DataHandler::Get();

  if(data_handler != nullptr) {
    data_handler->SendData(TYPE_BT, type, data.data(), data.size());
  }
}

// Methods from ::android::hidl::base::V1_0::IBase follow.

IBluetoothHci* HIDL_FETCH_IBluetoothHci(const char* /* name */)
{
  return new BluetoothHci();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace bluetooth
}  // namespace hardware
}  // namespace android
