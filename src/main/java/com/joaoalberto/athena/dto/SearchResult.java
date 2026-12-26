package com.joaoalberto.athena.dto;

import java.util.List;

/** Theme-agnostic contract read by the widget. */
public record SearchResult(String title, String source, String fetchedAt, List<Item> items, List<String> notFound) {
}
