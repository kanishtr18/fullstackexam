package com.example.demo.repository;

import com.example.demo.entity.File;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileRepository extends JpaRepository<File, Long> {

    List<File> findByOwnerId(Long ownerId);

    @Query("select f from File f join f.permissions p where p.user.id = :userId")
    List<File> findSharedWithUser(@Param("userId") Long userId);

    @Query("select f from File f left join f.permissions p group by f order by count(p) desc")
    List<File> findTopSharedFiles(Pageable pageable);
}
