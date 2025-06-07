package com.f4ken0name.github.webgateway.services;

import com.f4ken0name.OwnerDto;
import com.f4ken0name.github.ownerservice.dto.SearchByBirthdayRequest;
import com.f4ken0name.github.ownerservice.dto.SearchByNameRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static com.f4ken0name.github.ownerservice.rabbitmq.RabbitMQConfig.*;

@Service
@RequiredArgsConstructor
public class OwnerMessagingService {
    private final RabbitTemplate rabbitTemplate;

    public OwnerDto save(OwnerDto ownerDto) {
        return (OwnerDto) rabbitTemplate.convertSendAndReceive(OWNER_SAVE_QUEUE, ownerDto);
    }

    public OwnerDto update(OwnerDto ownerDto) {
        return (OwnerDto) rabbitTemplate.convertSendAndReceive(OWNER_UPDATE_QUEUE, ownerDto);
    }

    public OwnerDto getById(Long id) {
        return (OwnerDto) rabbitTemplate.convertSendAndReceive(OWNER_GET_QUEUE, id);
    }

    public void deleteById(Long id) {
        rabbitTemplate.convertAndSend(OWNER_DELETE_QUEUE, id);
    }

    @SuppressWarnings("unchecked")
    public List<OwnerDto> getAll() {
        return (List<OwnerDto>) rabbitTemplate.convertSendAndReceive(OWNER_LIST_QUEUE, "");
    }

    @SuppressWarnings("unchecked")
    public List<OwnerDto> searchByName(String name) {
        SearchByNameRequest request = new SearchByNameRequest(name);
        return (List<OwnerDto>) rabbitTemplate.convertSendAndReceive(OWNER_SEARCH_NAME_QUEUE, request);
    }

    @SuppressWarnings("unchecked")
    public List<OwnerDto> searchByBirthday(Date start, Date end) {
        SearchByBirthdayRequest request = new SearchByBirthdayRequest(start, end);
        return (List<OwnerDto>) rabbitTemplate.convertSendAndReceive(OWNER_SEARCH_BIRTHDAY_QUEUE, request);
    }
}
