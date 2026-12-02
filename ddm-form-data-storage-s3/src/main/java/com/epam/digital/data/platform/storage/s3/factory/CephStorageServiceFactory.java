/*
 * Copyright 2026 EPAM Systems.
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

package com.epam.digital.data.platform.storage.s3.factory;

import com.epam.digital.data.platform.integration.ceph.factory.CephS3Factory;
import com.epam.digital.data.platform.integration.ceph.service.CephService;
import com.epam.digital.data.platform.storage.form.impl.FormDataKeyProviderImpl;
import com.epam.digital.data.platform.storage.s3.config.CephStorageConfiguration;
import com.epam.digital.data.platform.storage.s3.repository.CephFormDataRepository;
import com.epam.digital.data.platform.storage.s3.repository.FormDataRepository;
import com.epam.digital.data.platform.storage.s3.service.CephFormDataStorageService;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

/**
 * The factory for creation form data storage services based on ceph repository
 */
@RequiredArgsConstructor
public class CephStorageServiceFactory {

  private final JsonMapper jsonMapper;
  private final CephS3Factory cephFactory;

  public CephFormDataStorageService cephformDataStorageService(CephStorageConfiguration config) {
    return CephFormDataStorageService.builder()
      .repository(cephFormDataRepository(config))
      .keyProvider(new FormDataKeyProviderImpl())
      .build();
  }

  private FormDataRepository cephFormDataRepository(CephStorageConfiguration config) {
    return CephFormDataRepository.builder()
      .cephBucketName(config.getBucket())
      .cephService(cephServiceS3(config))
      .jsonMapper(jsonMapper)
      .build();
  }

  private CephService cephServiceS3(CephStorageConfiguration config) {
    return cephFactory.createCephService(config.getHttpEndpoint(), config.getAccessKey(),
      config.getSecretKey());
  }
}