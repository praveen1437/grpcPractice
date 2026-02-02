package com.practice.grpc_server.repository;

import com.practice.grpc_server.entity.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

        public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Integer> {
}
