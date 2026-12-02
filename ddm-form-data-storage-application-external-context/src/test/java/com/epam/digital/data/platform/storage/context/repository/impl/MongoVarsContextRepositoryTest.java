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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.client.ExternalContextService;
import com.epam.digital.data.platform.integration.idm.service.IdmService;
import java.util.Map;
import java.util.Optional;

import com.epam.digital.data.platform.storage.context.repository.ApplicationContextRepository;
import com.epam.digital.data.platform.storage.context.repository.impl.MongoVarsContextRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MongoVarsContextRepositoryTest {

  private static final String TOKEN = "token";

  @Mock
  private ExternalContextService service;
  @Mock
  IdmService idmService;
  private ApplicationContextRepository repository;

  @BeforeEach
  void setUp() {
    repository = new MongoVarsContextRepository(service, idmService);
    when(idmService.getClientAccessToken()).thenReturn(TOKEN);
  }

  @Test
  void putShouldDelegateToService() {
    String contextId = "ctx-1";
    String entryName = "var-A";
    Map<String, Object> value = Map.of("key", "val");

    repository.put(contextId, entryName, value);

    verify(service, times(1)).putVar(eq(contextId), eq(entryName), any(), eq(TOKEN));
    verifyNoMoreInteractions(service);
  }

  @Test
  void getShouldReturnEmptyWhenServiceReturnsEmpty() {
    String contextId = "ctx-2";
    String entryName = "var-B";

    when(service.getVar(contextId, entryName, TOKEN)).thenReturn(Optional.empty());

    Optional<Object> result = repository.get(contextId, entryName);

    assertTrue(result.isEmpty());
    verify(service, times(1)).getVar(contextId, entryName, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void getShouldReturnDecodedValue() {
    String contextId = "ctx-2";
    String entryName = "var-B";
    when(service.getVar(contextId, entryName, TOKEN)).thenReturn(Optional.of("decoded-value"));

    Optional<Object> result = repository.get(contextId, entryName);

    assertTrue(result.isPresent());
    assertEquals("decoded-value", result.get());
    verify(service, times(1)).getVar(contextId, entryName, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void getAllShouldDelegateToService() {
    String contextId = "ctx-3";
    Map<String, Object> vars = Map.of("A", "string", "B", "stringPlain");

    when(service.getAllVars(contextId, TOKEN)).thenReturn(vars);

    Map<String, Object> result = repository.getAll(contextId);

    assertEquals(vars, result);
    verify(service, times(1)).getAllVars(contextId, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteShouldReturnTrueWhenServiceReturnsTrue() {
    String ctx = "ctx";
    String entry = "entry";

    when(service.deleteVar(ctx, entry, TOKEN)).thenReturn(Boolean.TRUE);

    boolean deleted = repository.delete(ctx, entry);

    assertTrue(deleted);
    verify(service).deleteVar(ctx, entry, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteShouldReturnFalseWhenServiceReturnsFalseOrNull() {
    String ctx1 = "ctx1";
    String entry1 = "entry1";
    String ctx2 = "ctx2";
    String entry2 = "entry2";

    when(service.deleteVar(ctx1, entry1, TOKEN)).thenReturn(Boolean.FALSE);
    when(service.deleteVar(ctx2, entry2, TOKEN)).thenReturn(null);

    assertFalse(repository.delete(ctx1, entry1));
    assertFalse(repository.delete(ctx2, entry2));

    verify(service).deleteVar(ctx1, entry1, TOKEN);
    verify(service).deleteVar(ctx2, entry2, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteAllShouldReturnTrueWhenServiceReturnsTrue() {
    String ctx = "ctx";

    when(service.deleteVarsContext(ctx, TOKEN)).thenReturn(Boolean.TRUE);

    boolean deletedAll = repository.deleteAll(ctx);

    assertTrue(deletedAll);
    verify(service).deleteVarsContext(ctx, TOKEN);
    verifyNoMoreInteractions(service);
  }

  @Test
  void deleteAllShouldReturnFalseWhenServiceReturnsFalseOrNull() {
    String ctx1 = "ctx1";
    String ctx2 = "ctx2";

    when(service.deleteVarsContext(ctx1, TOKEN)).thenReturn(Boolean.FALSE);
    when(service.deleteVarsContext(ctx2, TOKEN)).thenReturn(null);

    assertFalse(repository.deleteAll(ctx1));
    assertFalse(repository.deleteAll(ctx2));

    verify(service).deleteVarsContext(ctx1, TOKEN);
    verify(service).deleteVarsContext(ctx2, TOKEN);
    verifyNoMoreInteractions(service);
  }
}