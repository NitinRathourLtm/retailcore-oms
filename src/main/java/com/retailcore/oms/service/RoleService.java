package com.retailcore.oms.service;

import com.retailcore.oms.model.Role;
import com.retailcore.oms.repo.RoleRepository;
import com.retailcore.oms.request.RoleRequest;
import com.retailcore.oms.response.RoleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository repo;

    @Transactional
    public RoleResponse create(RoleRequest req) {
        Role r = new Role();
        r.setName(req.name());
        r = repo.save(r);
        return new RoleResponse(r.getId(), r.getName());
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> all() {
        return repo.findAll().stream().map(r -> new RoleResponse(r.getId(), r.getName())).toList();
    }
}
