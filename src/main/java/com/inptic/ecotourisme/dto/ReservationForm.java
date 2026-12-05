package com.inptic.ecotourisme.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.inptic.ecotourisme.entity.Parc;

public class ReservationForm {

    @NotNull(message = "Départ manquant.")
    private Long departId;

    private Long clientId;

    @Valid
    private List<ParticipantForm> participants = new ArrayList<>();

    public Long getDepartId() { return departId; }
    public void setDepartId(Long departId) { this.departId = departId; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public List<ParticipantForm> getParticipants() { return participants; }
    public void setParticipants(List<ParticipantForm> participants) { this.participants = participants; }

}
