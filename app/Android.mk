#
# Copyright (C) 2016-2018 Fairphone B.V.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

LOCAL_PATH := $(call my-dir)

#
# Build app code.
#
include $(CLEAR_VARS)

LOCAL_MODULE_TAGS := optional

LOCAL_SRC_FILES := $(call all-java-files-under, src/main/java)

LOCAL_STATIC_ANDROID_LIBRARIES := \
    androidx.appcompat_appcompat \
    androidx.localbroadcastmanager_localbroadcastmanager \
    androidx.preference_preference \

LOCAL_JAVA_LIBRARIES := android-common \
    com.fairphone.hiccup \

LOCAL_STATIC_JAVA_LIBRARIES :=  \
    androidx.annotation_annotation \
    hccompress \
    hcokhttp \
    hcokio \

LOCAL_MANIFEST_FILE = src/main/AndroidManifest.xml
LOCAL_USE_AAPT2 := false
LOCAL_AAPT_FLAGS := --auto-add-overlay
LOCAL_AAPT_FLAGS += --extra-packages android.support.v7.appcompat --extra-packages android.support.compat

LOCAL_RESOURCE_DIR := \
    frameworks/support/v7/appcompat/res \
    $(LOCAL_PATH)/src/main/res

# Build against SetupWizard module
include frameworks/opt/setupwizard/library/common-platform-deprecated.mk

LOCAL_PACKAGE_NAME := Hiccup

LOCAL_PRIVATE_PLATFORM_APIS := true

LOCAL_CERTIFICATE := platform

LOCAL_PROGUARD_FLAG_FILES := proguard-rules.pro

include $(BUILD_PACKAGE)

#
# Add prebuilt jar
#
include $(CLEAR_VARS)
LOCAL_PREBUILT_STATIC_JAVA_LIBRARIES := \
    hccompress:libs/commons-compress-1.8.1.jar \
    hcokhttp:libs/okhttp-3.4.0-RC1.jar \
    hcokio:libs/okio-1.9.0.jar

include $(BUILD_MULTI_PREBUILT)
