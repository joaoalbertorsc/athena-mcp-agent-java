package com.joaoalberto.athena.client;

public record Place(long id, String name, double latitude, double longitude, String country, String admin1,
                    String timezone, Long population) {
}
