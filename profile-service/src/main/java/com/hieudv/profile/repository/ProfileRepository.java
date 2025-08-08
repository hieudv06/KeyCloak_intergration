package com.hieudv.profile.repository;

import com.hieudv.profile.entity.Profile;
import com.mongodb.MongoGridFSException;
import org.springframework.data.mongodb.repository.MongoRepository;

import javax.swing.text.html.Option;
import java.util.Optional;

public interface ProfileRepository extends MongoRepository<Profile,String> {

    Optional<Profile> findByUserId(String userId);
}
