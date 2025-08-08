package com.hieudv.profile.service;

import com.hieudv.profile.dto.identity.Credential;
import com.hieudv.profile.dto.identity.TokenExchangeParam;
import com.hieudv.profile.dto.identity.UserCreationParam;
import com.hieudv.profile.dto.request.RegistrationRequest;
import com.hieudv.profile.dto.response.ProfileResponse;
import com.hieudv.profile.entity.Profile;
import com.hieudv.profile.exception.AppException;
import com.hieudv.profile.exception.ErrorCode;
import com.hieudv.profile.exception.ErrorNormalizer;
import com.hieudv.profile.mapper.ProfileMapper;
import com.hieudv.profile.repository.IdentityClient;
import com.hieudv.profile.repository.ProfileRepository;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProfileService {
    ProfileRepository profileRepository;
    ProfileMapper profileMapper;
    IdentityClient identityClient;
    ErrorNormalizer errorNormalizer;

    @Value("${idp.client-id}")
    @NonFinal
    String clientId;

    @Value("${idp.client-secret}")
    @NonFinal
    String clientSecret;

    public List<ProfileResponse> getAllProfiles() {
        var profiles = profileRepository.findAll();
        return profiles.stream().map(profileMapper::toProfileResponse).toList();
    }
    public ProfileResponse getMyProfiles(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
       String userId = authentication.getName();
       var profile = profileRepository.findByUserId(userId).orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        return profileMapper.toProfileResponse(profile);
    }

    public ProfileResponse register(RegistrationRequest request) {
        try{



        //Create account in KeyCloak

        // Thực hiện 2 việc :
        // Exchange client Token
        var token = identityClient.exchangeToken(TokenExchangeParam.builder()
                .grant_type("client_credentials")
                .client_id(clientId)
                .client_secret(clientSecret)
                .scope("openid")

                .build());
        log.info("TokenInfo {}", token);
        // Create user with clinet Token and given info


        //Get userId of keyCloak account
        var creationResponse = identityClient.createUser("Bearer " + token.getAccessToken(),
                UserCreationParam.builder()
                        .username(request.getUsername())
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .email(request.getEmail())
                        .enabled(true)
                        .emailVerified(false)
                        .credentials(List.of(Credential.builder()
                                .type("password")
                                .temporary(false) // xac thuc doi mat khau lan dau hay khong
                                .value(request.getPassword())
                                .build()))
                        .build());
        String userId = extractUserId(creationResponse);
        log.info("UserId {}", userId);


        var profile = profileMapper.toProfile(request);
        //set userId tren KeyCloak tra ve
        profile.setUserId(userId);
        profile = profileRepository.save(profile);
        return profileMapper.toProfileResponse(profile);

        }catch (FeignException exception){

           throw  errorNormalizer.handleKeyCloakException(exception);
        }
    }

    private String extractUserId(ResponseEntity<?> response) {
        String location = response.getHeaders().get("Location").getFirst();
        //todo xu ly khi location = null
        String[] splitedStr = location.split("/");
        return splitedStr[splitedStr.length - 1];
    }
}
