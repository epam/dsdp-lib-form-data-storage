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

package com.epam.digital.data.platform.storage.context.factory;

import com.epam.digital.data.platform.client.ExternalContextService;
import com.epam.digital.data.platform.integration.idm.service.IdmService;
import com.epam.digital.data.platform.storage.context.model.ApplicationContextType;
import com.epam.digital.data.platform.storage.context.repository.ApplicationContextRepository;
import com.epam.digital.data.platform.storage.context.repository.impl.MongoStepsContextRepository;
import com.epam.digital.data.platform.storage.context.repository.impl.MongoVarsContextRepository;
import com.epam.digital.data.platform.storage.context.service.ApplicationContextService;

import java.util.EnumMap;

/**
 * The factory for creation application context services based on external context repository
 */
public class ApplicationContextServiceFactory {

  public ApplicationContextService applicationExternalContextService(ExternalContextService service, IdmService idmService) {
    var repositories = new EnumMap<ApplicationContextType, ApplicationContextRepository>(ApplicationContextType.class);
    repositories.put(ApplicationContextType.VARS, new MongoVarsContextRepository(service, idmService));
    repositories.put(ApplicationContextType.STEPS, new MongoStepsContextRepository(service, idmService));
    return new ApplicationContextService(repositories);
  }
}