package com.sky.service.impl;

import com.alibaba.druid.sql.visitor.functions.If;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordEditFailedException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        //对前端传过来的明文密码进行md5加密处理
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }


    //新增员工
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        //对象属性拷贝
        BeanUtils.copyProperties(employeeDTO, employee);
        //1.设置密码
        employee.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
        //2.设置账号状态  enable=1 disable=0
        employee.setStatus(StatusConstant.ENABLE);
        //3.设置创建时间、更新时间
//aop自动填充
     //employee.setCreateTime(LocalDateTime.now());
     //employee.setUpdateTime(LocalDateTime.now());
        //4.设置创建人、更新人
     //employee.setCreateUser(BaseContext.getCurrentId());
     //employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.insert(employee);
    }

    //分页查询增员工
    @Override
    public PageResult page(EmployeePageQueryDTO employeePageQueryDTO) {
        employeePageQueryDTO = normalizePageQuery(employeePageQueryDTO);
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);
        long total = page.getTotal();
        List<Employee> result = page.getResult();
        return new PageResult(total, result);
    }

    /**
     * 标准化分页参数，避免前端漏传导致分页异常。
     *
     * @param queryDTO 原始分页参数
     * @return 标准化后的分页参数
     */
    private EmployeePageQueryDTO normalizePageQuery(EmployeePageQueryDTO queryDTO) {
        EmployeePageQueryDTO safeQuery = queryDTO == null ? new EmployeePageQueryDTO() : queryDTO;
        if (safeQuery.getPage() <= 0) {
            safeQuery.setPage(1);
        }
        if (safeQuery.getPageSize() <= 0) {
            safeQuery.setPageSize(10);
        }
        return safeQuery;
    }

    //启用禁用员工账号
    @Override
    public void startOrStop(Integer status, Long id) {
        //update employee set status = ? where id = ?
        Employee employee = new Employee();
        employee.setStatus(status);
        employee.setId(id);
        //employee.setUpdateTime(LocalDateTime.now());
        employeeMapper.update(employee);

    }

    //根据id查询员工信息
    @Override
    public Employee getById(Long id) {
        return employeeMapper.getById(id);
    }

    //修改员工信息
    @Override
    public void update(EmployeeDTO employeeDTO) {
        //对象属性拷贝——将DTO中的属性拷贝到employee中
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
      //employee.setUpdateTime(LocalDateTime.now());
      //employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employee);
    }
    @Override
    public void editPassword(Long employeeId, String oldPassword, String newPassword) {
        if (employeeId == null || !StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_EDIT_FAILED);
        }

        Employee employee = employeeMapper.getById(employeeId);
        if (employee == null) {
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_EDIT_FAILED);
        }

        String oldPasswordDigest = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!oldPasswordDigest.equals(employee.getPassword())) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        Employee updatedEmployee = new Employee();
        updatedEmployee.setId(employeeId);
        updatedEmployee.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        employeeMapper.update(updatedEmployee);
    }
}
