/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "utils.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

MutexSync::MutexSync()
    : flag_(false)
{
}

void MutexSync::wait(std::chrono::duration<double> wait_for)
{
    std::unique_lock<std::mutex> lk(mutex_);
    if (wait_for == std::chrono::duration<double>(0)) {
        if (!flag_) {
            variable_.wait(lk, [&]() { return flag_; });
        }
        flag_ = false;
    }
    else {
        variable_.wait_for(lk, wait_for);
    }
}

void MutexSync::release()
{
    flag_ = true;
    variable_.notify_all();
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
