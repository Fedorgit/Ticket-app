package com.seating.ports.in.command;


import lombok.*;

import java.time.Instant;

@Value
@Setter
@Builder

public class EditEventCommand {
    String  eventId;
    String  requesterId;    // из JWT — для проверки прав

    String  name;
    String  organizationId;
    String  imageRef;
    Instant beginDate;
    Instant endDate;
    Instant salesStart;
    Instant salesEnd;
    String  status;
    Integer placeId;

}
