/*
  This file is licensed to You under the Apache License, Version 2.0
  (the "License"); you may not use this file except in compliance with
  the License.  You may obtain a copy of the License at

  http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/
package org.xmlunit.testutil;

import java.lang.reflect.Method;

public class JavaVersionSupport {

    private static final int javaVersion;

    static {
        int version = 0;
        try {
            Method versionMethod = null;
            try {
                Class<?> runtime = Class.forName("java.lang.Runtime");
                // introduced with Java 9
                versionMethod = runtime.getMethod("version", new Class[0]);
            } catch (NoSuchMethodException t) {
                version = 8;
            }

            if (version == 0) {
                Object versionObject = versionMethod.invoke(null , new Object[0]);
                Method featureMethod = versionObject.getClass().getMethod("feature", new Class[0]);
                Object feature = featureMethod.invoke(versionObject, new Object[0]);
                version = (int) feature;
            }
        } catch (Throwable t) {
        }
        javaVersion = version;
    }

    public static boolean isAtLeastJavaVersion(int expectedVersion) {
        return javaVersion >= expectedVersion;
    }
}
