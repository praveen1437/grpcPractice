package com.practice.grpc_server.service;

import com.practice.grpc.Employee;
import com.practice.grpc.EmployeeServiceGrpc;
import com.practice.grpc_server.entity.EmployeeEntity;
import com.practice.grpc_server.repository.EmployeeRepository;
import io.grpc.stub.StreamObserver;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.grpc.server.service.GrpcService;

import java.util.Optional;
import java.util.Random;

import static java.lang.Thread.sleep;

@GrpcService
public class EmployeeServiceImpl extends EmployeeServiceGrpc.EmployeeServiceImplBase {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public void getEmployee(Employee request, StreamObserver<Employee> responseObserver) {
        Optional<EmployeeEntity> employeeOptional = employeeRepository.findById(request.getId());
        Employee employee = employeeOptional.map(this::mapToEmployee).orElse(Employee.newBuilder().build());
        responseObserver.onNext(employee);
        responseObserver.onCompleted();

    }

    @Override
    public void subscribeEmployeeUpdates(Employee request, StreamObserver<Employee> responseObserver) {
        try {
            for (int i = 0; i < 10; i++) {
                Employee response = Employee.newBuilder().setId(1).setName("Praveen").setSalary(new Random().nextDouble(45000)).build();
                responseObserver.onNext(response);
                sleep(1000);
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
    }

    private Employee mapToEmployee(EmployeeEntity employeeEntity) {
        return Employee.newBuilder().setId(employeeEntity.getId()).setName(employeeEntity.getName()).build();
    }


    @PostConstruct
    public void load() {
        System.out.println("loading");
        EmployeeEntity employeeEntity = new EmployeeEntity();
        employeeEntity.setName("Praveen");
        employeeEntity.setDepartment("Java");
        employeeRepository.save(employeeEntity);
        System.out.println("id : "+ employeeEntity.getId());
    }
}
