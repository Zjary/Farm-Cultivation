package org.zajry.farm_cultivation_file.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_file.domain.SysFileBizLink;

import java.util.List;

@Mapper
public interface SysFileBizLinkMapper {

    List<SysFileBizLink> selectFileBizLinkList(SysFileBizLink link);

    int insertFileBizLink(SysFileBizLink link);

    int deleteFileBizLinkByFileId(Long fileId);
}
