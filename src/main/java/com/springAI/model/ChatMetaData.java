package com.springAI.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMetaData {
    String reply;
    String model;
    long inputTokens;
    long outputTokens;
    String finishReason;
}
