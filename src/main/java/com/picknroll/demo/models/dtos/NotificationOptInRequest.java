package com.picknroll.demo.models.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationOptInRequest {

    /** When true (default), upsert opt-in and clear last_dm_error. When false, remove the row. */
    private Boolean enabled = true;
}
