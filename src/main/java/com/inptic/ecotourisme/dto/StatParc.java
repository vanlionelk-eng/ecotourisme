package com.inptic.ecotourisme.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.inptic.ecotourisme.entity.Parc;

public class StatParc {

    private Parc parc;

    private long reservations;

    private long participants;

    public Parc getParc() { return parc; }
    public void setParc(Parc parc) { this.parc = parc; }
    public long getReservations() { return reservations; }
    public void setReservations(long reservations) { this.reservations = reservations; }
    public long getParticipants() { return participants; }
    public void setParticipants(long participants) { this.participants = participants; }

}
