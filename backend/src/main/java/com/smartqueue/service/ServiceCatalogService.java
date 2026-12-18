package com.smartqueue.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.MessageResponse;
import com.smartqueue.dto.ServiceRequest;
import com.smartqueue.dto.ServiceResponse;
import com.smartqueue.entity.BankService;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.TokenRepository;
import com.smartqueue.repository.TokenSequenceRepository;

/** Manages the catalogue of banking services (Cash Deposit, Passbook Update, ...). */
@Service
public class ServiceCatalogService {

    private final BankServiceRepository repository;
    private final TokenRepository tokenRepository;
    private final TokenSequenceRepository sequenceRepository;
    private final CounterRepository counterRepository;

    public ServiceCatalogService(BankServiceRepository repository, TokenRepository tokenRepository,
                                 TokenSequenceRepository sequenceRepository, CounterRepository counterRepository) {
        this.repository = repository;
        this.tokenRepository = tokenRepository;
        this.sequenceRepository = sequenceRepository;
        this.counterRepository = counterRepository;
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> listActive() {
        return repository.findByActiveTrueOrderByIdAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> listAll() {
        return repository.findAllByOrderByIdAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new ConflictException("Service code " + request.code() + " is already used");
        }
        if (repository.existsByName(request.name().trim())) {
            throw new ConflictException("A service with this name already exists");
        }
        BankService service = new BankService();
        apply(service, request);
        return toResponse(repository.save(service));
    }

    @Transactional
    public ServiceResponse update(Long id, ServiceRequest request) {
        BankService service = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        if (!service.getCode().equals(request.code()) && repository.existsByCode(request.code())) {
            throw new ConflictException("Service code " + request.code() + " is already used");
        }
        if (!service.getName().equals(request.name().trim()) && repository.existsByName(request.name().trim())) {
            throw new ConflictException("A service with this name already exists");
        }
        apply(service, request);
        return toResponse(repository.save(service));
    }

    /** Deletes an unused service. A service that already has tokens or counters is deactivated instead. */
    @Transactional
    public MessageResponse delete(Long id) {
        BankService service = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        boolean inUse = tokenRepository.existsByServiceId(id) || sequenceRepository.existsByServiceId(id)
                || counterRepository.existsByServiceId(id);
        if (inUse) {
            service.setActive(false);
            repository.save(service);
            return new MessageResponse("Service is in use, so it was deactivated instead of deleted");
        }
        repository.delete(service);
        return new MessageResponse("Service deleted");
    }

    private void apply(BankService s, ServiceRequest r) {
        s.setName(r.name().trim());
        s.setCode(r.code());
        s.setDescription(r.description());
        s.setAvgServiceMinutes(r.avgServiceMinutes());
        s.setActive(r.active() == null || r.active());
    }

    private ServiceResponse toResponse(BankService s) {
        return new ServiceResponse(s.getId(), s.getName(), s.getCode(), s.getDescription(), s.getAvgServiceMinutes(),
                s.isActive());
    }
}
