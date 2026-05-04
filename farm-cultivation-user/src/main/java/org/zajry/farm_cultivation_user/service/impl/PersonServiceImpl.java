package org.zajry.farm_cultivation_user.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.example.client.BaseEmployeeClient;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.base.BaseEmployee;
import org.zajry.farm_cultivation_user.domain.PersonForm;
import org.zajry.farm_cultivation_user.domain.PersonLink;
import org.zajry.farm_cultivation_user.domain.PersonView;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.mapper.PersonLinkMapper;
import org.zajry.farm_cultivation_user.mapper.SysUserRoleMapper;
import org.zajry.farm_cultivation_user.service.IPersonService;
import org.zajry.farm_cultivation_user.service.ISysUserService;

import java.util.ArrayList;
import java.util.List;

/**
 * 人员聚合服务，统一维护账号信息和员工信息。
 */
@Service
public class PersonServiceImpl implements IPersonService {

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private PersonLinkMapper personLinkMapper;

    @Autowired
    private BaseEmployeeClient baseEmployeeClient;

    @Override
    @Transactional
    public List<PersonView> selectPersonList(PersonForm query) {
        SysUser userQuery = new SysUser();
        userQuery.setUsername(query.getUsername());
        userQuery.setNickname(query.getNickname());
        userQuery.setPhone(query.getPhone());
        userQuery.setStatus(query.getStatus());

        List<PersonView> result = new ArrayList<>();
        List<SysUser> users = userService.selectUserList(userQuery);
        for (SysUser user : users) {
            BaseEmployee employee = getEmployeeByUserId(user.getUserId());
            if (!matchEmployeeQuery(query, employee)) {
                continue;
            }
            PersonLink link = ensurePersonLink(user, employee);
            result.add(toPersonView(user, employee, link));
        }
        return result;
    }

    @Override
    public PersonView selectPersonById(Long personId) {
        PersonLink link = personLinkMapper.selectPersonLinkById(personId);
        if (link == null) {
            return null;
        }
        SysUser user = userService.selectUserById(link.getUserId());
        BaseEmployee savedEmployee = getEmployeeById(link.getEmployeeId());
        return toPersonView(user, savedEmployee, link);
    }

    @Override
    @Transactional
    public PersonView insertPerson(PersonForm form) {
        SysUser user = buildUser(form);
        userService.insertUser(user);

        BaseEmployee employee = buildEmployee(form);
        employee.setUserId(user.getUserId());
        employee = createEmployee(employee);

        PersonLink link = new PersonLink();
        link.setUserId(user.getUserId());
        link.setEmployeeId(employee.getEmployeeId());
        link.setLinkStatus(defaultValue(form.getStatus(), "0"));
        personLinkMapper.insertPersonLink(link);

        return toPersonView(userService.selectUserById(user.getUserId()), employee, link);
    }

    @Override
    @Transactional
    public PersonView updatePerson(PersonForm form) {
        PersonLink link = resolveLink(form);
        if (link != null) {
            form.setUserId(link.getUserId());
            form.setEmployeeId(link.getEmployeeId());
        } else if (form.getUserId() == null) {
            throw new IllegalArgumentException("人员映射不存在");
        }

        userService.updateUser(buildUser(form));

        BaseEmployee employee = saveEmployee(form);

        if (link == null) {
            link = new PersonLink();
            link.setUserId(form.getUserId());
            link.setEmployeeId(employee.getEmployeeId());
            link.setLinkStatus(defaultValue(form.getStatus(), "0"));
            personLinkMapper.insertPersonLink(link);
        } else {
            link.setEmployeeId(employee.getEmployeeId());
        }

        link.setLinkStatus(defaultValue(form.getStatus(), "0"));
        personLinkMapper.updatePersonLink(link);

        SysUser user = userService.selectUserById(link.getUserId());
        BaseEmployee savedEmployee = getEmployeeById(link.getEmployeeId());
        return toPersonView(user, savedEmployee, link);
    }

    @Override
    @Transactional
    public int deletePersonById(Long personId) {
        PersonLink link = personLinkMapper.selectPersonLinkById(personId);
        if (link == null) {
            return 0;
        }
        userService.deleteUserById(link.getUserId());
        baseEmployeeClient.remove(new Long[]{link.getEmployeeId()});
        return personLinkMapper.updatePersonLinkStatus(personId, "1");
    }

    private PersonLink resolveLink(PersonForm form) {
        if (form.getPersonId() != null) {
            return personLinkMapper.selectPersonLinkById(form.getPersonId());
        }
        if (form.getUserId() != null) {
            return personLinkMapper.selectPersonLinkByUserId(form.getUserId());
        }
        if (form.getEmployeeId() != null) {
            return personLinkMapper.selectPersonLinkByEmployeeId(form.getEmployeeId());
        }
        return null;
    }

    private PersonLink ensurePersonLink(SysUser user, BaseEmployee employee) {
        if (user == null) {
            return null;
        }
        PersonLink link = personLinkMapper.selectPersonLinkByUserId(user.getUserId());
        if (link == null && employee != null) {
            link = personLinkMapper.selectPersonLinkByEmployeeId(employee.getEmployeeId());
        }
        if (link == null && employee != null && employee.getEmployeeId() != null) {
            link = new PersonLink();
            link.setUserId(user.getUserId());
            link.setEmployeeId(employee.getEmployeeId());
            link.setLinkStatus(defaultValue(employee.getStatus(), user.getStatus()));
            personLinkMapper.insertPersonLink(link);
        }
        return link;
    }

    private SysUser buildUser(PersonForm form) {
        SysUser user = new SysUser();
        user.setUserId(form.getUserId());
        user.setUsername(form.getUsername());
        user.setPassword(form.getPassword());
        user.setNickname(defaultValue(form.getNickname(), form.getRealName()));
        user.setPhone(form.getPhone());
        user.setEmail(form.getEmail());
        user.setRoleIds(form.getRoleIds());
        user.setStatus(defaultValue(form.getStatus(), "0"));
        user.setRemark(form.getRemark());
        return user;
    }

    private BaseEmployee buildEmployee(PersonForm form) {
        BaseEmployee employee = new BaseEmployee();
        employee.setEmployeeId(form.getEmployeeId());
        employee.setUserId(form.getUserId());
        employee.setEmployeeName(defaultValue(form.getRealName(), defaultValue(form.getNickname(), form.getUsername())));
        employee.setGender(defaultValue(form.getGender(), "2"));
        employee.setEntryDate(form.getEntryDate());
        employee.setDepartment(form.getDepartment());
        employee.setPosition(form.getPostName());
        employee.setStatus(defaultValue(form.getStatus(), "0"));
        return employee;
    }

    private BaseEmployee saveEmployee(PersonForm form) {
        BaseEmployee employee = null;
        if (form.getEmployeeId() != null) {
            employee = getEmployeeById(form.getEmployeeId());
        }
        if (employee == null && form.getUserId() != null) {
            employee = getEmployeeByUserId(form.getUserId());
            if (employee != null) {
                form.setEmployeeId(employee.getEmployeeId());
            }
        }

        BaseEmployee next = buildEmployee(form);
        if (employee == null || next.getEmployeeId() == null) {
            next.setUserId(form.getUserId());
            next = createEmployee(next);
            form.setEmployeeId(next.getEmployeeId());
            return next;
        }

        Result<Integer> result = baseEmployeeClient.update(next);
        if (result == null || result.getCode() == null || result.getCode() != 200) {
            throw new IllegalStateException(result == null ? "员工更新失败" : result.getMsg());
        }
        return getEmployeeById(next.getEmployeeId());
    }

    private BaseEmployee createEmployee(BaseEmployee employee) {
        Result<BaseEmployee> result = baseEmployeeClient.create(employee);
        if (result == null || result.getCode() == null || result.getCode() != 200 || result.getData() == null) {
            throw new IllegalStateException(result == null ? "员工创建失败" : result.getMsg());
        }
        return result.getData();
    }

    private BaseEmployee getEmployeeById(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        Result<BaseEmployee> result = baseEmployeeClient.getInfo(employeeId);
        return result == null ? null : result.getData();
    }

    private BaseEmployee getEmployeeByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        Result<BaseEmployee> result = baseEmployeeClient.getByUserId(userId);
        return result == null ? null : result.getData();
    }

    private boolean matchEmployeeQuery(PersonForm query, BaseEmployee employee) {
        if (hasText(query.getRealName()) && (employee == null || !contains(employee.getEmployeeName(), query.getRealName()))) {
            return false;
        }
        if (hasText(query.getDepartment()) && (employee == null || !contains(employee.getDepartment(), query.getDepartment()))) {
            return false;
        }
        return !hasText(query.getPostName()) || (employee != null && contains(employee.getPosition(), query.getPostName()));
    }

    private PersonView toPersonView(SysUser user, BaseEmployee employee, PersonLink link) {
        PersonView view = new PersonView();
        if (link != null) {
            view.setPersonId(link.getId());
            view.setUserId(link.getUserId());
            view.setEmployeeId(link.getEmployeeId());
            view.setLinkStatus(link.getLinkStatus());
        }
        if (user != null) {
            view.setUserId(user.getUserId());
            view.setUsername(user.getUsername());
            view.setNickname(user.getNickname());
            view.setPhone(user.getPhone());
            view.setEmail(user.getEmail());
            view.setRoleIds(userRoleMapper.selectRoleIdsByUserId(user.getUserId()).toArray(new Long[0]));
            view.setStatus(user.getStatus());
            view.setLoginDate(user.getLoginDate());
            view.setCreateTime(user.getCreateTime());
            view.setUpdateTime(user.getUpdateTime());
            view.setRemark(user.getRemark());
        }
        if (employee != null) {
            view.setEmployeeId(employee.getEmployeeId());
            view.setRealName(employee.getEmployeeName());
            view.setGender(employee.getGender());
            view.setEntryDate(employee.getEntryDate());
            view.setDepartment(employee.getDepartment());
            view.setPostName(employee.getPosition());
        }
        return view;
    }

    private String defaultValue(String value, String defaultValue) {
        return hasText(value) ? value : defaultValue;
    }

    private boolean contains(String source, String target) {
        return source != null && target != null && source.contains(target);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
