package cl.esucar.tutor.service;

import java.time.*;

class MutableClock extends Clock {
    private Instant now = Instant.parse("2026-12-14T12:00:00Z");
    void avanzar(Duration duration) { now = now.plus(duration); }
    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() { return now; }
}
