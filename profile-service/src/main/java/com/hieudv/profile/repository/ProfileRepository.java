package com.hieudv.profile.repository;

import com.hieudv.profile.entity.Profile;
import com.mongodb.MongoGridFSException;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProfileRepository extends MongoRepository<Profile,String> {
}
