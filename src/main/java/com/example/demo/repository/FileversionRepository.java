package com.example.demo.repository;

import com.example.demo.entity.Fileversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileversionRepository extends JpaRepository<Fileversion, Long> {

    List<Fileversion> findByFileFileIdOrderByVersionNumberDesc(Long fileId);
}
