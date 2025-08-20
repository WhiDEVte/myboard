package org.iclass.myboard.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommunityDto {
    private Long idx;
    private String writer;
    private String title;
    private String content;
    private Integer readCount;
    private LocalDateTime createdAt;
    private String ip;
    private Integer commentCount;
}
