package com.joaoalberto.athena.dto;

import java.util.List;

public record ItemDetails(String id, String title, List<Fact> facts, Series series) {

    public record Fact(String label, String value) {
    }

    public record Series(String label, String unit, List<Point> points) {
    }

    public record Point(String label, double value) {
    }
}
