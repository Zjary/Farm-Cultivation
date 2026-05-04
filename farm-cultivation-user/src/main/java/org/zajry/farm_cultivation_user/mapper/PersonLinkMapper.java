package org.zajry.farm_cultivation_user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.zajry.farm_cultivation_user.domain.PersonLink;

import java.util.List;

@Mapper
public interface PersonLinkMapper {

    List<PersonLink> selectPersonLinkList(PersonLink personLink);

    PersonLink selectPersonLinkById(Long id);

    PersonLink selectPersonLinkByUserId(Long userId);

    PersonLink selectPersonLinkByEmployeeId(Long employeeId);

    int insertPersonLink(PersonLink personLink);

    int updatePersonLink(PersonLink personLink);

    int updatePersonLinkStatus(@Param("id") Long id, @Param("linkStatus") String linkStatus);
}
