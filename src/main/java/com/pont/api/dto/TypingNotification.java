package com.pont.api.dto;

import lombok.Data;

@Data
public class TypingNotification {
    private String username;
    private String roomId;
    private boolean typing;
}