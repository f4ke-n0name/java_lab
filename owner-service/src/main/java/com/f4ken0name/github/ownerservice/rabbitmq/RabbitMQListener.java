package com.f4ken0name.github.ownerservice.rabbitmq;

import com.f4ken0name.github.ownerservice.dto.OwnerDto;
import com.f4ken0name.github.ownerservice.dto.SearchByBirthdayRequest;
import com.f4ken0name.github.ownerservice.dto.SearchByNameRequest;
import com.f4ken0name.github.ownerservice.services.OwnerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import java.util.List;

@Slf4j
@Component
public class RabbitMQListener {
    private final OwnerService ownerService;

    public RabbitMQListener(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_SAVE_QUEUE)
    public OwnerDto save(OwnerDto ownerDto) {
        log.info("Received save request for owner: {}", ownerDto);
        return ownerService.addOwner(ownerDto);
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_UPDATE_QUEUE)
    public OwnerDto update(OwnerDto ownerDto) {
        log.info("Received update request for owner: {}", ownerDto);
        return ownerService.updateOwner(ownerDto);
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_GET_QUEUE)
    public OwnerDto findById(Long id) {
        log.info("Received get request for owner with id: {}", id);
        return ownerService.searchById(id);
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_DELETE_QUEUE)
    public void deleteById(Long id) {
        log.info("Received delete request for owner with id: {}", id);
        ownerService.deleteOwner(id);
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_LIST_QUEUE)
    public List<OwnerDto> getAll() {
        log.info("Received list all owners request");
        return ownerService.getAllOwners(PageRequest.of(0, 10)).getContent();
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_SEARCH_NAME_QUEUE)
    public List<OwnerDto> searchByName(SearchByNameRequest request) {
        log.info("Received search by name request: {}", request.name());
        return ownerService.searchOwnerByName(request.name(), PageRequest.of(0, 10)).getContent();
    }

    @RabbitListener(queues = RabbitMQConfig.OWNER_SEARCH_BIRTHDAY_QUEUE)
    public List<OwnerDto> searchByBirthday(SearchByBirthdayRequest request) {
        log.info("Received search by birthday request: {} - {}", request.startDate(), request.endDate());
        return ownerService.searchByBirthday(request.startDate(), request.endDate(), PageRequest.of(0, 10)).getContent();
    }
}