package com.employee.service;

import com.employee.dao.DepartmentDAO;
import com.employee.model.Department;
import com.employee.util.ValidationUtil;
import com.employee.file.LogUtil;

import java.util.List;

public class DepartmentService {

    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public int addDepartment(String name, String description) {
        ValidationUtil.requireNonBlank(name, "Department name");
        int id = departmentDAO.insert(new Department(name, description));
        LogUtil.info("Department added: " + name + " (id=" + id + ")");
        return id;
    }

    public boolean updateDepartment(Department dept) {
        ValidationUtil.requireNonBlank(dept.getDepartmentName(), "Department name");
        boolean ok = departmentDAO.update(dept);
        LogUtil.info("Department update attempt id=" + dept.getDepartmentId() + " success=" + ok);
        return ok;
    }

    public boolean deleteDepartment(int departmentId) {
        boolean ok = departmentDAO.delete(departmentId);
        LogUtil.info("Department delete attempt id=" + departmentId + " success=" + ok);
        return ok;
    }

    public Department getById(int departmentId) {
        return departmentDAO.findById(departmentId);
    }

    public List<Department> getAll() {
        return departmentDAO.findAll();
    }

    public List<Department> search(String name) {
        return departmentDAO.searchByName(name);
    }
}
