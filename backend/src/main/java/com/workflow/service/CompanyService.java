package com.workflow.service;

import com.workflow.model.Company;
import com.workflow.model.User;
import com.workflow.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepo;

    public List<Company> findAll(User actor) {
        if (actor.getRole() == User.Role.SUPERADMIN) {
            return companyRepo.findAllByDeletedAtIsNullOrderByCreatedAtDesc();
        }
        if (actor.getCompanyId() == null || actor.getCompanyId().isBlank()) {
            return List.of();
        }
        return List.of(findOne(actor.getCompanyId()));
    }

    public List<Company> findAll() {
        return companyRepo.findAllByDeletedAtIsNullOrderByCreatedAtDesc();
    }

    public Company findOne(String id) {
        return companyRepo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
    }

    public Company create(Map<String, Object> body) {
        String name = (String) body.get("name");
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (companyRepo.existsByName(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La empresa ya existe");
        }
        Company company = new Company();
        company.setName(name);
        company.setDescription((String) body.get("description"));
        return companyRepo.save(company);
    }

    public Company update(String id, Map<String, Object> body) {
        Company company = findOne(id);
        if (body.containsKey("name")) company.setName((String) body.get("name"));
        if (body.containsKey("description")) company.setDescription((String) body.get("description"));
        return companyRepo.save(company);
    }

    public void remove(String id) {
        Company company = findOne(id);
        company.setDeletedAt(Instant.now());
        companyRepo.save(company);
    }
}
