package com.haobuhao.service;

import com.haobuhao.entity.EvaluatedSystem;
import com.haobuhao.mapper.EvaluatedSystemMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemService {

    private final EvaluatedSystemMapper systemMapper;

    public List<EvaluatedSystem> list() {
        return systemMapper.selectList(null);
    }

    public EvaluatedSystem create(EvaluatedSystem system) {
        system.setCreatedAt(LocalDateTime.now());
        system.setUpdatedAt(LocalDateTime.now());
        systemMapper.insert(system);
        return system;
    }

    public EvaluatedSystem update(Long id, EvaluatedSystem system) {
        EvaluatedSystem existing = systemMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("系统不存在: " + id);
        }
        existing.setName(system.getName());
        existing.setDescription(system.getDescription());
        existing.setUpdatedAt(LocalDateTime.now());
        systemMapper.updateById(existing);
        return existing;
    }
}
