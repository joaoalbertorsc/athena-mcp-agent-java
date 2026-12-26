package com.joaoalberto.athena.dto;

import java.util.List;

public record Item(String id, String title, String subtitle, String status, List<Metric> metrics, double latitude,
                   double longitude) {
}
