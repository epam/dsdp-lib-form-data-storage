/*
 * Copyright 2025 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.epam.digital.data.platform.storage.context.repository.impl;

import com.epam.digital.data.platform.client.ExternalContextService;
import com.epam.digital.data.platform.integration.idm.service.IdmService;
import java.util.Map;
import java.util.Optional;

import com.epam.digital.data.platform.storage.context.repository.ApplicationContextRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class MongoVarsContextRepository implements ApplicationContextRepository {

  private final ExternalContextService service;
  private final IdmService idmService;

  @Override
  public <T> void put(@NonNull String contextId,
                      @NonNull String entryName,
                      @Nullable T value) {
    service.putVar(contextId, entryName, value, idmService.getClientAccessToken());
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> get(@NonNull String contextId, @NonNull String entryName) {
    return (Optional<T>) service.getVar(contextId, entryName, idmService.getClientAccessToken());
  }

  @Override
  public Map<String, Object> getAll(@NonNull String contextId) {
    return service.getAllVars(contextId, idmService.getClientAccessToken());
  }

  @Override
  public boolean delete(@NonNull String contextId,
                        @NonNull String entryName) {
    return Boolean.TRUE.equals(service.deleteVar(contextId, entryName, idmService.getClientAccessToken()));
  }

  @Override
  public boolean deleteAll(@NonNull String contextId) {
    return Boolean.TRUE.equals(service.deleteVarsContext(contextId, idmService.getClientAccessToken()));
  }

  @Override
  public boolean exists(@NonNull String contextId, @NonNull String entryName) {
    return get(contextId, entryName).isPresent();
  }
}