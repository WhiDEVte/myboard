package org.iclass.myboard.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iclass.myboard.dto.CommunityCommentDto;
import java.util.List;

@Mapper
public interface CommunityCommentMapper {
    List<CommunityCommentDto> findByPost(@Param("mref") long mref);
    int insert(CommunityCommentDto dto);
    int delete(@Param("idx") long idx);
}
