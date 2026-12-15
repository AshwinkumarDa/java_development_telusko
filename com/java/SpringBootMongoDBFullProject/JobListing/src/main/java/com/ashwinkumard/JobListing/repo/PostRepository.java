package com.ashwinkumard.joblisting.repo;

import com.ashwinkumard.joblisting.models.Post;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface PostRepository extends MongoRepository<Post, String> {

}
