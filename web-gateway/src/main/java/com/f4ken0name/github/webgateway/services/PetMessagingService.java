package com.f4ken0name.github.webgateway.services;

import com.f4ken0name.github.petservice.dto.OwnershipCheckRequest;
import com.f4ken0name.github.webgateway.dto.PetDto;
import com.f4ken0name.github.petservice.dto.AddFriendRequest;
import com.f4ken0name.github.petservice.dto.RemoveFriendRequest;
import com.f4ken0name.github.webgateway.utils.PetsColor;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static com.f4ken0name.github.petservice.rabbitmq.RabbitMQConfig.*;

@Service
@RequiredArgsConstructor
public class PetMessagingService {
    private final RabbitTemplate rabbitTemplate;

    public PetDto sendCreatePetRequest(PetDto petDto, Long userId) {
        return (PetDto) rabbitTemplate.convertSendAndReceive(PET_SAVE_QUEUE, petDto);
    }

    public PetDto sendUpdatePetRequest(PetDto petDto, Long userId) {
        return (PetDto) rabbitTemplate.convertSendAndReceive(PET_UPDATE_QUEUE, petDto);
    }

    public PetDto sendGetPetByIdRequest(Long id) {
        return (PetDto) rabbitTemplate.convertSendAndReceive(PET_GET_QUEUE, id);
    }

    public void sendDeletePetRequest(Long id) {
        rabbitTemplate.convertAndSend(PET_DELETE_QUEUE, id);
    }

    public Page<PetDto> sendGetAllPetsRequest(Pageable pageable) {
        List<PetDto> pets = (List<PetDto>) rabbitTemplate.convertSendAndReceive(PET_LIST_QUEUE, (Object) null);
        return new PageImpl<>(pets, pageable, pets != null ? pets.size() : 0);
    }

    public void sendAddFriendRequest(Long petId, Long friendId) {
        AddFriendRequest request = new AddFriendRequest(petId, friendId);
        rabbitTemplate.convertAndSend(PET_FRIEND_ADD_QUEUE, request);
    }

    public void sendRemoveFriendRequest(Long petId, Long friendId) {
        RemoveFriendRequest request = new RemoveFriendRequest(petId, friendId);
        rabbitTemplate.convertAndSend(PET_FRIEND_REMOVE_QUEUE, request);
    }

    public Page<PetDto> sendSearchByNameRequest(String name, Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSearchByOwnerRequest(Long ownerId, Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSearchByColorRequest(PetsColor color, Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSearchByBreedRequest(String breed, Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSearchByFriendsRequest(List<Long> friends, Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSortByNameRequest(Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSortByBirthdayRequest(Pageable pageable) {
        return Page.empty();
    }

    public Page<PetDto> sendSearchWithFiltersRequest(String name, List<PetsColor> colors, List<String> breeds, Date startDate, Date endDate, Pageable pageable) {
        return Page.empty();
    }
    public boolean checkOwnership(Long petId, Long ownerId) {
        OwnershipCheckRequest request = new OwnershipCheckRequest(petId, ownerId);
        Boolean result = (Boolean) rabbitTemplate.convertSendAndReceive(PET_OWNERSHIP_CHECK_QUEUE, request);
        return result != null && result;
    }

}
