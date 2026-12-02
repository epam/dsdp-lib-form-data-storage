/*
 * Copyright 2021 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.epam.digital.data.platform.storage.form.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FormDataKeyProviderImpl Tests")
class FormDataKeyProviderImplTest {

  private FormDataKeyProviderImpl formDataKeyProvider;

  @BeforeEach
  void setUp() {
    formDataKeyProvider = new FormDataKeyProviderImpl();
  }

  @Test
  @DisplayName("Should generate task form data key")
  void testGenerateKey() {
    String taskDefinitionKey = "myTask";
    String processInstanceId = "proc-123";

    String result = formDataKeyProvider.generateKey(taskDefinitionKey, processInstanceId);

    assertEquals("process/proc-123/task/myTask", result);
  }

  @Test
  @DisplayName("Should generate start form key")
  void testGenerateStartFormKey() {
    String processDefinitionKey = "myProcess";
    String uuid = "uuid-456";

    String result = formDataKeyProvider.generateStartFormKey(processDefinitionKey, uuid);

    assertEquals("process-definition/myProcess/start-form/uuid-456", result);
  }

  @Test
  @DisplayName("Should generate key for external system")
  void testGenerateKeyForExternalSystem() {
    String processDefinitionKey = "myProcess";
    String uuid = "uuid-789";

    String result = formDataKeyProvider.generateKeyForExternalSystem(processDefinitionKey, uuid);

    assertEquals("lowcode_myProcess_start_form_uuid-789", result);
  }

  @Test
  @DisplayName("Should get key prefix by process instance id")
  void testGetKeyPrefixByProcessInstanceId() {
    String processInstanceId = "proc-999";

    String result = formDataKeyProvider.getKeyPrefixByProcessInstanceId(processInstanceId);

    assertEquals("process/proc-999/", result);
  }

  @Test
  @DisplayName("Should get system signature key prefix")
  void testGetSystemSignatureKeyPrefix() {
    String processInstanceId = "proc-111";

    String result = formDataKeyProvider.getSystemSignatureKeyPrefix(processInstanceId);

    assertEquals("lowcode_proc-111", result);
  }

  @Test
  @DisplayName("Should generate system signature key")
  void testGenerateSystemSignatureKey() {
    String rootProcessInstanceId = "root-222";
    String processInstanceId = "proc-222";

    String result = formDataKeyProvider.generateSystemSignatureKey(rootProcessInstanceId,
        processInstanceId);

    assertEquals("lowcode_root-222_proc-222_system_signature_ceph_key", result);
  }

  @Test
  @DisplayName("Should generate batch system signature key")
  void testGenerateBatchSystemSignatureKey() {
    String processInstanceId = "proc-333";
    Integer elemIndex = 5;

    String result = formDataKeyProvider.generateBatchSystemSignatureKey(processInstanceId, elemIndex);

    assertEquals("lowcode_proc-333_system_signature_ceph_key_5", result);
  }
}
