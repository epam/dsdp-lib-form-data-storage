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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.client.ExternalContextService;
import com.epam.digital.data.platform.integration.idm.service.IdmService;
import com.epam.digital.data.platform.storage.context.repository.ApplicationContextRepository;
import com.epam.digital.data.platform.storage.context.repository.impl.MongoStepsContextRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

@ExtendWith(MockitoExtension.class)
class MongoStepsContextRepositoryTest {

  private static final String TOKEN = "token";

  @Mock
  ExternalContextService service;
  @Mock
  IdmService idmService;

  ApplicationContextRepository repository;

  @BeforeEach
  void setUp() {
    repository = new MongoStepsContextRepository(service, idmService);
    when(idmService.getClientAccessToken()).thenReturn(TOKEN);
  }

  @Test
  void getAllShouldDelegateToService() {
    String contextId = "ctx-3";
    Map<String, Object> steps = Map.of("A", "string", "B", "stringPlain");

    when(service.getAllSteps(contextId, TOKEN)).thenReturn(steps);

    Map<String, Object> result = repository.getAll(contextId);

    assertEquals(steps, result);
    verify(service, times(1)).getAllSteps(contextId, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteShouldReturnTrueWhenServiceReturnsTrue() {
    String contextId = "ctx";
    String key = "entry";
    when(service.deleteStep(contextId, key, TOKEN)).thenReturn(Boolean.TRUE);

    boolean deleted = repository.delete(contextId, key);

    assertTrue(deleted);
    verify(service).deleteStep(contextId, key, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteShouldReturnFalseWhenServiceReturnsFalseOrNull() {
    String contextId1 = "ctx1";
    String key1 = "entry1";
    String contextId2 = "ctx2";
    String key2 = "entry2";
    when(service.deleteStep(contextId1, key1, TOKEN)).thenReturn(Boolean.FALSE);
    when(service.deleteStep(contextId2, key2, TOKEN)).thenReturn(null);

    assertFalse(repository.delete(contextId1, key1));
    assertFalse(repository.delete(contextId2, key2));

    verify(service).deleteStep(contextId1, key1, TOKEN);
    verify(service).deleteStep(contextId2, key2, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteAllShouldReturnTrueWhenServiceReturnsTrue() {
    String contextId = "ctx";
    when(service.deleteStepsContext(contextId, TOKEN)).thenReturn(Boolean.TRUE);

    boolean deletedAll = repository.deleteAll(contextId);

    assertTrue(deletedAll);
    verify(service).deleteStepsContext(contextId, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteAllShouldReturnFalseWhenServiceReturnsFalseOrNull() {
    String ctx1 = "ctx1";
    String ctx2 = "ctx2";

    when(service.deleteStepsContext(ctx1, TOKEN)).thenReturn(Boolean.FALSE);
    when(service.deleteStepsContext(ctx2, TOKEN)).thenReturn(null);

    assertFalse(repository.deleteAll(ctx1));
    assertFalse(repository.deleteAll(ctx2));

    verify(service).deleteStepsContext(ctx1, TOKEN);
    verify(service).deleteStepsContext(ctx2, TOKEN);
    verifyNoMoreInteractions(service);
  }
}