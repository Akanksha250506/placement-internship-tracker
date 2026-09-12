package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.CompanyRequest;
import com.placementtracker.backend.dto.CompanyResponse;
import com.placementtracker.backend.entity.Company;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.CompanyRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CompanyService {
    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public CompanyResponse create(CompanyRequest request) {
        Company company = new Company();
        apply(company, request);
        return toResponse(companyRepository.save(company));
    }

    public CompanyResponse update(Long id, CompanyRequest request) {
        Company company = getEntity(id);
        apply(company, request);
        return toResponse(company);
    }

    public void delete(Long id) {
        companyRepository.delete(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> findAll() {
        return companyRepository.findAll().stream().map(this::toResponse).toList();
    }

    private Company getEntity(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
    }

    private void apply(Company company, CompanyRequest request) {
        company.setName(request.name());
        company.setDescription(request.description());
        company.setIndustry(request.industry());
        company.setWebsite(request.website());
    }

    private CompanyResponse toResponse(Company company) {
        return new CompanyResponse(company.getId(), company.getName(), company.getDescription(),
                company.getIndustry(), company.getWebsite());
    }
}
