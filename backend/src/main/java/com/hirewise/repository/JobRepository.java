
package com.hirewise.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirewise.entity.Job;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByActiveTrue();

    List<Job> findByRecruiterId(Long recruiterId);

    List<Job> findByTitleContainingIgnoreCaseAndActiveTrue(String title);

    List<Job> findByLocationContainingIgnoreCaseAndActiveTrue(String location);
}
