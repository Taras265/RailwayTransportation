package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.repInterface.IEmployeeRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FakeEmployeeRepository implements IEmployeeRepository {

    private final List<EmployeeEntity> employees = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public EmployeeEntity add(Connection conn, EmployeeEntity employee)
            throws RailwayTransportationException {
        employee.setId(idCounter++);
        employees.add(employee);
        return employee;
    }

    @Override
    public void update(Connection conn, EmployeeEntity employee) throws RailwayTransportationException {
        for (EmployeeEntity employeeEntity : employees) {
            if (employeeEntity.getId() == employee.getId()) {
                EmployeeEntity existing = employeeEntity;
                existing.setName(employee.getName());
                existing.setEmail(employee.getEmail());
                existing.setPhone(employee.getPhone());
                existing.setRole(employee.getRole());
                return;
            }
        }
        throw new RailwayTransportationException("Employee not found with id: " + employee.getId());
    }

    @Override
    public EmployeeEntity findByEmail(Connection conn, String email)
            throws RailwayTransportationException {
        return employees.stream()
                .filter(e -> e.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<EmployeeEntity> getAll(Connection conn) throws RailwayTransportationException {
        return employees.stream()
                .filter(e -> e.getRole() != EmployeeRole.ADMIN)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeEntity> getFiltered(Connection conn, EmployeeRole role)
            throws RailwayTransportationException {
        return employees.stream()
                .filter(e -> e.getRole() == role && e.getRole() != EmployeeRole.ADMIN)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Connection conn, int id) throws RailwayTransportationException {
        employees.removeIf(e -> e.getId() == id);
    }

    @Override
    public List<EmployeeEntity> getIdleEmployees(Connection conn) throws RailwayTransportationException {
        return employees.stream()
                .filter(e -> e.getRole() == EmployeeRole.TRANSPORT_OPERATOR)
                .collect(Collectors.toList());
    }
}