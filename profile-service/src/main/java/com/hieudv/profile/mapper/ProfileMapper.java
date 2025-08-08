package com.hieudv.profile.mapper;

import com.hieudv.profile.dto.request.RegistrationRequest;
import com.hieudv.profile.dto.response.ProfileResponse;
import com.hieudv.profile.entity.Profile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
        Profile toProfile(RegistrationRequest request);
        ProfileResponse toProfileResponse(Profile profile);
}
