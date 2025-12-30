package com.pont.api.dto;

import lombok.Data;

@Data
public class MessageRequest {
    private String roomId;
    private String content;
    private String type = "TEXT";
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private Long replyToId;
}