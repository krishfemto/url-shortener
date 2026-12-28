package com.krishna.urlshortener.service;

import com.krishna.urlshortener.entity.UrlMapping;
import com.krishna.urlshortener.exception.UrlNotFoundException;
import com.krishna.urlshortener.repository.UrlMappingRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UrlShortenerServiceTest {
    private final UrlMappingRepository repository = mock(UrlMappingRepository.class);
    private final UrlShortenerService service = new UrlShortenerService(repository);

    @Test
    void expiredLinkIsNotResolvedOrCounted() {
        when(repository.findByShortCode("expired")).thenReturn(Optional.of(
                UrlMapping.builder().originalUrl("https://example.com")
                        .expiresAt(LocalDateTime.now().minusDays(1)).build()));
        assertThrows(UrlNotFoundException.class, () -> service.resolveUrl("expired"));
        verify(repository, never()).incrementClickCount("expired");
    }

    @Test
    void validLinkResolvesFromDatabaseAndCache() {
        when(repository.findByShortCode("valid01")).thenReturn(Optional.of(
                UrlMapping.builder().originalUrl("https://example.com")
                        .expiresAt(LocalDateTime.now().plusDays(1)).build()));
        assertEquals("https://example.com", service.resolveUrl("valid01"));
        assertEquals("https://example.com", service.resolveUrl("valid01"));
        verify(repository, times(1)).findByShortCode("valid01");
        verify(repository, times(2)).incrementClickCount("valid01");
    }

    @Test
    void cachedLinkRetainsItsExpiration() throws Exception {
        var cacheField = UrlShortenerService.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        var cachedLinkClass = Class.forName(UrlShortenerService.class.getName() + "$CachedLink");
        var constructor = cachedLinkClass.getDeclaredConstructor(String.class, LocalDateTime.class);
        constructor.setAccessible(true);
        @SuppressWarnings("unchecked")
        var cache = (java.util.Map<String, Object>) cacheField.get(service);
        cache.put("cached1", constructor.newInstance("https://example.com", LocalDateTime.now().minusDays(1)));
        assertThrows(UrlNotFoundException.class, () -> service.resolveUrl("cached1"));
        verifyNoInteractions(repository);
        assertFalse(cache.containsKey("cached1"));
    }
}
