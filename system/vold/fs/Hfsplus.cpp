/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include <sys/mount.h>

#include <android-base/logging.h>
#include <android-base/stringprintf.h>

#include <logwrap/logwrap.h>

#include "Hfsplus.h"
#include "Utils.h"

using android::base::StringPrintf;

namespace android {
namespace vold {
namespace hfsplus {

bool IsSupported() {
    return IsFilesystemSupported("hfsplus");
}

status_t Check(const std::string &source) {
    LOG(INFO) << "Check OK";
    return 0;
}

status_t Mount(const std::string &source, const std::string &target,
               int ownerUid, int ownerGid, int permMask) {
    auto mountData = android::base::StringPrintf("uid=%d,gid=%d,umask=%o",
                                                ownerUid, ownerGid, permMask);
    unsigned long mountFlags = MS_NOEXEC | MS_NOSUID | MS_NODEV;

    LOG(INFO) << "Mounting HFS+ volume with such options: " << mountData;
    int res = mount(source.c_str(), target.c_str(), "hfsplus", mountFlags, mountData.c_str());
    if (res == 0) {
        LOG(INFO) << "Successfully mount HFS+ volume " << source << " to " << target;
        return 0;
    } else {
        LOG(ERROR) << "Failed to mount HFS+ volume " << source << ", err = " << res;
        errno = EIO;
        return -1;
    }
}

status_t Format(const std::string &source) {
    LOG(ERROR) << "Format is not supported for Read-only partition";
    errno = EIO;
    return -1;
}
}  // namespace hfsplus
}  // namespace vold
}  // namespace android
