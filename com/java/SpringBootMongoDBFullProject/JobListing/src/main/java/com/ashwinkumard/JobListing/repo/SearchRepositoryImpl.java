package com.ashwinkumard.joblisting.repo;

import com.ashwinkumard.joblisting.models.Post;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.stereotype.Component;

import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SearchRepositoryImpl implements SearchRepository {

    @Autowired
    MongoClient mongoClient;

    @Autowired
    MongoConverter converter;

    @Override
    public List<Post> findByText(String text) {
        final List<Post> posts = new ArrayList<>();

        /*
         * Requires the MongoDB Java Driver.
         * https://mongodb.github.io/mongo-java-driver
         */

//        MongoClient mongoClient = MongoClients.create(
//                "mongodb://ac-8uhquzy-shard-00-02.xzuqnji.mongodb.net,ac-8uhquzy-shard-00-01.xzuqnji.mongodb.net,ac-8uhquzy-shard-00-00.xzuqnji.mongodb.net/?tls=true&authMechanism=MONGODB-X509&authSource=%24external&maxIdleTimeMS=45000&minPoolSize=0&replicaSet=atlas-on4i3v-shard-0&compressors=zlib&appName=Data+Explorer--6b1ea7a9fb8bf3b58d9b7d12"
//        );
        MongoDatabase database = mongoClient.getDatabase("telusko_db");
        MongoCollection<Document> collection = database.getCollection("JobPostCollection");

        AggregateIterable<Document> result = collection.aggregate(Arrays.asList(new Document("$search",
                        new Document("index", "defaultIndex")
                        .append("text",
                        new Document("query", text)
                        .append("path", Arrays.asList("techs", "desc", "profile")))),
                        new Document("$sort",
                        new Document("exp", 1L)),
                        new Document("$limit", 5L)));


        result.forEach(document -> posts.add(converter.read(Post.class, document)));

        return posts;
    }
}
