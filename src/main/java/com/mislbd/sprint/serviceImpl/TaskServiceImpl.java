package com.mislbd.sprint.serviceImpl;

import com.mislbd.sprint.dto.TaskDomain;
import com.mislbd.sprint.entity.TaskEntity;
import com.mislbd.sprint.entity.Enums;
import com.mislbd.sprint.mapper.TaskMapper;
import com.mislbd.sprint.repository.DailyTaskRepository;
import com.mislbd.sprint.service.TaskService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Component
public class TaskServiceImpl implements TaskService {
    private final DailyTaskRepository repo;

    public TaskServiceImpl(DailyTaskRepository r) {
        repo = r;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaskDomain> search(String taskName, String client, String internalMits,
                                             String supportMits, String developer,
                                             String priority, String dev, String delivery, Pageable pageable) {
        Specification<TaskEntity> s = (root, query, cb) -> cb.conjunction();
        if (taskName != null && !taskName.isBlank())
            s = s.and((r, x, c) -> c.like(c.lower(r.get("taskName")), "%" + taskName.toLowerCase() + "%"));
        if (client != null && !client.isBlank()) s = s.and((r, x, c) -> c.equal(r.get("client"), client));
        if (internalMits != null && !internalMits.isBlank())
            s = s.and((r, x, c) -> c.equal(r.get("internalMits"), internalMits));
        if (supportMits != null && !supportMits.isBlank())
            s = s.and((r, x, c) -> c.equal(r.get("supportMits"), supportMits));
        if (developer != null && !developer.isBlank()) s = s.and((r, x, c) -> c.equal(r.get("developer"), developer));
        if (priority != null && !priority.isBlank())
            s = s.and((r, x, c) -> c.equal(r.get("priority"), Enums.Priority.valueOf(priority)));
        if (dev != null && !dev.isBlank())
            s = s.and((r, x, c) -> c.equal(r.get("devStatus"), Enums.DevelopmentStatus.valueOf(dev)));
        if (delivery != null && !delivery.isBlank())
            s = s.and((r, x, c) -> c.equal(r.get("deliveryStatus"), Enums.DeliveryStatus.valueOf(delivery)));

        Page<TaskEntity> entityPage = repo.findAll(s, pageable);

        return entityPage.map(TaskMapper::entityToDomain);
    }

    @Transactional(readOnly = true)
    @Override
    public ResponseEntity<TaskDomain> get(Long id) {
        TaskEntity entity=repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));

        return  ResponseEntity.ok(TaskMapper.entityToDomain(entity));
    }


    @Override
    @Transactional
    public ResponseEntity<TaskDomain> save(TaskDomain domain, String user) {

        TaskEntity entity =TaskMapper.domainToEntity(domain);

        Long id = domain.getId();

        if (id == null) {
            entity.setCreateBy(user);
            entity.setCreateDate(LocalDate.now());

        } else {
            // UPDATE
             if(!repo.existsById(domain.getId())){
                 throw new RuntimeException("Task not found by id: " + domain.getId());
             }

            // Optimistic locking validation
            if (!Objects.equals(entity.getVersion(), domain.getVersion())) {
                throw new OptimisticLockingFailureException(
                        "This task has already been modified by another user. Please refresh and try again."
                );
            }

            entity.setUpdateBy(user);
            entity.setUpdateDate(LocalDate.now());
        }


        TaskEntity savedEntity = repo.save(entity);

        // Return updated version to frontend
        TaskDomain response = TaskMapper.entityToDomain(savedEntity);

        return ResponseEntity.ok(response);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        repo.delete(repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id)));
    }
}
