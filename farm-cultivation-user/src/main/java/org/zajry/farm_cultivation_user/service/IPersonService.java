package org.zajry.farm_cultivation_user.service;

import org.zajry.farm_cultivation_user.domain.PersonForm;
import org.zajry.farm_cultivation_user.domain.PersonView;

import java.util.List;

public interface IPersonService {

    List<PersonView> selectPersonList(PersonForm query);

    PersonView selectPersonById(Long personId);

    PersonView insertPerson(PersonForm form);

    PersonView updatePerson(PersonForm form);

    int deletePersonById(Long personId);
}
