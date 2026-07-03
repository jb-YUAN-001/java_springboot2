package com.myfirst.boot.repo;

import com.myfirst.boot.model.Measurement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MeasurementRepository extends JpaRepository<Measurement, Long> {
    List<Measurement> findByIdGreaterThanOrderByIdAsc(Long id);
}
