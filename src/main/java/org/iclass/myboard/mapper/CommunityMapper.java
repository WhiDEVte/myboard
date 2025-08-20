package org.iclass.myboard.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iclass.myboard.dto.CommunityDto;
import java.util.List;

@Mapper
public interface CommunityMapper {
    int countAll();
    List<CommunityDto> findPage(@Param("start") int start, @Param("end") int end);
    CommunityDto findById(@Param("idx") long idx);
    int increaseReadCount(@Param("idx") long idx);
    int insert(CommunityDto dto);
    int update(CommunityDto dto);
    int delete(@Param("idx") long idx);
    int updateCommentCountPlus(@Param("idx") long idx);
    int updateCommentCountSync(@Param("idx") long idx);
}
