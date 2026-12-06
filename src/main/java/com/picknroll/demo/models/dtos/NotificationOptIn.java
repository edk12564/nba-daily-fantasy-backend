package com.picknroll.demo.models.dtos;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.jackson.Jacksonized;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@Jacksonized
@Table("notification_opt_in")
public class NotificationOptIn {

    @Id
    private String discordPlayerId;
    private OffsetDateTime enabledAt;
    private String lastDmError;
}
