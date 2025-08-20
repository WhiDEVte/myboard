package org.iclass.myboard.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommunityCommentDto {
    private Long idx;
    private Long mref;
    private String writer;
    private String content;
    private Integer readCount;
    private LocalDateTime createdAt;
    private String ip;
    private Integer heart;
}
