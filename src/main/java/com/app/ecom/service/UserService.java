package com.app.ecom.service;

import com.app.ecom.dto.UserRequest;
import com.app.ecom.dto.UserResponse;
import com.app.ecom.model.User;
import com.app.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public List<UserResponse> fetchUsers(){
        return userRepository.findAll().stream().map(this::mapToUserResponse).collect(Collectors.toList());
    }

    public UserResponse createUser(UserRequest userRequest){
        User user = mapToUser(userRequest);
       return mapToUserResponse(userRepository.save(user));
    }

    public Optional<UserResponse> fetchUserByID(Long id) {
        return userRepository.findById(id).map(this::mapToUserResponse);
    }


    public boolean updateUserById(Long id, UserRequest req) {

        return userRepository.findById(id).map(user -> {

            user.setFirstName(req.getFirstName());
            user.setLastName(req.getLastName());
            user.setEmail(req.getEmail());
            user.setContact(req.getContact());
            user.setUsername(req.getUsername());

            // ⭐ SIMPLE ADDRESS UPDATE
            var addr = user.getAddress();
            var newAddr = req.getAddress();

            addr.setStreet(newAddr.getStreet());
            addr.setCity(newAddr.getCity());
            addr.setState(newAddr.getState());
            addr.setCountry(newAddr.getCountry());
            addr.setZipcode(newAddr.getZipcode());

            userRepository.save(user);
            return true;

        }).orElse(false);
    }



    private UserResponse mapToUserResponse(User user){
        return modelMapper.map(user,UserResponse.class);
    }

    private User mapToUser(UserRequest user){
        return modelMapper.map(user,User.class);
    }
}
