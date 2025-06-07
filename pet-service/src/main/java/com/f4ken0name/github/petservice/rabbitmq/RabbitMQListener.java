package com.f4ken0name.github.petservice.rabbitmq;

import com.f4ken0name.PetDto;
import com.f4ken0name.github.petservice.dto.AddFriendRequest;
import com.f4ken0name.github.petservice.dto.OwnershipCheckRequest;
import com.f4ken0name.github.petservice.dto.RemoveFriendRequest;
import com.f4ken0name.github.petservice.services.PetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class RabbitMQListener {
    private final PetService petService;

    public RabbitMQListener(PetService petService) {
        this.petService = petService;
    }

    @RabbitListener(queues = RabbitMQConfig.PET_SAVE_QUEUE)
    public PetDto save(PetDto petDto) {
        log.info("Received save request for pet: {}", petDto);
        return petService.createPet(petDto, petDto.owner_id());
    }

    @RabbitListener(queues = RabbitMQConfig.PET_UPDATE_QUEUE)
    public PetDto update(PetDto petDto) {
        log.info("Received update request for pet: {}", petDto);
        return petService.updatePet(petDto.id(), petDto, petDto.owner_id());
    }

    @RabbitListener(queues = RabbitMQConfig.PET_GET_QUEUE)
    public PetDto findById(Long id) {
        log.info("Received get request for pet with id: {}", id);
        return petService.getPetById(id);
    }

    @RabbitListener(queues = RabbitMQConfig.PET_DELETE_QUEUE)
    public void deleteById(Long id) {
        log.info("Received delete request for pet with id: {}", id);
        petService.deletePet(id, null);
    }

    @RabbitListener(queues = RabbitMQConfig.PET_LIST_QUEUE)
    public List<PetDto> getAll() {
        log.info("Received list all pets request");
        return petService.getAllPets(Pageable.unpaged()).getContent();
    }

    @RabbitListener(queues = RabbitMQConfig.PET_FRIEND_ADD_QUEUE)
    public PetDto addFriend(AddFriendRequest request) {
        log.info("Received add friend request: {}", request);
        petService.addFriend(request.petId(), request.friendId(), null);
        return petService.getPetById(request.petId());
    }

    @RabbitListener(queues = RabbitMQConfig.PET_FRIEND_REMOVE_QUEUE)
    public PetDto removeFriend(RemoveFriendRequest request) {
        log.info("Received remove friend request: {}", request);
        petService.removeFriend(request.petId(), request.friendId(), null);
        return petService.getPetById(request.petId());
    }
    @RabbitListener(queues = RabbitMQConfig.PET_OWNERSHIP_CHECK_QUEUE)
    public Boolean checkOwnership(OwnershipCheckRequest request) {
        log.info("Received ownership check request: {}", request);
        return petService.checkOwnership(request.petId(), request.ownerId());
    }
}