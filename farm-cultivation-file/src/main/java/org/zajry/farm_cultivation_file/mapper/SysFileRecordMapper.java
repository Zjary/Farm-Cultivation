package org.zajry.farm_cultivation_file.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.zajry.farm_cultivation_file.domain.SysFileRecord;

import java.util.List;

@Mapper
public interface SysFileRecordMapper {

    List<SysFileRecord> selectFileRecordList(SysFileRecord fileRecord);

    SysFileRecord selectFileRecordById(Long fileId);

    List<SysFileRecord> selectFileRecordByBiz(@Param("bizType") String bizType, @Param("bizId") Long bizId);

    int insertFileRecord(SysFileRecord fileRecord);

    int updateFileRecord(SysFileRecord fileRecord);

    int deleteFileRecordById(Long fileId);
}
